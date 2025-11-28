<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2 class="page-title">投诉与建议</h2>
        <p class="page-subtitle">提交员工诉求，稽查部与高层将及时跟进处理</p>
      </div>
      <el-button type="primary" @click="openSubmitDialog">
        <el-icon><Edit /></el-icon>
        新建投诉
      </el-button>
    </div>

    <el-tabs v-model="activeTab" class="complaint-tabs">
      <el-tab-pane label="我的投诉" name="my">
        <ComplaintTable
          :loading="loadingMy"
          :list="myComplaints"
          :show-handler="true"
        />
      </el-tab-pane>
      <el-tab-pane
        v-if="canReview"
        label="投诉处理"
        name="review"
      >
        <ComplaintTable
          :loading="loadingReview"
          :list="reviewComplaints"
          :show-handler="true"
          :show-actions="true"
          @handle="openHandleDialog"
        />
      </el-tab-pane>
    </el-tabs>

    <!-- 新建投诉 -->
    <el-dialog
      v-model="submitDialogVisible"
      title="提交投诉"
      width="640px"
      destroy-on-close
    >
      <el-form
        ref="submitFormRef"
        :model="submitForm"
        :rules="submitRules"
        label-width="100px"
      >
        <el-form-item label="投诉标题" prop="title">
          <el-input v-model="submitForm.title" placeholder="请简要描述问题" />
        </el-form-item>
        <el-form-item label="优先级" prop="priority">
          <el-select v-model="submitForm.priority" placeholder="请选择优先级">
            <el-option label="普通" :value="1" />
            <el-option label="紧急" :value="2" />
            <el-option label="严重" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="投诉内容" prop="content">
          <el-input
            v-model="submitForm.content"
            type="textarea"
            :rows="6"
            placeholder="请详细描述问题、建议或诉求"
          />
        </el-form-item>
        <el-form-item label="附件说明">
          <el-input
            v-model="submitForm.attachments"
            type="textarea"
            :rows="3"
            placeholder="可填写相关附件链接或补充说明"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="submitDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmitComplaint">
          提交
        </el-button>
      </template>
    </el-dialog>

    <!-- 处理投诉 -->
    <el-dialog
      v-model="handleDialogVisible"
      title="处理投诉"
      width="520px"
      destroy-on-close
    >
      <div class="handle-info" v-if="currentComplaint">
        <div class="info-row">
          <span class="label">投诉编号：</span>
          <span>{{ currentComplaint.complaintNo }}</span>
        </div>
        <div class="info-row">
          <span class="label">投诉标题：</span>
          <span>{{ currentComplaint.title }}</span>
        </div>
        <div class="info-row">
          <span class="label">投诉人：</span>
          <span>{{ currentComplaint.applicantName }}（{{ currentComplaint.applicantDeptName || '未知部门' }}）</span>
        </div>
      </div>
      <el-form
        ref="handleFormRef"
        :model="handleForm"
        :rules="handleRules"
        label-width="100px"
      >
        <el-form-item label="处理结果" prop="status">
          <el-radio-group v-model="handleForm.status">
            <el-radio :value="1">处理中</el-radio>
            <el-radio :value="2">已完成</el-radio>
            <el-radio :value="3">已驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处理意见" prop="result">
          <el-input
            v-model="handleForm.result"
            type="textarea"
            :rows="4"
            placeholder="请填写处理意见或改进措施"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="handleForm.remark"
            type="textarea"
            :rows="3"
            placeholder="可以补充额外说明"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="handleLoading" @click="handleComplaint">
          确认
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import complaintApi from '@/api/complaint'
import { hasPermission } from '@/utils/auth'
import ComplaintTable from './components/ComplaintTable.vue'
import { Edit } from '@element-plus/icons-vue'

export default {
  name: 'ComplaintCenter',
  components: {
    ComplaintTable,
    Edit
  },
  setup() {
    const activeTab = ref('my')
    const loadingMy = ref(false)
    const loadingReview = ref(false)
    const myComplaints = ref([])
    const reviewComplaints = ref([])

    const submitDialogVisible = ref(false)
    const submitLoading = ref(false)
    const submitFormRef = ref(null)
    const submitForm = reactive({
      title: '',
      priority: 1,
      content: '',
      attachments: ''
    })
    const submitRules = {
      title: [{ required: true, message: '请输入投诉标题', trigger: 'blur' }],
      priority: [{ required: true, message: '请选择优先级', trigger: 'change' }],
      content: [{ required: true, message: '请输入投诉内容', trigger: 'blur' }]
    }

    const handleDialogVisible = ref(false)
    const handleLoading = ref(false)
    const handleFormRef = ref(null)
    const handleForm = reactive({
      status: 2,
      result: '',
      remark: ''
    })
    const handleRules = {
      status: [{ required: true, message: '请选择处理状态', trigger: 'change' }],
      result: [{ required: true, message: '请填写处理意见', trigger: 'blur' }]
    }
    const currentComplaint = ref(null)

    const canReview = computed(() => hasPermission('complaint:list') || hasPermission('complaint:handle'))

    const statusText = {
      0: '待处理',
      1: '处理中',
      2: '已完成',
      3: '已驳回'
    }

    const statusTag = {
      0: 'warning',
      1: 'info',
      2: 'success',
      3: 'danger'
    }

    const loadMyComplaints = async () => {
      loadingMy.value = true
      try {
        const res = await complaintApi.getMyList()
        if (res.code === 200) {
          myComplaints.value = res.data || []
        }
      } finally {
        loadingMy.value = false
      }
    }

    const loadReviewComplaints = async () => {
      if (!canReview.value) return
      loadingReview.value = true
      try {
        const res = await complaintApi.getReviewList()
        if (res.code === 200) {
          reviewComplaints.value = res.data || []
        }
      } finally {
        loadingReview.value = false
      }
    }

    const openSubmitDialog = () => {
      submitDialogVisible.value = true
      Object.assign(submitForm, {
        title: '',
        priority: 1,
        content: '',
        attachments: ''
      })
    }

    const handleSubmitComplaint = () => {
      if (!submitFormRef.value) return
      submitFormRef.value.validate(async (valid) => {
        if (!valid) return
        submitLoading.value = true
        try {
          const res = await complaintApi.submit(submitForm)
          if (res.code === 200) {
            ElMessage.success('提交成功，稽查部将尽快跟进')
            submitDialogVisible.value = false
            await loadMyComplaints()
            if (canReview.value) {
              await loadReviewComplaints()
            }
          }
        } finally {
          submitLoading.value = false
        }
      })
    }

    const openHandleDialog = (row) => {
      currentComplaint.value = row
      Object.assign(handleForm, {
        status: row.status === 0 ? 1 : row.status,
        result: row.handleResult || '',
        remark: row.remark || ''
      })
      handleDialogVisible.value = true
    }

    const handleComplaint = () => {
      if (!handleFormRef.value || !currentComplaint.value) return
      handleFormRef.value.validate(async (valid) => {
        if (!valid) return
        handleLoading.value = true
        try {
          const res = await complaintApi.handle(currentComplaint.value.id, handleForm)
          if (res.code === 200) {
            ElMessage.success('处理结果已提交')
            handleDialogVisible.value = false
            await loadReviewComplaints()
            await loadMyComplaints()
          }
        } finally {
          handleLoading.value = false
        }
      })
    }

    onMounted(async () => {
      await loadMyComplaints()
      await loadReviewComplaints()
    })

    return {
      activeTab,
      loadingMy,
      loadingReview,
      myComplaints,
      reviewComplaints,
      submitDialogVisible,
      submitForm,
      submitFormRef,
      submitRules,
      submitLoading,
      handleDialogVisible,
      handleForm,
      handleFormRef,
      handleRules,
      handleLoading,
      currentComplaint,
      statusText,
      statusTag,
      canReview,
      openSubmitDialog,
      handleSubmitComplaint,
      openHandleDialog,
      handleComplaint
    }
  }
}
</script>

<style scoped>
.page-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px;
  border-radius: 18px;
  background: linear-gradient(120deg, rgba(59, 130, 246, 0.12), rgba(59, 130, 246, 0.04));
  box-shadow: 0 18px 32px rgba(59, 130, 246, 0.14);
}

.page-title {
  margin: 0;
  font-size: 20px;
  color: #1f2937;
}

.page-subtitle {
  margin: 4px 0 0;
  color: #6b7280;
  font-size: 13px;
}

.complaint-tabs {
  background: #fff;
  border-radius: 18px;
  padding: 16px 24px;
  box-shadow: 0 18px 32px rgba(31, 41, 55, 0.08);
}

.handle-info {
  padding: 12px 16px;
  margin-bottom: 16px;
  border-radius: 12px;
  background: rgba(59, 130, 246, 0.08);
  color: #1f2937;
  font-size: 14px;
  line-height: 1.6;
}

.handle-info .info-row {
  display: flex;
  gap: 8px;
  margin-bottom: 6px;
}

.handle-info .info-row:last-child {
  margin-bottom: 0;
}

.handle-info .label {
  color: #3b82f6;
  font-weight: 600;
}
</style>

