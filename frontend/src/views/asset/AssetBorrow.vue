<template>
  <div class="page-container">
    <!-- 查询表单 -->
    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="领用单号">
          <el-input v-model="searchForm.borrowNo" placeholder="请输入领用单号" clearable />
        </el-form-item>
        <el-form-item label="资产名称">
          <el-input v-model="searchForm.assetName" placeholder="请输入资产名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待审批" :value="0" />
            <el-option label="已领用" :value="1" />
            <el-option label="已归还" :value="2" />
            <el-option label="已拒绝" :value="3" />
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
        <el-button type="primary" @click="handleAdd" v-if="hasPermission('asset:borrow:add')">
          <el-icon><Plus /></el-icon>
          提交领用申请
        </el-button>
      </div>

      <!-- 数据表格 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        style="width: 100%"
      >
        <el-table-column prop="borrowNo" label="领用单号" width="150" />
        <el-table-column prop="assetId" label="资产" width="180">
          <template #default="{ row }">
            {{ formatAssetName(row.assetId) }}
          </template>
        </el-table-column>
        <el-table-column prop="borrowerId" label="领用人" width="120">
          <template #default="{ row }">
            {{ formatUserName(row.borrowerId) }}
          </template>
        </el-table-column>
        <el-table-column prop="purpose" label="领用用途" />
        <el-table-column prop="borrowDate" label="领用日期" width="120" />
        <el-table-column prop="expectedReturnDate" label="预计归还日期" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="returnDate" label="归还日期" width="120" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleDetail(row)" size="small">
              详情
            </el-button>
            <el-button
              link
              type="success"
              @click="handleApprove(row)"
              v-if="row.status === 0 && hasPermission('asset:borrow:approve')"
              size="small"
            >
              审批
            </el-button>
            <el-button
              link
              type="warning"
              @click="handleReturn(row)"
              v-if="row.status === 1 && hasPermission('asset:borrow:return')"
              size="small"
            >
              归还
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

    <!-- 新增/审批/归还对话框 -->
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
        <el-form-item label="选择资产" prop="assetId" v-if="dialogType === 'add'">
          <el-select v-model="formData.assetId" placeholder="请选择资产（仅显示闲置资产）" style="width: 100%" filterable>
            <el-option
              v-for="item in availableAssets"
              :key="item.id"
              :label="`${item.assetName} (${item.assetCode})`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="领用用途" prop="purpose" v-if="dialogType === 'add'">
          <el-input v-model="formData.purpose" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="领用日期" prop="borrowDate" v-if="dialogType === 'add'">
          <el-date-picker
            v-model="formData.borrowDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="预计归还日期" prop="expectedReturnDate" v-if="dialogType === 'add'">
          <el-date-picker
            v-model="formData.expectedReturnDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="审批意见" prop="approveRemark" v-if="dialogType === 'approve'">
          <el-input v-model="formData.approveRemark" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item v-if="dialogType === 'approve'">
          <el-radio-group v-model="formData.approveResult">
            <el-radio :value="true">通过</el-radio>
            <el-radio :value="false">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="归还备注" prop="returnRemark" v-if="dialogType === 'return'">
          <el-input v-model="formData.returnRemark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <el-drawer
      v-model="detailVisible"
      title="领用单详情"
      size="480px"
      destroy-on-close
    >
      <div v-loading="detailLoading" class="detail-wrapper">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="领用单号">{{ detailData.borrowNo }}</el-descriptions-item>
          <el-descriptions-item label="资产">{{ formatAssetName(detailData.assetId) }}</el-descriptions-item>
          <el-descriptions-item label="领用人">{{ formatUserName(detailData.borrowerId) }}</el-descriptions-item>
          <el-descriptions-item label="领用部门">{{ formatDeptName(detailData.deptId) }}</el-descriptions-item>
          <el-descriptions-item label="领用用途">{{ detailData.purpose || '-' }}</el-descriptions-item>
          <el-descriptions-item label="领用日期">{{ detailData.borrowDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="预计归还日期">{{ detailData.expectedReturnDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(detailData.status)">
              {{ getStatusText(detailData.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="审批人">{{ formatUserName(detailData.approverId) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审批时间">{{ detailData.approveTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审批备注">{{ detailData.approveRemark || '-' }}</el-descriptions-item>
          <el-descriptions-item label="归还日期">{{ detailData.returnDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="归还备注">{{ detailData.returnRemark || '-' }}</el-descriptions-item>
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
import borrowApi from '@/api/borrow'
import assetApi from '@/api/asset'
import { hasPermission } from '@/utils/auth'
import { useBasicData } from '@/hooks/useBasicData'

export default {
  name: 'AssetBorrow',
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const dialogVisible = ref(false)
    const dialogTitle = ref('提交领用申请')
    const dialogType = ref('add')
    const formRef = ref(null)
    const availableAssets = ref([])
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
      borrowNo: '',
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
      purpose: '',
      borrowDate: null,
      expectedReturnDate: null,
      approveRemark: '',
      approveResult: true,
      returnRemark: ''
    })

    const formRules = {
      assetId: [{ required: true, message: '请选择资产', trigger: 'change' }],
      purpose: [{ required: true, message: '请输入领用用途', trigger: 'blur' }],
      borrowDate: [{ required: true, message: '请选择领用日期', trigger: 'change' }]
    }

    // 加载数据
    const loadData = async () => {
      loading.value = true
      try {
        const params = {
          pageNum: pagination.pageNum,
          pageSize: pagination.pageSize,
          borrowNo: searchForm.borrowNo || undefined,
          status: searchForm.status,
          assetName: searchForm.assetName ? searchForm.assetName.trim() : undefined
        }
        const res = await borrowApi.getBorrowList(params)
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

    // 加载可领用资产（闲置状态）
    const loadAvailableAssets = async () => {
      try {
        const res = await assetApi.getAssetList({
          pageNum: 1,
          pageSize: 1000,
          status: 0 // 闲置
        })
        if (res.code === 200) {
          availableAssets.value = res.data.list || []
        }
      } catch (error) {
        console.error('加载可领用资产失败:', error)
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
        borrowNo: '',
        assetName: '',
        status: null
      })
      handleSearch()
    }

    // 新增
    const handleAdd = () => {
      dialogTitle.value = '提交领用申请'
      dialogType.value = 'add'
      loadAvailableAssets()
      Object.assign(formData, {
        id: null,
        assetId: null,
        purpose: '',
        borrowDate: null,
        expectedReturnDate: null
      })
      dialogVisible.value = true
    }

    // 详情
    const handleDetail = async (row) => {
      detailVisible.value = true
      detailLoading.value = true
      try {
        const res = await borrowApi.getBorrowById(row.id)
        if (res.code === 200) {
          detailData.value = res.data
        }
      } catch (error) {
        console.error('加载领用单详情失败:', error)
      } finally {
        detailLoading.value = false
      }
    }

    // 审批
    const handleApprove = (row) => {
      dialogTitle.value = '审批领用申请'
      dialogType.value = 'approve'
      formData.id = row.id
      formData.approveRemark = ''
      formData.approveResult = true
      dialogVisible.value = true
    }

    // 归还
    const handleReturn = (row) => {
      dialogTitle.value = '归还资产'
      dialogType.value = 'return'
      formData.id = row.id
      formData.returnRemark = ''
      dialogVisible.value = true
    }

    // 提交表单
    const handleSubmit = async () => {
      if (!formRef.value) return
      
      await formRef.value.validate(async (valid) => {
        if (valid) {
          submitting.value = true
          try {
            if (dialogType.value === 'add') {
              const res = await borrowApi.submitBorrowRequest(formData)
              if (res.code === 200) {
                ElMessage.success('提交领用申请成功')
                dialogVisible.value = false
                loadData()
              }
            } else if (dialogType.value === 'approve') {
              const res = await borrowApi.approveBorrowRequest(formData.id, {
                approveRemark: formData.approveRemark,
                approved: formData.approveResult
              })
              if (res.code === 200) {
                ElMessage.success('审批成功')
                dialogVisible.value = false
                loadData()
              }
            } else if (dialogType.value === 'return') {
              const res = await borrowApi.returnAsset(formData.id, {
                returnRemark: formData.returnRemark
              })
              if (res.code === 200) {
                ElMessage.success('归还成功')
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
        1: '已领用',
        2: '已归还',
        3: '已拒绝'
      }
      return statusMap[status] || '未知'
    }

    // 状态类型
    const getStatusType = (status) => {
      const typeMap = {
        0: 'info',
        1: 'success',
        2: 'primary',
        3: 'danger'
      }
      return typeMap[status] || 'info'
    }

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
      availableAssets,
      detailVisible,
      detailLoading,
      detailData,
      handleSearch,
      handleReset,
      handleAdd,
      handleDetail,
      handleApprove,
      handleReturn,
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

