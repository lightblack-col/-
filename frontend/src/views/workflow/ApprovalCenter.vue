<template>
  <div class="page-container approval-center">
    <el-row :gutter="16" class="summary-row">
      <el-col :xs="12" :sm="6" v-for="item in summaryCards" :key="item.moduleType">
        <div
          class="summary-card"
          :class="{ active: activeModule === item.moduleType }"
          @click="setActiveModule(item.moduleType)"
        >
          <div class="summary-card__header">
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.moduleName }}</span>
          </div>
          <div class="summary-card__count">{{ item.pendingCount }}</div>
          <div class="summary-card__tag">{{ item.tag }}</div>
        </div>
      </el-col>
    </el-row>

    <el-card shadow="hover" class="list-card">
      <template #header>
        <div class="card-header">
          <div class="card-header__title">
            <span class="dot"></span>
            审批待办列表
          </div>
          <el-button type="primary" text @click="fetchData" :loading="loading">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="filteredTasks"
        stripe
        class="approval-table"
        empty-text="暂无待审批任务"
      >
        <el-table-column label="业务单号" width="160">
          <template #default="{ row }">
            <span class="business-no">{{ row.businessNo }}</span>
          </template>
        </el-table-column>
        <el-table-column label="模块" width="120" prop="moduleName" />
        <el-table-column label="标题">
          <template #default="{ row }">
            <div class="title-cell">
              <span class="title">{{ row.title || '—' }}</span>
              <el-link
                v-if="row.routePath"
                class="detail-link"
                type="primary"
                :underline="false"
                @click="goToModule(row.routePath)"
              >
                查看
              </el-link>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="申请人" prop="applicantName" width="120" />
        <el-table-column label="申请部门" prop="deptName" width="160" />
        <el-table-column label="提交时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.submitTime) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag effect="plain" type="warning">{{ row.statusLabel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              type="success"
              size="small"
              plain
              @click="openHandleDialog(row, true)"
            >
              通过
            </el-button>
            <el-button
              type="danger"
              size="small"
              plain
              @click="openHandleDialog(row, false)"
            >
              驳回
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialog.visible"
      :title="dialog.approved ? '通过审批' : '驳回审批'"
      width="460px"
      class="approve-dialog"
    >
      <el-form label-width="80px">
        <el-form-item label="审批意见">
          <el-input
            v-model="dialog.remark"
            type="textarea"
            :placeholder="dialog.approved ? '可以为空' : '请输入驳回原因'"
            :autosize="{ minRows: 3, maxRows: 6 }"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="dialog.loading" @click="submitHandle">
          确认
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import approvalApi from '@/api/approval'
import dayjs from 'dayjs'
import { useRouter } from 'vue-router'
import {
  Document,
  Memo,
  MagicStick,
  Delete,
  Refresh
} from '@element-plus/icons-vue'

const router = useRouter()

const loading = ref(false)
const summary = ref({
  totalPending: 0,
  moduleStats: [],
  tasks: []
})
const activeModule = ref('all')
const dialog = reactive({
  visible: false,
  approved: true,
  remark: '',
  current: null,
  loading: false
})

const moduleConfig = {
  purchase: { icon: Document, tag: '资产申购' },
  borrow: { icon: Memo, tag: '资产领用' },
  repair: { icon: MagicStick, tag: '资产维修' },
  scrap: { icon: Delete, tag: '资产报废' }
}

const summaryCards = computed(() => {
  const stats = summary.value.moduleStats || []
  return [
    {
      moduleType: 'all',
      moduleName: '全部任务',
      icon: Refresh,
      pendingCount: summary.value.totalPending || 0,
      tag: '全部'
    },
    ...stats.map(item => ({
      moduleType: item.moduleType,
      moduleName: item.moduleName,
      icon: moduleConfig[item.moduleType]?.icon || Document,
      pendingCount: item.pendingCount,
      tag: moduleConfig[item.moduleType]?.tag || item.moduleName
    }))
  ]
})

const filteredTasks = computed(() => {
  if (activeModule.value === 'all') {
    return summary.value.tasks || []
  }
  return (summary.value.tasks || []).filter(
    item => item.moduleType === activeModule.value
  )
})

const setActiveModule = moduleType => {
  activeModule.value = moduleType
}

const formatDate = value => {
  if (!value) return '—'
  return dayjs(value).format('YYYY-MM-DD HH:mm')
}

const fetchData = async () => {
  loading.value = true
  try {
    const { data } = await approvalApi.getTasks()
    summary.value = data || { totalPending: 0, moduleStats: [], tasks: [] }
  } finally {
    loading.value = false
  }
}

const openHandleDialog = (row, approved) => {
  dialog.visible = true
  dialog.approved = approved
  dialog.remark = ''
  dialog.current = row
}

const submitHandle = async () => {
  if (!dialog.current) {
    return
  }
  if (dialog.visible && dialog.approved === false && !dialog.remark.trim()) {
    ElMessage.warning('请填写驳回原因')
    return
  }

  dialog.loading = true
  try {
    await approvalApi.handle({
      moduleType: dialog.current.moduleType,
      businessId: dialog.current.businessId,
      approved: dialog.approved,
      remark: dialog.remark
    })
    ElMessage.success(dialog.approved ? '审批通过' : '已驳回')
    dialog.visible = false
    fetchData()
  } finally {
    dialog.loading = false
  }
}

const goToModule = routePath => {
  if (!routePath) return
  router.push(routePath)
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.approval-center {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.summary-row {
  margin-bottom: -12px;
}

.summary-card {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.95), rgba(37, 99, 235, 0.82));
  border-radius: 16px;
  padding: 18px 20px;
  color: #fff;
  cursor: pointer;
  box-shadow: 0 12px 30px rgba(37, 99, 235, 0.25);
  transition: transform 0.25s ease, box-shadow 0.25s ease;
  margin-bottom: 16px;
}

.summary-card.active,
.summary-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 16px 36px rgba(37, 99, 235, 0.35);
}

.summary-card__header {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.summary-card__header .el-icon {
  font-size: 18px;
}

.summary-card__count {
  font-size: 32px;
  font-weight: 700;
  margin: 12px 0 6px;
}

.summary-card__tag {
  font-size: 13px;
  opacity: 0.85;
}

.list-card {
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(59, 130, 246, 0.12);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 4px 0;
}

.card-header__title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 16px;
  color: #1d4ed8;
}

.card-header__title .dot {
  width: 8px;
  height: 8px;
  background: #1d4ed8;
  border-radius: 50%;
  display: inline-flex;
}

.approval-table :deep(.el-link.detail-link) {
  font-size: 13px;
  margin-left: 12px;
}

.title-cell {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.title {
  color: #1f2937;
}

.business-no {
  font-weight: 600;
  color: #1d4ed8;
}

.approve-dialog :deep(.el-dialog__body) {
  padding-top: 12px;
}
</style>

