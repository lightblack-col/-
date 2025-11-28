<template>
  <div class="page-container">
    <!-- 查询表单 -->
    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="报废单号">
          <el-input v-model="searchForm.scrapNo" placeholder="请输入报废单号" clearable />
        </el-form-item>
        <el-form-item label="资产名称">
          <el-input v-model="searchForm.assetName" placeholder="请输入资产名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待审批" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
            <el-option label="已报废" :value="3" />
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
        <el-button type="primary" @click="handleAdd" v-if="hasPermission('asset:scrap:add')">
          <el-icon><Plus /></el-icon>
          提交报废申请
        </el-button>
      </div>

      <!-- 数据表格 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        style="width: 100%"
      >
        <el-table-column prop="scrapNo" label="报废单号" width="150" />
        <el-table-column prop="assetId" label="资产" width="180">
          <template #default="{ row }">
            {{ formatAssetName(row.assetId) }}
          </template>
        </el-table-column>
        <el-table-column prop="applicantId" label="申请人" width="120">
          <template #default="{ row }">
            {{ formatUserName(row.applicantId) }}
          </template>
        </el-table-column>
        <el-table-column prop="scrapReason" label="报废原因" min-width="200" />
        <el-table-column prop="estimatedValue" label="资产残值" width="120">
          <template #default="{ row }">
            {{ row.estimatedValue ? `¥${row.estimatedValue}` : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="scrapDate" label="报废日期" width="120" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleDetail(row)" size="small">
              详情
            </el-button>
            <el-button
              link
              type="success"
              @click="handleApprove(row)"
              v-if="row.status === 0 && hasPermission('asset:scrap:approve')"
              size="small"
            >
              审批
            </el-button>
            <el-button
              link
              type="warning"
              @click="handleExecute(row)"
              v-if="row.status === 1 && hasPermission('asset:scrap:execute')"
              size="small"
            >
              执行报废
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

    <!-- 新增/审批对话框 -->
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
          <el-select v-model="formData.assetId" placeholder="请选择资产" style="width: 100%" filterable>
            <el-option
              v-for="item in allAssets"
              :key="item.id"
              :label="`${item.assetName} (${item.assetCode})`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="报废原因" prop="scrapReason" v-if="dialogType === 'add'">
          <el-input v-model="formData.scrapReason" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="资产残值" prop="estimatedValue" v-if="dialogType === 'add'">
          <el-input-number v-model="formData.estimatedValue" :precision="2" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="审批意见" prop="approveRemark" v-if="dialogType === 'approve'">
          <el-input v-model="formData.approveRemark" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="审批结果" prop="approveResult" v-if="dialogType === 'approve'">
          <el-radio-group v-model="formData.approveResult">
            <el-radio :value="true">通过</el-radio>
            <el-radio :value="false">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <el-drawer
      v-model="detailVisible"
      title="报废单详情"
      size="480px"
      destroy-on-close
    >
      <div v-loading="detailLoading" class="detail-wrapper">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="报废单号">{{ detailData.scrapNo }}</el-descriptions-item>
          <el-descriptions-item label="资产">{{ formatAssetName(detailData.assetId) }}</el-descriptions-item>
          <el-descriptions-item label="申请人">{{ formatUserName(detailData.applicantId) }}</el-descriptions-item>
          <el-descriptions-item label="申请部门">{{ formatDeptName(detailData.deptId) }}</el-descriptions-item>
          <el-descriptions-item label="报废原因">{{ detailData.scrapReason || '-' }}</el-descriptions-item>
          <el-descriptions-item label="资产残值">{{ detailData.estimatedValue ? `¥${detailData.estimatedValue}` : '-' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(detailData.status)">
              {{ getStatusText(detailData.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="审批人">{{ formatUserName(detailData.approverId) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审批时间">{{ detailData.approveTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审批意见">{{ detailData.approveRemark || '-' }}</el-descriptions-item>
          <el-descriptions-item label="报废日期">{{ detailData.scrapDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ detailData.createTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ detailData.updateTime || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-drawer>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import scrapApi from '@/api/scrap'
import assetApi from '@/api/asset'
import { hasPermission } from '@/utils/auth'
import { useBasicData } from '@/hooks/useBasicData'

export default {
  name: 'AssetScrap',
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const dialogVisible = ref(false)
    const dialogTitle = ref('提交报废申请')
    const dialogType = ref('add')
    const formRef = ref(null)
    const allAssets = ref([])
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
      scrapNo: '',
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
      scrapReason: '',
      estimatedValue: null,
      approveRemark: '',
      approveResult: true
    })

    const formRules = {
      assetId: [{ required: true, message: '请选择资产', trigger: 'change' }],
      scrapReason: [{ required: true, message: '请输入报废原因', trigger: 'blur' }]
    }

    // 加载数据
    const loadData = async () => {
      loading.value = true
      try {
        const params = {
          pageNum: pagination.pageNum,
          pageSize: pagination.pageSize,
          ...searchForm
        }
        const res = await scrapApi.getScrapList(params)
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

    // 加载所有资产
    const loadAllAssets = async () => {
      try {
        const res = await assetApi.getAssetList({
          pageNum: 1,
          pageSize: 1000
        })
        if (res.code === 200) {
          allAssets.value = res.data.list || []
        }
      } catch (error) {
        console.error('加载资产失败:', error)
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
        scrapNo: '',
        assetName: '',
        status: null
      })
      handleSearch()
    }

    // 新增
    const handleAdd = () => {
      dialogTitle.value = '提交报废申请'
      dialogType.value = 'add'
      loadAllAssets()
      Object.assign(formData, {
        id: null,
        assetId: null,
        scrapReason: '',
        estimatedValue: null
      })
      dialogVisible.value = true
    }

    // 详情
    const handleDetail = async (row) => {
      detailVisible.value = true
      detailLoading.value = true
      try {
        const res = await scrapApi.getScrapById(row.id, { suppressErrorMessage: true })
        if (res.code === 200) {
          detailData.value = res.data
        } else {
          detailData.value = { ...row }
        }
      } catch (error) {
        detailData.value = { ...row }
      } finally {
        detailLoading.value = false
      }
    }

    // 审批
    const handleApprove = (row) => {
      dialogTitle.value = '审批报废申请'
      dialogType.value = 'approve'
      formData.id = row.id
      formData.approveRemark = ''
      formData.approveResult = true
      dialogVisible.value = true
    }

    // 执行报废
    const handleExecute = async (row) => {
      try {
        await ElMessageBox.confirm('确定要执行报废吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const res = await scrapApi.executeScrap(row.id)
        if (res.code === 200) {
          ElMessage.success('执行报废成功')
          loadData()
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('执行报废失败:', error)
        }
      }
    }

    // 提交表单
    const handleSubmit = async () => {
      if (!formRef.value) return
      
      await formRef.value.validate(async (valid) => {
        if (valid) {
          submitting.value = true
          try {
            if (dialogType.value === 'add') {
              const res = await scrapApi.submitScrapRequest(formData)
              if (res.code === 200) {
                ElMessage.success('提交报废申请成功')
                dialogVisible.value = false
                loadData()
              }
            } else if (dialogType.value === 'approve') {
              const res = await scrapApi.approveScrapRequest(formData.id, {
                remark: formData.approveRemark,
                approved: formData.approveResult
              })
              if (res.code === 200) {
                ElMessage.success('审批成功')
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
        3: '已报废'
      }
      return statusMap[status] || '未知'
    }

    // 状态类型
    const getStatusType = (status) => {
      const typeMap = {
        0: 'info',
        1: 'success',
        2: 'danger',
        3: 'success'
      }
      return typeMap[status] || ''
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
      allAssets,
      detailVisible,
      detailLoading,
      detailData,
      handleSearch,
      handleReset,
      handleAdd,
      handleDetail,
      handleApprove,
      handleExecute,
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

