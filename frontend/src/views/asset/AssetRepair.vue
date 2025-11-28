<template>
  <div class="page-container">
    <!-- 查询表单 -->
    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="维修单号">
          <el-input v-model="searchForm.repairNo" placeholder="请输入维修单号" clearable />
        </el-form-item>
        <el-form-item label="资产名称">
          <el-input v-model="searchForm.assetName" placeholder="请输入资产名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待审批" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
            <el-option label="已派单" :value="3" />
            <el-option label="维修中" :value="4" />
            <el-option label="已完成" :value="5" />
            <el-option label="已确认" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 操作按钮 -->
    <div class="table-container">
      <div style="margin-bottom: 20px">
        <el-button type="primary" @click="handleAdd" v-if="hasPermission('asset:repair:add')">
          <el-icon><Plus /></el-icon>
          提交维修申请
        </el-button>
      </div>

      <!-- 数据表格 -->
      <el-table
        v-loading="loading"
        :data="tableData"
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
        <el-table-column prop="faultDescription" label="故障描述" min-width="200" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="assigneeId" label="维修人员" width="120">
          <template #default="{ row }">
            {{ formatUserName(row.assigneeId) || '未分配' }}
          </template>
        </el-table-column>
        <el-table-column prop="repairCost" label="维修费用" width="120">
          <template #default="{ row }">
            {{ row.repairCost ? `¥${row.repairCost}` : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleDetail(row)" size="small">
              详情
            </el-button>
            <el-button
              link
              type="success"
              @click="handleApprove(row)"
              v-if="row.status === 0 && hasPermission('asset:repair:approve')"
              size="small"
            >
              审批
            </el-button>
            <el-button
              link
              type="warning"
              @click="handleAssign(row)"
              v-if="row.status === 1 && hasPermission('asset:repair:assign')"
              size="small"
            >
              派单
            </el-button>
            <el-button
              link
              type="info"
              @click="handleComplete(row)"
              v-if="row.status === 4 && hasPermission('asset:repair:complete')"
              size="small"
            >
              完成维修
            </el-button>
            <el-button
              link
              type="primary"
              @click="handleConfirm(row)"
              v-if="row.status === 5 && hasPermission('asset:repair:confirm')"
              size="small"
            >
              确认
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; justify-content: flex-end"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>

    <!-- 各种操作对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <!-- 报修表单 -->
        <template v-if="dialogType === 'add'">
          <el-form-item label="选择资产" prop="assetId">
            <el-select v-model="formData.assetId" placeholder="请选择资产（仅显示在用资产）" style="width: 100%" filterable>
              <el-option
                v-for="item in inUseAssets"
                :key="item.id"
                :label="`${item.assetName} (${item.assetCode})`"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="故障描述" prop="faultDescription">
            <el-input v-model="formData.faultDescription" type="textarea" :rows="4" />
          </el-form-item>
          <el-form-item label="故障图片" prop="faultImage">
            <el-upload
              action="#"
              :auto-upload="false"
              :on-change="handleImageChange"
              :file-list="fileList"
              list-type="picture-card"
            >
              <el-icon><Plus /></el-icon>
            </el-upload>
          </el-form-item>
        </template>

        <!-- 审批表单 -->
        <template v-if="dialogType === 'approve'">
          <el-form-item label="审批意见" prop="approveRemark">
            <el-input v-model="formData.approveRemark" type="textarea" :rows="3" />
          </el-form-item>
          <el-form-item>
            <el-radio-group v-model="formData.approveResult">
              <el-radio :value="true">通过</el-radio>
              <el-radio :value="false">拒绝</el-radio>
            </el-radio-group>
          </el-form-item>
        </template>

        <!-- 派单表单 -->
        <template v-if="dialogType === 'assign'">
          <el-form-item label="维修人员" prop="assigneeId">
            <el-select v-model="formData.assigneeId" placeholder="请选择维修人员" style="width: 100%">
              <el-option
                v-for="item in repairUsers"
                :key="item.id"
                :label="item.realName"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
        </template>

        <!-- 完成维修表单 -->
        <template v-if="dialogType === 'complete'">
          <el-form-item label="维修费用" prop="repairCost">
            <el-input-number v-model="formData.repairCost" :precision="2" :min="0" style="width: 100%" />
          </el-form-item>
          <el-form-item label="维修结果" prop="repairResult">
            <el-input v-model="formData.repairResult" type="textarea" :rows="4" />
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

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
          <el-descriptions-item label="更新时间">{{ detailData.updateTime || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-drawer>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import repairApi from '@/api/repair'
import assetApi from '@/api/asset'
import userApi from '@/api/user'
import { hasPermission } from '@/utils/auth'
import { useBasicData } from '@/hooks/useBasicData'

export default {
  name: 'AssetRepair',
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const dialogVisible = ref(false)
    const dialogTitle = ref('提交维修申请')
    const dialogType = ref('add')
    const formRef = ref(null)
    const inUseAssets = ref([])
    const repairUsers = ref([])
    const fileList = ref([])
    const detailVisible = ref(false)
    const detailLoading = ref(false)
    const detailData = ref({})

    const {
      loadBasicData,
      getAssetLabel,
      getUserName,
      getDeptName
    } = useBasicData()
    
    const searchForm = reactive({
      repairNo: '',
      assetName: '',
      status: null
    })

    const pagination = reactive({
      pageNum: 1,
      pageSize: 10,
      total: 0
    })

    const tableData = ref([])

    const formData = reactive({
      id: null,
      assetId: null,
      faultDescription: '',
      faultImage: '',
      approveRemark: '',
      approveResult: true,
      assigneeId: null,
      repairCost: null,
      repairResult: ''
    })

    const formRules = {
      assetId: [{ required: true, message: '请选择资产', trigger: 'change' }],
      faultDescription: [{ required: true, message: '请输入故障描述', trigger: 'blur' }],
      assigneeId: [{ required: true, message: '请选择维修人员', trigger: 'change' }],
      repairCost: [{ required: true, message: '请输入维修费用', trigger: 'blur' }],
      repairResult: [{ required: true, message: '请输入维修结果', trigger: 'blur' }]
    }

    // 加载数据
    const loadData = async () => {
      loading.value = true
      try {
        const params = {
          pageNum: pagination.pageNum,
          pageSize: pagination.pageSize,
          status: searchForm.status,
          repairNo: searchForm.repairNo ? searchForm.repairNo.trim() : undefined,
          assetName: searchForm.assetName ? searchForm.assetName.trim() : undefined
        }
        const res = await repairApi.getRepairList(params)
        if (res.code === 200) {
          tableData.value = res.data.list
          pagination.total = res.data.total
        }
      } catch (error) {
        console.error('加载数据失败:', error)
      } finally {
        loading.value = false
      }
    }

    // 加载在用资产
    const loadInUseAssets = async () => {
      try {
        const res = await assetApi.getAssetList({
          pageNum: 1,
          pageSize: 1000,
          status: 1 // 在用
        })
        if (res.code === 200) {
          inUseAssets.value = res.data.list || []
        }
      } catch (error) {
        console.error('加载在用资产失败:', error)
      }
    }

    // 加载维修人员
    const loadRepairUsers = async () => {
      try {
        // TODO: 根据角色获取维修人员列表
        const res = await userApi.getUserList({
          pageNum: 1,
          pageSize: 1000
        })
        if (res.code === 200) {
          repairUsers.value = res.data.list || []
        }
      } catch (error) {
        console.error('加载维修人员失败:', error)
      }
    }

    // 查询
    const handleSearch = () => {
      pagination.pageNum = 1
      loadData()
    }

    // 重置
    const handleReset = () => {
      Object.assign(searchForm, {
        repairNo: '',
        assetName: '',
        status: null
      })
      handleSearch()
    }

    // 新增
    const handleAdd = () => {
      dialogTitle.value = '提交维修申请'
      dialogType.value = 'add'
      loadInUseAssets()
      Object.assign(formData, {
        id: null,
        assetId: null,
        faultDescription: '',
        faultImage: ''
      })
      fileList.value = []
      dialogVisible.value = true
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

    // 审批
    const handleApprove = (row) => {
      dialogTitle.value = '审批维修申请'
      dialogType.value = 'approve'
      formData.id = row.id
      formData.approveRemark = ''
      formData.approveResult = true
      dialogVisible.value = true
    }

    // 派单
    const handleAssign = (row) => {
      dialogTitle.value = '派单给维修人员'
      dialogType.value = 'assign'
      loadRepairUsers()
      formData.id = row.id
      formData.assigneeId = null
      dialogVisible.value = true
    }

    // 完成维修
    const handleComplete = (row) => {
      dialogTitle.value = '完成维修'
      dialogType.value = 'complete'
      formData.id = row.id
      formData.repairCost = null
      formData.repairResult = ''
      dialogVisible.value = true
    }

    // 确认
    const handleConfirm = async (row) => {
      try {
        const res = await repairApi.confirmRepair(row.id)
        if (res.code === 200) {
          ElMessage.success('确认成功')
          loadData()
        }
      } catch (error) {
        console.error('确认失败:', error)
      }
    }

    // 图片上传
    const handleImageChange = (file) => {
      // TODO: 实际上传图片到服务器
      formData.faultImage = file.url || ''
    }

    // 提交表单
    const handleSubmit = async () => {
      if (!formRef.value) return
      
      await formRef.value.validate(async (valid) => {
        if (valid) {
          submitting.value = true
          try {
            if (dialogType.value === 'add') {
              const res = await repairApi.submitRepairRequest(formData)
              if (res.code === 200) {
                ElMessage.success('提交维修申请成功')
                dialogVisible.value = false
                loadData()
              }
            } else if (dialogType.value === 'approve') {
              const res = await repairApi.approveRepairRequest(formData.id, {
                approveRemark: formData.approveRemark,
                approved: formData.approveResult
              })
              if (res.code === 200) {
                ElMessage.success('审批成功')
                dialogVisible.value = false
                loadData()
              }
            } else if (dialogType.value === 'assign') {
              const res = await repairApi.assignRepair(formData.id, {
                assigneeId: formData.assigneeId
              })
              if (res.code === 200) {
                ElMessage.success('派单成功')
                dialogVisible.value = false
                loadData()
              }
            } else if (dialogType.value === 'complete') {
              const res = await repairApi.completeRepair(formData.id, {
                repairCost: formData.repairCost,
                repairResult: formData.repairResult
              })
              if (res.code === 200) {
                ElMessage.success('完成维修成功')
                dialogVisible.value = false
                loadData()
              }
            }
          } catch (error) {
            console.error('提交失败:', error)
          } finally {
            submitting.value = false
          }
        }
      })
    }

    // 对话框关闭
    const handleDialogClose = () => {
      formRef.value?.resetFields()
    }

    // 分页
    const handleSizeChange = () => {
      loadData()
    }

    const handlePageChange = () => {
      loadData()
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

    // 获取资产名称
    const formatAssetName = (assetId) => getAssetLabel(assetId) || '未知'
    const formatUserName = (userId) => getUserName(userId) || '未知'
    const formatDeptName = (deptId) => getDeptName(deptId) || '未知'

    onMounted(() => {
      loadBasicData().catch(error => {
        console.error('加载基础数据失败:', error)
      })
      loadData()
    })

    return {
      loading,
      submitting,
      dialogVisible,
      dialogTitle,
      dialogType,
      formRef,
      searchForm,
      pagination,
      tableData,
      formData,
      formRules,
      inUseAssets,
      repairUsers,
      fileList,
      detailVisible,
      detailLoading,
      detailData,
      handleSearch,
      handleReset,
      handleAdd,
      handleDetail,
      handleApprove,
      handleAssign,
      handleComplete,
      handleConfirm,
      handleImageChange,
      handleSubmit,
      handleDialogClose,
      handleSizeChange,
      handlePageChange,
      getStatusText,
      getStatusType,
      formatAssetName,
      formatUserName,
      formatDeptName,
      hasPermission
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

.detail-wrapper {
  padding-right: 12px;
}
</style>

