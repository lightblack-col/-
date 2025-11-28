<template>
  <div class="page-container" v-loading="loading">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>资产详情</span>
          <el-button @click="$router.back()">返回</el-button>
        </div>
      </template>
      
      <el-descriptions :column="2" border>
        <el-descriptions-item label="资产编号">{{ assetInfo.assetCode }}</el-descriptions-item>
        <el-descriptions-item label="资产名称">{{ assetInfo.assetName }}</el-descriptions-item>
        <el-descriptions-item label="资产分类">{{ getCategoryName(assetInfo.categoryId) }}</el-descriptions-item>
        <el-descriptions-item label="所属部门">{{ getDeptName(assetInfo.deptId) }}</el-descriptions-item>
        <el-descriptions-item label="责任人">{{ getUserName(assetInfo.userId) || '无' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(assetInfo.status)">
            {{ getStatusText(assetInfo.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="型号">{{ assetInfo.model || '-' }}</el-descriptions-item>
        <el-descriptions-item label="采购价格">¥{{ assetInfo.price || '0.00' }}</el-descriptions-item>
        <el-descriptions-item label="采购日期">{{ assetInfo.purchaseDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="存放位置">{{ assetInfo.location || '-' }}</el-descriptions-item>
        <el-descriptions-item label="是否可预约">
          <el-tag :type="assetInfo.isBookable === 1 ? 'success' : 'info'">
            {{ assetInfo.isBookable === 1 ? '是' : '否' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="保修期">{{ assetInfo.warrantyPeriod ? `${assetInfo.warrantyPeriod}个月` : '-' }}</el-descriptions-item>
        <el-descriptions-item label="规格说明" :span="2">
          {{ assetInfo.specification || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ assetInfo.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ assetInfo.updateTime }}</el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import assetApi from '@/api/asset'
import { useBasicData } from '@/hooks/useBasicData'

export default {
  name: 'AssetDetail',
  setup() {
    const route = useRoute()
    const loading = ref(false)
    const assetInfo = ref({})
    const {
      loadBasicData,
      getCategoryName,
      getDeptName,
      getUserName
    } = useBasicData()

    // 加载资产详情
    const loadAssetDetail = async () => {
      const id = route.params.id
      if (!id) {
        ElMessage.error('资产ID不存在')
        return
      }

      loading.value = true
      try {
        const res = await assetApi.getAssetById(id)
        if (res.code === 200) {
          assetInfo.value = res.data
        }
      } catch (error) {
        console.error('加载资产详情失败:', error)
      } finally {
        loading.value = false
      }
    }

    // 状态文本
    const getStatusText = (status) => {
      const statusMap = {
        0: '闲置',
        1: '在用',
        2: '维修中',
        3: '报废'
      }
      return statusMap[status] || '未知'
    }

    // 状态类型
    const getStatusType = (status) => {
      const typeMap = {
        0: 'info',
        1: 'success',
        2: 'warning',
        3: 'danger'
      }
      return typeMap[status] || ''
    }

    onMounted(() => {
      loadBasicData().catch(error => {
        console.error('加载基础数据失败:', error)
      })
      loadAssetDetail()
    })

    return {
      loading,
      assetInfo,
      getCategoryName,
      getDeptName,
      getUserName,
      getStatusText,
      getStatusType
    }
  }
}
</script>

<style scoped>
.page-container {
  background: #f0f2f5;
  min-height: calc(100vh - 60px);
  padding: 20px;
}
</style>

