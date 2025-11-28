<template>
  <div class="page-container">
    <div class="header-card">
      <div class="title">我的预约</div>
      <div class="subtitle">查看并管理个人预约记录，可按需取消未开始的预约</div>
    </div>

    <div class="table-card">
      <div class="table-toolbar">
        <el-button type="primary" plain @click="refresh">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="tableData"
        border
        style="width: 100%"
      >
        <el-table-column prop="bookingNo" label="预约单号" width="160" />
        <el-table-column prop="assetId" label="预约资源">
          <template #default="{ row }">
            {{ formatAssetName(row.assetId) }}
          </template>
        </el-table-column>
        <el-table-column prop="title" label="预约事项" min-width="140" />
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="endTime" label="结束时间" width="180" />
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="160" />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button
              link
              type="danger"
              @click="handleCancel(row.id)"
              v-if="row.status === 1"
            >
              取消预约
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination-bar"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import bookingApi from '@/api/booking'
import { useBasicData } from '@/hooks/useBasicData'

const loading = ref(false)
const tableData = ref([])

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const { loadBasicData, getAssetLabel } = useBasicData()

const getStatusText = (status) => {
  const statusMap = {
    0: '待确认',
    1: '已预约',
    2: '已取消',
    3: '已完成'
  }
  return statusMap[status] || '未知'
}

const getStatusType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'success',
    2: 'warning',
    3: ''
  }
  return typeMap[status] || ''
}

const formatAssetName = (assetId) => getAssetLabel(assetId) || '未知资源'

const loadData = async () => {
  loading.value = true
  try {
    const res = await bookingApi.getMyBooking({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    })
    if (res.code === 200) {
      tableData.value = res.data.list
      pagination.total = res.data.total
    }
  } catch (error) {
    console.error('获取我的预约失败:', error)
  } finally {
    loading.value = false
  }
}

const refresh = () => {
  loadData()
}

const handleCancel = async (id) => {
  try {
    await ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await bookingApi.cancelBooking(id)
    if (res.code === 200) {
      ElMessage.success('取消预约成功')
      loadData()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消预约失败:', error)
    }
  }
}

onMounted(async () => {
  await loadBasicData().catch(err => {
    console.error('加载基础数据失败:', err)
  })
  loadData()
})
</script>

<style scoped>
.header-card {
  background: linear-gradient(135deg, #0f1f3a 0%, #1e3a8a 100%);
  border-radius: 16px;
  padding: 24px;
  color: #fff;
  margin-bottom: 20px;
  box-shadow: 0 16px 30px rgba(15, 31, 58, 0.18);
}

.header-card .title {
  font-size: 22px;
  font-weight: 600;
  letter-spacing: 1px;
}

.header-card .subtitle {
  margin-top: 8px;
  font-size: 14px;
  opacity: 0.8;
}

.table-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 16px 30px rgba(15, 31, 58, 0.08);
}

.table-toolbar {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 16px;
}

.pagination-bar {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>

