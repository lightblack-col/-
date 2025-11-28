<template>
  <div class="page-container asset-ledger">
    <el-row :gutter="16" class="metrics-row">
      <el-col :xs="12" :sm="6" v-for="metric in metrics" :key="metric.key">
        <div class="metric-card">
          <div class="metric-card__label">
            <el-icon><component :is="metric.icon" /></el-icon>
            <span>{{ metric.label }}</span>
          </div>
          <div class="metric-card__value">{{ metric.value }}</div>
        </div>
      </el-col>
    </el-row>

    <el-card shadow="hover" class="ledger-card">
      <template #header>
        <div class="card-header">
          <div class="card-header__title">
            <span class="dot"></span>
            资产台账列表
          </div>
          <el-button type="primary" text :loading="loading" @click="fetchLedgers">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="ledgerList"
        stripe
        class="ledger-table"
        empty-text="暂无资产数据"
      >
        <el-table-column prop="assetName" label="资产名称" min-width="160">
          <template #default="{ row }">
            <div class="asset-name">
              <span class="name">{{ row.assetName }}</span>
              <span class="code">{{ row.assetCode }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="资产分类" width="140" />
        <el-table-column prop="deptName" label="所属部门" width="140" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusTypeMap[row.statusLabel] || 'info'" effect="plain">
              {{ row.statusLabel }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="purchaseDate" label="采购日期" width="140">
          <template #default="{ row }">
            {{ row.purchaseDate || '—' }}
          </template>
        </el-table-column>
        <el-table-column prop="price" label="采购价格" width="130">
          <template #default="{ row }">
            {{ row.price ? `¥${row.price}` : '—' }}
          </template>
        </el-table-column>
        <el-table-column label="生命周期" width="240">
          <template #default="{ row }">
            <div class="stats-line">
              <span>领用：<b>{{ row.totalBorrowCount }}</b></span>
              <span>维修：<b>{{ row.totalRepairCount }}</b></span>
              <span>报废：<b>{{ row.totalScrapCount }}</b></span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="最近动态" min-width="200">
          <template #default="{ row }">
            <div class="latest-line">
              <span v-if="row.lastBorrowTime">领用：{{ formatDate(row.lastBorrowTime) }}</span>
              <span v-if="row.lastRepairTime">维修：{{ formatDate(row.lastRepairTime) }}</span>
              <span v-if="row.lastScrapTime">报废：{{ formatDate(row.lastScrapTime) }}</span>
              <span v-if="!row.lastBorrowTime && !row.lastRepairTime && !row.lastScrapTime">—</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" plain @click="openDetail(row)">
              台账详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-drawer
      v-model="drawer.visible"
      size="520px"
      :title="drawer.title"
      :destroy-on-close="true"
      custom-class="ledger-drawer"
    >
      <div v-if="drawer.loading" class="drawer-loading">
        <el-skeleton :rows="6" animated />
      </div>
      <div v-else-if="drawer.data" class="ledger-detail">
        <div class="detail-card">
          <div class="detail-header">
            <div class="detail-title">{{ drawer.data.assetName }}</div>
            <el-tag size="small" type="info">{{ drawer.data.assetCode }}</el-tag>
          </div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="分类">{{ drawer.data.categoryName }}</el-descriptions-item>
            <el-descriptions-item label="部门">{{ drawer.data.deptName }}</el-descriptions-item>
            <el-descriptions-item label="状态">{{ drawer.data.statusLabel }}</el-descriptions-item>
            <el-descriptions-item label="采购日期">{{ drawer.data.purchaseDate || '—' }}</el-descriptions-item>
            <el-descriptions-item label="采购价格">
              {{ drawer.data.price ? `¥${drawer.data.price}` : '—' }}
            </el-descriptions-item>
            <el-descriptions-item label="保修期(月)">
              {{ drawer.data.warrantyPeriod || '—' }}
            </el-descriptions-item>
            <el-descriptions-item label="存放位置" :span="2">
              {{ drawer.data.location || '—' }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <el-card shadow="never" class="history-card">
          <template #header>
            <div class="history-header">
              <el-icon><Collection /></el-icon>
              <span>生命周期记录</span>
            </div>
          </template>
          <el-empty description="暂无历史记录" v-if="!drawer.data.history || !drawer.data.history.length" />
          <el-timeline v-else>
            <el-timeline-item
              v-for="item in drawer.data.history"
              :key="`${item.type}-${item.time}`"
              :timestamp="formatDate(item.time)"
              :color="historyColorMap[item.type] || '#3b82f6'"
            >
              <div class="history-item">
                <div class="history-item__title">{{ item.title }}</div>
                <div class="history-item__desc">{{ item.description }}</div>
                <div class="history-item__meta">
                  <span>操作人：{{ item.operatorName || '—' }}</span>
                </div>
              </div>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import assetLedgerApi from '@/api/assetLedger'
import {
  Refresh,
  Tickets,
  Histogram,
  TrendCharts,
  Collection
} from '@element-plus/icons-vue'

const loading = ref(false)
const ledgerList = ref([])

const drawer = reactive({
  visible: false,
  loading: false,
  title: '',
  data: null
})

const statusTypeMap = {
  闲置: 'info',
  在用: 'success',
  维修中: 'warning',
  已报废: 'danger'
}

const historyColorMap = {
  borrow: '#2563eb',
  repair: '#f97316',
  scrap: '#dc2626'
}

const metrics = computed(() => {
  const totalAssets = ledgerList.value.length
  const inUse = ledgerList.value.filter(item => item.statusLabel === '在用').length
  const repairing = ledgerList.value.filter(item => item.statusLabel === '维修中').length
  const idle = ledgerList.value.filter(item => item.statusLabel === '闲置').length
  return [
    { key: 'total', label: '资产总数', value: totalAssets, icon: Tickets },
    { key: 'use', label: '在用资产', value: inUse, icon: Histogram },
    { key: 'idle', label: '闲置资产', value: idle, icon: TrendCharts },
    { key: 'repair', label: '维修中', value: repairing, icon: Collection }
  ]
})

const formatDate = value => {
  if (!value) return '—'
  return dayjs(value).format('YYYY-MM-DD HH:mm')
}

const fetchLedgers = async () => {
  loading.value = true
  try {
    const { data } = await assetLedgerApi.getLedgerList()
    ledgerList.value = data || []
  } catch (error) {
    ElMessage.error('加载资产台账失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const openDetail = async row => {
  drawer.visible = true
  drawer.loading = true
  drawer.title = `资产台账 · ${row.assetName}`
  try {
    const { data } = await assetLedgerApi.getLedgerDetail(row.assetId)
    drawer.data = data
  } catch (error) {
    ElMessage.error('加载资产台账详情失败')
    console.error(error)
  } finally {
    drawer.loading = false
  }
}

onMounted(() => {
  fetchLedgers()
})
</script>

<style scoped>
.asset-ledger {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.metrics-row {
  margin-bottom: -12px;
}

.metric-card {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.95), rgba(37, 99, 235, 0.85));
  border-radius: 16px;
  padding: 18px 20px;
  color: #fff;
  box-shadow: 0 12px 28px rgba(37, 99, 235, 0.25);
  margin-bottom: 16px;
}

.metric-card__label {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  letter-spacing: 0.5px;
  opacity: 0.9;
}

.metric-card__label .el-icon {
  font-size: 18px;
}

.metric-card__value {
  font-size: 30px;
  font-weight: 700;
  margin-top: 8px;
}

.ledger-card {
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(59, 130, 246, 0.12);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header__title {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #1d4ed8;
  font-weight: 600;
  font-size: 16px;
}

.card-header__title .dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #1d4ed8;
}

.asset-name {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.asset-name .name {
  font-weight: 600;
  color: #1f2937;
}

.asset-name .code {
  font-size: 12px;
  color: #2563eb;
}

.stats-line {
  display: flex;
  gap: 14px;
  color: #374151;
}

.stats-line b {
  color: #1d4ed8;
}

.latest-line {
  display: flex;
  flex-direction: column;
  gap: 4px;
  color: #4b5563;
}

.ledger-drawer :deep(.el-drawer__header) {
  margin-bottom: 16px;
}

.drawer-loading {
  padding: 20px;
}

.ledger-detail {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.detail-card {
  background: rgba(249, 250, 251, 0.85);
  border-radius: 14px;
  padding: 18px 20px;
  border: 1px solid rgba(209, 213, 219, 0.6);
}

.detail-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.detail-title {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
}

.history-card {
  border-radius: 12px;
}

.history-header {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #1d4ed8;
  font-weight: 600;
}

.history-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.history-item__title {
  font-weight: 600;
  color: #111827;
}

.history-item__desc {
  color: #4b5563;
  font-size: 13px;
}

.history-item__meta {
  font-size: 12px;
  color: #6b7280;
}
</style>

