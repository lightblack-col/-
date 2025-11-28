<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="page-title">维修接单</h2>
        <p class="page-desc">查看待接单任务并接单，管理我的维修任务</p>
      </div>
      <el-button type="primary" @click="loadData" :loading="loading">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
    </div>

    <!-- 标签页 -->
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="待接单" name="pending">
        <div class="table-container">
          <el-table
            v-loading="loading"
            :data="pendingTableData"
            border
            style="width: 100%"
          >
            <el-table-column prop="repairNo" label="维修单号" width="150" />
            <el-table-column prop="assetId" label="资产" width="180">
              <template #default="{ row }">
                {{ formatAssetName(row.assetId) }}
              </template>
            </el-table-column>
            <el-table-column prop="reporterId" label="报修人" width="120">
              <template #default="{ row }">
                {{ formatUserName(row.reporterId) }}
              </template>
            </el-table-column>
            <el-table-column prop="faultDescription" label="故障描述" min-width="200" show-overflow-tooltip />
            <el-table-column prop="assignTime" label="派单时间" width="180" />
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleDetail(row)" size="small">
                  详情
                </el-button>
                <el-button
                  link
                  type="success"
                  @click="handleAccept(row)"
                  size="small"
                >
                  接单
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination
            v-model:current-page="pendingPagination.pageNum"
            v-model:page-size="pendingPagination.pageSize"
            :total="pendingPagination.total"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            style="margin-top: 20px; justify-content: flex-end"
            @size-change="handlePendingSizeChange"
            @current-change="handlePendingPageChange"
          />
        </div>
      </el-tab-pane>

      <el-tab-pane label="我的任务" name="my">
        <div class="table-container">
          <!-- 筛选条件 -->
          <div class="search-form">
            <el-form :inline="true" :model="mySearchForm">
              <el-form-item label="状态">
                <el-select v-model="mySearchForm.status" placeholder="请选择状态" clearable>
                  <el-option label="已派单" :value="3"></el-option>
                  <el-option label="维修中" :value="4"></el-option>
                  <el-option label="已完成" :value="5"></el-option>
                  <el-option label="已确认" :value="6"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleMySearch">查询</el-button>
                <el-button @click="handleMyReset">重置</el-button>
              </el-form-item>
            </el-form>
          </div>

          <el-table
            v-loading="myLoading"
            :data="myTableData"
            border
            style="width: 100%"
          >
            <el-table-column prop="repairNo" label="维修单号" width="150" />
            <el-table-column prop="assetId" label="资产" width="180">
              <template #default="{ row }">
                {{ formatAssetName(row.assetId) }}
              </template>
            </el-table-column>
            <el-table-column prop="reporterId" label="报修人" width="120">
              <template #default="{ row }">
                {{ formatUserName(row.reporterId) }}
              </template>
            </el-table-column>
            <el-table-column prop="faultDescription" label="故障描述" min-width="200" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="repairCost" label="维修费用" width="120">
              <template #default="{ row }">
                {{ row.repairCost ? `¥${row.repairCost}` : '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="completeTime" label="完成时间" width="180" />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleDetail(row)" size="small">
                  详情
                </el-button>
                <el-button
                  link
                  type="warning"
                  @click="handleComplete(row)"
                  v-if="row.status === 4"
                  size="small"
                >
                  完成维修
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination
            v-model:current-page="myPagination.pageNum"
            v-model:page-size="myPagination.pageSize"
            :total="myPagination.total"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            style="margin-top: 20px; justify-content: flex-end"
            @size-change="handleMySizeChange"
            @current-change="handleMyPageChange"
          />
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 详情抽屉 -->
    <el-drawer
      v-model="detailVisible"
      title="维修单详情"
      size="520px"
      destroy-on-close
    >
      <div v-loading="detailLoading" class="detail-wrapper">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="维修单号">{{ detailData.repairNo }}</el-descriptions-item>
          <el-descriptions-item label="资产">{{ formatAssetName(detailData.assetId) }}</el-descriptions-item>
          <el-descriptions-item label="报修人">{{ formatUserName(detailData.reporterId) }}</el-descriptions-item>
          <el-descriptions-item label="报修部门">{{ formatDeptName(detailData.deptId) }}</el-descriptions-item>
          <el-descriptions-item label="故障描述">{{ detailData.faultDescription || '-' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(detailData.status)">
              {{ getStatusText(detailData.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="审批人">{{ formatUserName(detailData.approverId) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审批时间">{{ detailData.approveTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审批意见">{{ detailData.approveRemark || '-' }}</el-descriptions-item>
          <el-descriptions-item label="维修人员">{{ formatUserName(detailData.assigneeId) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="派单时间">{{ detailData.assignTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="维修费用">{{ detailData.repairCost ? `¥${detailData.repairCost}` : '-' }}</el-descriptions-item>
          <el-descriptions-item label="维修结果">{{ detailData.repairResult || '-' }}</el-descriptions-item>
          <el-descriptions-item label="完成时间">{{ detailData.completeTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="确认时间">{{ detailData.confirmTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ detailData.createTime || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-drawer>

    <!-- 完成维修对话框 -->
    <el-dialog
      v-model="completeDialogVisible"
      title="完成维修"
      width="600px"
      @close="handleCompleteDialogClose"
    >
      <el-form
        ref="completeFormRef"
        :model="completeFormData"
        :rules="completeFormRules"
        label-width="100px"
      >
        <el-form-item label="维修费用" prop="repairCost">
          <el-input-number v-model="completeFormData.repairCost" :precision="2" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="维修结果" prop="repairResult">
          <el-input v-model="completeFormData.repairResult" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="completeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCompleteSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import repairApi from '@/api/repair'
import { useBasicData } from '@/hooks/useBasicData'

export default {
  name: 'RepairOrder',
  setup() {
    const loading = ref(false)
    const myLoading = ref(false)
    const submitting = ref(false)
    const activeTab = ref('pending')
    const detailVisible = ref(false)
    const detailLoading = ref(false)
    const detailData = ref({})
    const completeDialogVisible = ref(false)
    const completeFormRef = ref(null)

    const {
      loadBasicData,
      getAssetLabel,
      getUserName,
      getDeptName
    } = useBasicData()

    const pendingPagination = reactive({
      pageNum: 1,
      pageSize: 10,
      total: 0
    })

    const myPagination = reactive({
      pageNum: 1,
      pageSize: 10,
      total: 0
    })

    const mySearchForm = reactive({
      status: null
    })

    const pendingTableData = ref([])
    const myTableData = ref([])

    const completeFormData = reactive({
      id: null,
      repairCost: null,
      repairResult: ''
    })

    const completeFormRules = {
      repairCost: [{ required: true, message: '请输入维修费用', trigger: 'blur' }],
      repairResult: [{ required: true, message: '请输入维修结果', trigger: 'blur' }]
    }

    // 加载待接单列表
    const loadPendingData = async () => {
      loading.value = true
      try {
        const params = {
          pageNum: pendingPagination.pageNum,
          pageSize: pendingPagination.pageSize
        }
        const res = await repairApi.getPendingRepairList(params)
        if (res.code === 200) {
          pendingTableData.value = res.data.list
          pendingPagination.total = res.data.total
        }
      } catch (error) {
        console.error('加载待接单列表失败:', error)
      } finally {
        loading.value = false
      }
    }

    // 加载我的任务列表
    const loadMyData = async () => {
      myLoading.value = true
      try {
        const params = {
          pageNum: myPagination.pageNum,
          pageSize: myPagination.pageSize,
          status: mySearchForm.status
        }
        const res = await repairApi.getMyRepairList(params)
        if (res.code === 200) {
          myTableData.value = res.data.list
          myPagination.total = res.data.total
        }
      } catch (error) {
        console.error('加载我的任务列表失败:', error)
      } finally {
        myLoading.value = false
      }
    }

    // 加载数据
    const loadData = () => {
      if (activeTab.value === 'pending') {
        loadPendingData()
      } else {
        loadMyData()
      }
    }

    // 标签页切换
    const handleTabChange = (tabName) => {
      if (tabName === 'pending') {
        loadPendingData()
      } else {
        loadMyData()
      }
    }

    // 详情
    const handleDetail = async (row) => {
      detailVisible.value = true
      detailLoading.value = true
      try {
        const res = await repairApi.getRepairById(row.id)
        if (res.code === 200) {
          detailData.value = res.data
        }
      } catch (error) {
        console.error('加载维修单详情失败:', error)
      } finally {
        detailLoading.value = false
      }
    }

    // 接单
    const handleAccept = async (row) => {
      try {
        await ElMessageBox.confirm('确定要接单吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const res = await repairApi.acceptRepair(row.id)
        if (res.code === 200) {
          ElMessage.success('接单成功')
          loadPendingData()
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('接单失败:', error)
        }
      }
    }

    // 完成维修
    const handleComplete = (row) => {
      completeFormData.id = row.id
      completeFormData.repairCost = null
      completeFormData.repairResult = ''
      completeDialogVisible.value = true
    }

    // 提交完成维修
    const handleCompleteSubmit = async () => {
      if (!completeFormRef.value) return
      
      await completeFormRef.value.validate(async (valid) => {
        if (valid) {
          submitting.value = true
          try {
            const res = await repairApi.completeRepair(completeFormData.id, {
              repairCost: completeFormData.repairCost,
              repairResult: completeFormData.repairResult
            })
            if (res.code === 200) {
              ElMessage.success('完成维修成功')
              completeDialogVisible.value = false
              loadMyData()
            }
          } catch (error) {
            console.error('完成维修失败:', error)
          } finally {
            submitting.value = false
          }
        }
      })
    }

    // 完成维修对话框关闭
    const handleCompleteDialogClose = () => {
      completeFormRef.value?.resetFields()
    }

    // 我的任务查询
    const handleMySearch = () => {
      myPagination.pageNum = 1
      loadMyData()
    }

    // 我的任务重置
    const handleMyReset = () => {
      mySearchForm.status = null
      handleMySearch()
    }

    // 分页
    const handlePendingSizeChange = () => {
      loadPendingData()
    }

    const handlePendingPageChange = () => {
      loadPendingData()
    }

    const handleMySizeChange = () => {
      loadMyData()
    }

    const handleMyPageChange = () => {
      loadMyData()
    }

    // 状态文本
    const getStatusText = (status) => {
      const statusMap = {
        0: '待审批',
        1: '已通过',
        2: '已拒绝',
        3: '已派单',
        4: '维修中',
        5: '已完成',
        6: '已确认'
      }
      return statusMap[status] || '未知'
    }

    // 状态类型
    const getStatusType = (status) => {
      const typeMap = {
        0: 'info',
        1: 'success',
        2: 'danger',
        3: 'warning',
        4: 'warning',
        5: 'success',
        6: 'success'
      }
      return typeMap[status] || ''
    }

    const formatAssetName = (assetId) => getAssetLabel(assetId) || '未知'
    const formatUserName = (userId) => getUserName(userId) || '未知'
    const formatDeptName = (deptId) => getDeptName(deptId) || '未知'

    onMounted(async () => {
      try {
        await loadBasicData()
      } catch (error) {
        console.error('加载基础数据失败:', error)
        ElMessage.warning('基础数据加载失败，部分信息可能无法显示')
      }
      loadPendingData()
    })

    return {
      loading,
      myLoading,
      submitting,
      activeTab,
      pendingPagination,
      myPagination,
      mySearchForm,
      pendingTableData,
      myTableData,
      detailVisible,
      detailLoading,
      detailData,
      completeDialogVisible,
      completeFormRef,
      completeFormData,
      completeFormRules,
      loadData,
      handleTabChange,
      handleDetail,
      handleAccept,
      handleComplete,
      handleCompleteSubmit,
      handleCompleteDialogClose,
      handleMySearch,
      handleMyReset,
      handlePendingSizeChange,
      handlePendingPageChange,
      handleMySizeChange,
      handleMyPageChange,
      getStatusText,
      getStatusType,
      formatAssetName,
      formatUserName,
      formatDeptName,
      Refresh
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

.page-header {
  background: linear-gradient(135deg, #0f1f3a 0%, #1d4ed8 100%);
  border-radius: 12px;
  padding: 24px 28px;
  margin-bottom: 20px;
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 4px 12px rgba(15, 31, 58, 0.15);
}

.header-content {
  flex: 1;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  margin: 0 0 8px 0;
}

.page-desc {
  font-size: 14px;
  opacity: 0.9;
  margin: 0;
}

.table-container {
  background: #ffffff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.search-form {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e5e7eb;
}

.detail-wrapper {
  padding-right: 12px;
}
</style>

