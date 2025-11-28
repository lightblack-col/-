<template>
  <div class="dashboard-container" v-loading="loading">
    <transition name="welcome-fade">
      <div v-if="showWelcome" class="welcome-overlay">
        <div class="welcome-content">
          <div class="welcome-title">欢迎 {{ welcomeName }}！</div>
          <div class="welcome-subtitle">智慧资产管理，助力园区高效运营</div>
        </div>
      </div>
    </transition>

    <el-row :gutter="20">
      <!-- 资产总览卡片 -->
      <el-col :xs="24" :sm="12" :md="6" v-for="(item, index) in overviewCards" :key="index">
        <el-card class="overview-card">
          <div class="card-content">
            <div
              class="card-icon"
              :style="{ background: `linear-gradient(135deg, ${item.gradient[0]} 0%, ${item.gradient[1]} 100%)` }"
            >
              <el-icon :size="30">
                <component :is="item.icon" />
              </el-icon>
            </div>
            <div class="card-info">
              <div class="card-title">{{ item.title }}</div>
              <div class="card-value">{{ Number(item.value || 0).toLocaleString() }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <!-- 资产状态分布饼图 -->
      <el-col :xs="24" :sm="12" :md="12">
        <el-card>
          <template #header>
            <span>资产状态分布</span>
          </template>
          <div ref="statusChartRef" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>

      <!-- 资产分类分布饼图 -->
      <el-col :xs="24" :sm="12" :md="12">
        <el-card>
          <template #header>
            <span>资产分类分布</span>
          </template>
          <div ref="categoryChartRef" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <!-- 费用趋势折线图 -->
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>费用趋势分析</span>
          </template>
          <div ref="costChartRef" style="width: 100%; height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <!-- 热门预约资源 -->
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header>
            <span>热门预约资源（近30天）</span>
          </template>
          <el-empty v-if="!bookingHotList.length" description="暂无预约数据" />
          <ul v-else class="booking-list">
            <li v-for="(item, index) in bookingHotList" :key="item.assetId || index" class="booking-item">
              <div class="booking-rank">{{ index + 1 }}</div>
              <div class="booking-info">
                <div class="booking-name">{{ item.assetName }}</div>
                <div class="booking-count">预约 {{ item.count }} 次</div>
              </div>
            </li>
          </ul>
        </el-card>
      </el-col>

      <!-- 维修任务概览 -->
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header>
            <span>维修任务概览</span>
          </template>
          <div class="repair-summary">
            <div class="summary-item">
              <div class="summary-number pending">{{ repairSummary.pendingApprove }}</div>
              <div class="summary-label">待审批</div>
            </div>
            <div class="summary-item">
              <div class="summary-number assign">{{ repairSummary.pendingAssign }}</div>
              <div class="summary-label">待派单</div>
            </div>
            <div class="summary-item">
              <div class="summary-number progress">{{ repairSummary.inProgress }}</div>
              <div class="summary-label">处理中</div>
            </div>
            <div class="summary-item">
              <div class="summary-number success">{{ repairSummary.completed }}</div>
              <div class="summary-label">已完成</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, reactive, onMounted, nextTick, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import dashboardApi from '@/api/dashboard'

const STATUS_LABELS = {
  0: '闲置',
  1: '在用',
  2: '维修中',
  3: '报废'
}

const CHART_COLORS = ['#5B8FF9', '#61DDAA', '#65789B', '#F6BD16', '#7262FD']

export default {
  name: 'Dashboard',
  setup() {
    const statusChartRef = ref(null)
    const categoryChartRef = ref(null)
    const costChartRef = ref(null)
    const loading = ref(false)
    const showWelcome = ref(false)
    const welcomeName = ref('')
    const bookingHotList = ref([])
    const repairSummary = reactive({
      pendingApprove: 0,
      pendingAssign: 0,
      inProgress: 0,
      completed: 0
    })

    const overviewCards = ref([
      { key: 'totalAssets', title: '资产总数', value: 0, icon: 'Box', gradient: ['#5B8FF9', '#3C6EE0'] },
      { key: 'inUseAssets', title: '在用资产', value: 0, icon: 'Connection', gradient: ['#61DDAA', '#3BC7A0'] },
      { key: 'idleAssets', title: '闲置资产', value: 0, icon: 'CircleCheck', gradient: ['#F6BD16', '#F4981C'] },
      { key: 'repairingAssets', title: '维修中', value: 0, icon: 'Tools', gradient: ['#F66B60', '#E54C4C'] }
    ])

    let statusChartInstance = null
    let categoryChartInstance = null
    let costChartInstance = null

    const ensureCharts = () => {
      if (!statusChartInstance && statusChartRef.value) {
        statusChartInstance = echarts.init(statusChartRef.value)
      }
      if (!categoryChartInstance && categoryChartRef.value) {
        categoryChartInstance = echarts.init(categoryChartRef.value)
      }
      if (!costChartInstance && costChartRef.value) {
        costChartInstance = echarts.init(costChartRef.value)
      }
    }

    const renderCharts = (data) => {
      ensureCharts()

      const statusData = (data.statusDistribution || []).map(item => ({
        name: STATUS_LABELS[item.status] || '其他',
        value: Number(item.count || 0)
      }))

      statusChartInstance?.setOption({
        color: CHART_COLORS,
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left'
        },
        series: [
          {
            name: '资产状态',
            type: 'pie',
            radius: '55%',
            data: statusData.length ? statusData : [{ name: '暂无数据', value: 0 }],
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.3)'
              }
            }
          }
        ]
      })

      const categoryData = (data.categoryDistribution || []).map((item, index) => ({
        name: item.categoryName || `分类${index + 1}`,
        value: Number(item.count || 0)
      }))

      categoryChartInstance?.setOption({
        color: CHART_COLORS,
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left'
        },
        series: [
          {
            name: '资产分类',
            type: 'pie',
            radius: '55%',
            center: ['50%', '50%'],
            data: categoryData.length ? categoryData : [{ name: '暂无数据', value: 0 }],
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.3)'
              }
            }
          }
        ]
      })

      const months = data.months || []
      const purchaseSeries = (data.purchaseCostTrend || []).map(item => Number(item || 0))
      const repairSeries = (data.repairCostTrend || []).map(item => Number(item || 0))

      costChartInstance?.setOption({
        color: ['#5B8FF9', '#F6BD16'],
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          data: ['采购费用', '维修费用']
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: months
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '采购费用',
            type: 'line',
            smooth: true,
            areaStyle: { opacity: 0.1 },
            data: months.length ? purchaseSeries : []
          },
          {
            name: '维修费用',
            type: 'line',
            smooth: true,
            areaStyle: { opacity: 0.1 },
            data: months.length ? repairSeries : []
          }
        ]
      })
    }

    // 加载数据
    const loadData = async () => {
      loading.value = true
      try {
        const res = await dashboardApi.getOverview()
        const data = res.data || {}

        overviewCards.value.forEach(card => {
          const value = data[card.key]
          card.value = typeof value === 'number' ? value : Number(value || 0)
        })

        bookingHotList.value = data.bookingHotList || []
        const summary = data.repairSummary || {}
        Object.assign(repairSummary, {
          pendingApprove: summary.pendingApprove || 0,
          pendingAssign: summary.pendingAssign || 0,
          inProgress: summary.inProgress || 0,
          completed: summary.completed || 0
        })

        await nextTick()
        renderCharts(data)
      } catch (error) {
        console.error('加载数据失败:', error)
      } finally {
        loading.value = false
      }
    }

    const checkWelcomeBanner = () => {
      try {
        const raw = sessionStorage.getItem('welcomeBanner')
        if (!raw) return
        const payload = JSON.parse(raw)
        if (!payload?.show) return
        welcomeName.value = payload.name || '管理员'
        showWelcome.value = true
        sessionStorage.removeItem('welcomeBanner')

        setTimeout(() => {
          showWelcome.value = false
        }, 2600)
      } catch (error) {
        console.warn('欢迎动画解析失败：', error)
        sessionStorage.removeItem('welcomeBanner')
      }
    }

    onMounted(() => {
      loadData()
      ensureCharts()
      window.addEventListener('resize', handleResize)
      checkWelcomeBanner()
    })

    const handleResize = () => {
      statusChartInstance?.resize()
      categoryChartInstance?.resize()
      costChartInstance?.resize()
    }

    onUnmounted(() => {
      window.removeEventListener('resize', handleResize)
      statusChartInstance?.dispose()
      categoryChartInstance?.dispose()
      costChartInstance?.dispose()
    })

    return {
      overviewCards,
      statusChartRef,
      categoryChartRef,
      costChartRef,
      loading,
      showWelcome,
      welcomeName,
      bookingHotList,
      repairSummary
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  padding: 24px;
  min-height: calc(100vh - 60px);
  background: linear-gradient(180deg, #f5f7fb 0%, #eef2f7 100%);
}

.welcome-overlay {
  position: fixed;
  top: 60px;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(15, 31, 58, 0.72);
  z-index: 999;
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(6px);
}

.welcome-content {
  text-align: center;
  color: #fff;
  animation: welcome-pop 0.6s ease-out;
}

.welcome-title {
  font-size: 34px;
  font-weight: 600;
  letter-spacing: 2px;
  margin-bottom: 12px;
}

.welcome-subtitle {
  font-size: 16px;
  opacity: 0.85;
  letter-spacing: 1px;
}

.welcome-fade-enter-active,
.welcome-fade-leave-active {
  transition: opacity 0.6s ease;
}

.welcome-fade-enter-from,
.welcome-fade-leave-to {
  opacity: 0;
}

@keyframes welcome-pop {
  0% {
    transform: scale(0.8);
    opacity: 0;
  }
  60% {
    transform: scale(1.03);
    opacity: 1;
  }
  100% {
    transform: scale(1);
  }
}

.overview-card {
  margin-bottom: 20px;
  border: none;
  background: linear-gradient(135deg, #ffffff 0%, #f8fbff 100%);
  box-shadow: 0 12px 32px rgba(64, 158, 255, 0.12);
}

.card-content {
  display: flex;
  align-items: center;
}

.card-icon {
  width: 60px;
  height: 60px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin-right: 15px;
  box-shadow: 0 10px 20px rgba(64, 158, 255, 0.25);
}

.card-info {
  flex: 1;
}

.card-title {
  font-size: 14px;
  color: #7a869a;
  margin-bottom: 8px;
  letter-spacing: 0.5px;
}

.card-value {
  font-size: 24px;
  font-weight: bold;
  color: #1f2d3d;
}

.booking-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.booking-item {
  display: flex;
  align-items: center;
  padding: 12px 14px;
  border-radius: 14px;
  background: linear-gradient(135deg, #f8fbff 0%, #eef3ff 100%);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.6);
}

.booking-rank {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #1d4ed8;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  margin-right: 14px;
}

.booking-info {
  display: flex;
  flex-direction: column;
}

.booking-name {
  font-size: 15px;
  font-weight: 500;
  color: #1f2d3d;
}

.booking-count {
  font-size: 13px;
  color: #606266;
  margin-top: 2px;
}

.repair-summary {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.summary-item {
  background: linear-gradient(135deg, #ffffff 0%, #f6f8ff 100%);
  border-radius: 14px;
  padding: 18px;
  text-align: center;
  box-shadow: 0 12px 20px rgba(29, 78, 216, 0.08);
}

.summary-number {
  font-size: 26px;
  font-weight: 600;
}

.summary-number.pending {
  color: #f97316;
}

.summary-number.assign {
  color: #facc15;
}

.summary-number.progress {
  color: #10b981;
}

.summary-number.success {
  color: #6366f1;
}

.summary-label {
  font-size: 13px;
  color: #606266;
  margin-top: 6px;
}
</style>

