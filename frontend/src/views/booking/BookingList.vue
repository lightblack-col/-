<template>
  <div class="page-container">
    <!-- 查询表单 -->
    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="资源">
          <el-select v-model="searchForm.assetId" placeholder="请选择资源" clearable filterable>
            <el-option
              v-for="item in resources"
              :key="item.id"
              :label="formatAssetName(item.id)"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="预约状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待确认" :value="0" />
            <el-option label="已预约" :value="1" />
            <el-option label="已取消" :value="2" />
            <el-option label="已完成" :value="3" />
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
        <el-button type="primary" @click="handleAdd" v-if="hasPermission('booking:add')">
          <el-icon><Plus /></el-icon>
          创建预约
        </el-button>
        <el-button type="info" @click="$router.push('/booking/calendar')" v-if="hasPermission('booking:calendar')">
          <el-icon><Calendar /></el-icon>
          预约日历
        </el-button>
        <el-button type="success" plain @click="handleGoMyBooking" v-if="hasPermission('booking:my')">
          <el-icon><User /></el-icon>
          我的预约
        </el-button>
      </div>

      <!-- 数据表格 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        style="width: 100%"
      >
        <el-table-column prop="bookingNo" label="预约单号" width="150" />
        <el-table-column prop="assetId" label="资源" width="180">
          <template #default="{ row }">
            {{ formatAssetName(row.assetId) }}
          </template>
        </el-table-column>
        <el-table-column prop="title" label="预约事项" />
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="endTime" label="结束时间" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
              link
              type="danger"
              @click="handleCancel(row.id)"
              v-if="row.status === 1 && hasPermission('booking:cancel')"
            >
              取消预约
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

    <!-- 创建预约对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="创建预约"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="选择资源" prop="assetId">
          <el-select v-model="formData.assetId" placeholder="请选择资源" style="width: 100%" filterable>
            <el-option
              v-for="item in bookableResources"
              :key="item.id"
              :label="formatAssetName(item.id)"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="预约事项" prop="title">
          <el-input v-model="formData.title" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="formData.startTime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="formData.endTime"
            type="datetime"
            placeholder="选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="formData.remark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import bookingApi from '@/api/booking'
import { hasPermission } from '@/utils/auth'
import { useBasicData } from '@/hooks/useBasicData'
import { useRouter } from 'vue-router'
import dayjs from 'dayjs'

export default {
  name: 'BookingList',
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const dialogVisible = ref(false)
    const formRef = ref(null)
    const router = useRouter()
    const {
      loadBasicData,
      assetList,
      getAssetLabel
    } = useBasicData()
    
    const searchForm = reactive({
      assetId: null,
      status: null
    })

    const pagination = reactive({
      pageNum: 1,
      pageSize: 10,
      total: 0
    })

    const tableData = ref([])
    const resources = assetList
    const bookableResources = computed(() => resources.value.filter(item => item.isBookable === 1))

    const formData = reactive({
      assetId: null,
      title: '',
      startTime: null,
      endTime: null,
      remark: ''
    })

    const formRules = {
      assetId: [{ required: true, message: '请选择资源', trigger: 'change' }],
      title: [{ required: true, message: '请输入预约事项', trigger: 'blur' }],
      startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
      endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
    }

    // 加载数据
    const loadData = async () => {
      loading.value = true
      try {
        const params = {
          pageNum: pagination.pageNum,
          pageSize: pagination.pageSize,
          assetId: searchForm.assetId || undefined,
          status: searchForm.status !== null ? searchForm.status : undefined
        }
        const res = await bookingApi.getBookingList(params)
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

    // 查询
    const handleSearch = () => {
      pagination.pageNum = 1
      loadData()
    }

    // 重置
    const handleReset = () => {
      Object.assign(searchForm, {
        assetId: null,
        status: null
      })
      handleSearch()
    }

    // 新增
    const handleAdd = () => {
      const defaultAsset = bookableResources.value[0]
      Object.assign(formData, {
        assetId: defaultAsset ? defaultAsset.id : null,
        title: '',
        startTime: null,
        endTime: null,
        remark: ''
      })
      dialogVisible.value = true
    }

    // 取消预约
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

    // 提交表单
    const handleSubmit = async () => {
      if (!formRef.value) return
      
      await formRef.value.validate(async (valid) => {
        if (valid) {
          submitting.value = true
          try {
            const payload = {
              assetId: formData.assetId,
              title: formData.title,
              startTime: formData.startTime ? dayjs(formData.startTime).format('YYYY-MM-DD HH:mm:ss') : null,
              endTime: formData.endTime ? dayjs(formData.endTime).format('YYYY-MM-DD HH:mm:ss') : null,
              remark: formData.remark
            }
            const res = await bookingApi.createBooking(payload)
            if (res.code === 200) {
              ElMessage.success('创建预约成功')
              dialogVisible.value = false
              loadData()
            }
          } catch (error) {
            console.error('创建预约失败:', error)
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

    const handleGoMyBooking = () => {
      router.push('/booking/my')
    }

    // 状态文本
    const getStatusText = (status) => {
      const statusMap = {
        0: '待确认',
        1: '已预约',
        2: '已取消',
        3: '已完成'
      }
      return statusMap[status] || '未知'
    }

    // 状态类型
    const getStatusType = (status) => {
      const typeMap = {
        0: 'info',
        1: 'success',
        2: 'warning',
        3: ''
      }
      return typeMap[status] || ''
    }

    const formatAssetName = (assetId) => getAssetLabel(assetId) || '未知'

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
      formRef,
      searchForm,
      pagination,
      tableData,
      formData,
      formRules,
      resources,
      bookableResources,
      handleSearch,
      handleReset,
      handleAdd,
      handleCancel,
      handleSubmit,
      handleDialogClose,
      handleSizeChange,
      handlePageChange,
      handleGoMyBooking,
      getStatusText,
      getStatusType,
      formatAssetName,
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
</style>

