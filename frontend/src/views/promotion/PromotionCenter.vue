<template>
  <div class="page-container">
    <div class="page-header">
      <div>
        <h2 class="page-title">晋升通道</h2>
        <p class="page-subtitle">提交晋升申请，满足职级差与评审机制后方可晋升</p>
      </div>
      <el-button type="primary" @click="openApplyDialog">
        <el-icon><UploadFilled /></el-icon>
        发起晋升申请
      </el-button>
    </div>

    <el-tabs v-model="activeTab" class="promotion-tabs">
      <el-tab-pane label="我的晋升申请" name="my">
        <PromotionTable
          :loading="loadingMy"
          :list="myPromotions"
          :status-text="statusText"
          :grade-text="gradeText"
          :show-vote-column="false"
          @show-detail="openDetail"
        />
      </el-tab-pane>
      <el-tab-pane
        v-if="canVote"
        label="需要我投票"
        name="vote"
      >
        <PromotionTable
          :loading="loadingPending"
          :list="pendingPromotions"
          :status-text="statusText"
          :grade-text="gradeText"
          :show-vote-column="true"
          @vote="openVoteDialog"
          @show-detail="openDetail"
        />
      </el-tab-pane>
    </el-tabs>

    <!-- 晋升申请 -->
    <el-dialog
      v-model="applyDialogVisible"
      title="发起晋升申请"
      width="520px"
      destroy-on-close
    >
      <el-form
        ref="applyFormRef"
        :model="applyForm"
        :rules="applyRules"
        label-width="100px"
      >
        <el-form-item label="当前职级">
          <el-input v-model="currentGradeDisplay" disabled />
        </el-form-item>
        <el-form-item label="目标职级" prop="targetGrade">
          <el-select
            v-model="applyForm.targetGrade"
            placeholder="请选择目标职级"
            style="width: 100%"
          >
            <el-option
              v-for="item in availableTargetGrades"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="晋升理由" prop="reason">
          <el-input
            v-model="applyForm.reason"
            type="textarea"
            :rows="5"
            placeholder="请描述工作成绩、成果等支撑材料"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="applyDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="applyLoading" @click="submitPromotion">
          提交
        </el-button>
      </template>
    </el-dialog>

    <!-- 投票 -->
    <el-dialog
      v-model="voteDialogVisible"
      title="晋升投票"
      width="480px"
      destroy-on-close
    >
      <div class="vote-info" v-if="currentPromotion">
        <div class="info-row">
          <span class="label">申请人：</span>
          <span>{{ currentPromotion.applicantName }}（{{ currentPromotion.applicantDeptName || '未知部门' }}）</span>
        </div>
        <div class="info-row">
          <span class="label">申请晋升：</span>
          <span>{{ gradeText[currentPromotion.currentGrade] }} → {{ gradeText[currentPromotion.targetGrade] }}</span>
        </div>
        <div class="info-row">
          <span class="label">晋升理由：</span>
          <span>{{ currentPromotion.reason }}</span>
        </div>
      </div>
      <el-form
        ref="voteFormRef"
        :model="voteForm"
        :rules="voteRules"
        label-width="100px"
      >
        <el-form-item label="投票结果" prop="approve">
          <el-radio-group v-model="voteForm.approve">
            <el-radio :value="true">同意晋升</el-radio>
            <el-radio :value="false">不同意</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="意见说明">
          <el-input
            v-model="voteForm.remark"
            type="textarea"
            :rows="4"
            placeholder="可填写支持或反对的理由"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="voteDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="voteLoading" @click="submitVote">
          确认投票
        </el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer
      v-model="detailVisible"
      :size="drawerSize"
      :with-header="true"
    >
      <template #header>
        <div class="drawer-header">
          <span>{{ detailData?.requestNo || '晋升详情' }}</span>
          <div class="drawer-actions">
            <el-button
              type="primary"
              :icon="Printer"
              size="small"
              @click="handlePrint"
              :disabled="!detailData"
            >
              打印
            </el-button>
          </div>
        </div>
      </template>
      <div v-if="detailData" class="detail-wrapper" id="promotion-detail-content">
        <!-- 状态卡片 -->
        <div class="status-card" :class="`status-${detailData.status}`">
          <div class="status-icon">
            <el-icon v-if="detailData.status === 2" :size="32"><CircleCheckFilled /></el-icon>
            <el-icon v-else-if="detailData.status === 3" :size="32"><CircleCloseFilled /></el-icon>
            <el-icon v-else-if="detailData.status === 1" :size="32"><Clock /></el-icon>
            <el-icon v-else :size="32"><Document /></el-icon>
          </div>
          <div class="status-content">
            <div class="status-title">{{ statusText[detailData.status] || '待投票' }}</div>
            <div class="status-subtitle">{{ detailData.requestNo }}</div>
          </div>
        </div>

        <!-- 申请概况 -->
        <el-card class="detail-card" shadow="never">
          <template #header>
            <div class="card-header">
              <el-icon class="card-icon"><User /></el-icon>
              <span class="card-title">申请概况</span>
            </div>
          </template>
          <div class="info-grid">
            <div class="info-item">
              <div class="info-label">
                <el-icon><UserFilled /></el-icon>
                <span>申请人</span>
              </div>
              <div class="info-value">{{ detailData.applicantName }}</div>
              <div class="info-extra">{{ detailData.applicantDeptName || '未知部门' }}</div>
            </div>
            <div class="info-item">
              <div class="info-label">
                <el-icon><Calendar /></el-icon>
                <span>提交时间</span>
              </div>
              <div class="info-value">{{ formatTime(detailData.submitTime) || '-' }}</div>
            </div>
            <div class="info-item">
              <div class="info-label">
                <el-icon><TrendCharts /></el-icon>
                <span>晋升职级</span>
              </div>
              <div class="info-value">
                <span class="grade-transfer">
                  <el-tag size="small" effect="dark">{{ gradeDisplay(detailData.currentGrade) }}</el-tag>
                  <el-icon class="arrow-icon"><ArrowRight /></el-icon>
                  <el-tag type="success" size="small" effect="dark">{{ gradeDisplay(detailData.targetGrade) }}</el-tag>
                </span>
              </div>
            </div>
            <div class="info-item">
              <div class="info-label">
                <el-icon><DataAnalysis /></el-icon>
                <span>票数统计</span>
              </div>
              <div class="vote-stats">
                <div class="vote-item approve">
                  <span class="vote-label">赞成</span>
                  <span class="vote-count">{{ detailData.approveVotes || 0 }}</span>
                </div>
                <div class="vote-item reject">
                  <span class="vote-label">反对</span>
                  <span class="vote-count">{{ detailData.rejectVotes || 0 }}</span>
                </div>
                <div class="vote-item required">
                  <span class="vote-label">需票数</span>
                  <span class="vote-count">{{ detailData.requiredVotes || 0 }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 申请理由 -->
        <el-card class="detail-card" shadow="never">
          <template #header>
            <div class="card-header">
              <el-icon class="card-icon"><Document /></el-icon>
              <span class="card-title">申请理由</span>
            </div>
          </template>
          <div class="reason-content">
            <p>{{ detailData.reason || '申请人尚未填写详细理由。' }}</p>
          </div>
        </el-card>

        <!-- 进度追踪 -->
        <el-card class="detail-card" shadow="never">
          <template #header>
            <div class="card-header">
              <el-icon class="card-icon"><Clock /></el-icon>
              <span class="card-title">进度追踪</span>
            </div>
          </template>
          <el-timeline class="vote-timeline">
            <el-timeline-item
              :timestamp="formatTime(detailData.submitTime)"
              type="primary"
              size="large"
            >
              <div class="timeline-item">
                <div class="timeline-title">提交晋升申请</div>
                <div class="timeline-desc">申请人：{{ detailData.applicantName }}</div>
              </div>
            </el-timeline-item>
            <el-timeline-item
              v-if="detailData.status === 1"
              :timestamp="formatTime(detailData.updateTime)"
              type="warning"
              size="large"
            >
              <div class="timeline-item">
                <div class="timeline-title">投票进行中</div>
                <div class="timeline-desc">评审委员正在投票</div>
              </div>
            </el-timeline-item>
            <el-timeline-item
              v-if="detailData.status === 2 || detailData.status === 3"
              :timestamp="formatTime(detailData.decideTime || detailData.updateTime)"
              :type="detailData.status === 2 ? 'success' : 'danger'"
              size="large"
            >
              <div class="timeline-item">
                <div class="timeline-title">{{ detailData.status === 2 ? '晋升通过' : '晋升未通过' }}</div>
                <div class="timeline-desc">
                  最终票决：赞成 {{ detailData.approveVotes || 0 }} 票 / 反对 {{ detailData.rejectVotes || 0 }} 票
                </div>
              </div>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </div>
    </el-drawer>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import promotionApi from '@/api/promotion'
import hrPositionApi from '@/api/hrPosition'
import { useStore } from 'vuex'
import PromotionTable from './components/PromotionTable.vue'
import { 
  UploadFilled, 
  ArrowRight, 
  Printer,
  CircleCheckFilled,
  CircleCloseFilled,
  Clock,
  Document,
  User,
  UserFilled,
  Calendar,
  TrendCharts,
  DataAnalysis
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { hasPermission } from '@/utils/auth'

export default {
  name: 'PromotionCenter',
  components: {
    PromotionTable,
    UploadFilled,
    ArrowRight,
    Printer,
    CircleCheckFilled,
    CircleCloseFilled,
    Clock,
    Document,
    User,
    UserFilled,
    Calendar,
    TrendCharts,
    DataAnalysis
  },
  setup() {
    const store = useStore()
    const activeTab = ref('my')
    const loadingMy = ref(false)
    const loadingPending = ref(false)
    const myPromotions = ref([])
    const pendingPromotions = ref([])
    const positions = ref([])

    const applyDialogVisible = ref(false)
    const applyFormRef = ref(null)
    const applyLoading = ref(false)
    const applyForm = reactive({
      targetGrade: '',
      reason: ''
    })
    const applyRules = {
      targetGrade: [{ required: true, message: '请选择目标职级', trigger: 'change' }],
      reason: [{ required: true, message: '请填写晋升理由', trigger: 'blur' }]
    }

    const voteDialogVisible = ref(false)
    const voteFormRef = ref(null)
    const voteLoading = ref(false)
    const voteForm = reactive({
      approve: true,
      remark: ''
    })
    const voteRules = {
      approve: [{ required: true, message: '请选择投票结果', trigger: 'change' }]
    }
    const currentPromotion = ref(null)

    const detailVisible = ref(false)
    const detailData = ref(null)

    const statusText = {
      0: '待投票',
      1: '投票中',
      2: '已通过',
      3: '已驳回',
      4: '已取消'
    }
    const statusTag = {
      0: 'warning',
      1: 'info',
      2: 'success',
      3: 'danger',
      4: 'info'
    }

    const gradeText = computed(() => {
      const map = {}
      positions.value.forEach(item => {
        map[item.gradeCode] = `${item.gradeCode} ${item.positionName}`
      })
      return map
    })

    const gradeOrder = computed(() => {
      const map = {}
      positions.value.forEach(item => {
        map[item.gradeCode] = item.gradeOrder
      })
      return map
    })

    const currentGrade = computed(() => store.getters.userInfo?.gradeCode || '')
    const currentGradeOrder = computed(() => gradeOrder.value[currentGrade.value] || 0)

    const currentGradeDisplay = computed(() => gradeText.value[currentGrade.value] || currentGrade.value || '未定义')

    const availableTargetGrades = computed(() => {
      return positions.value
        .filter(item => item.gradeOrder > currentGradeOrder.value)
        .map(item => ({
          value: item.gradeCode,
          label: `${item.gradeCode} ${item.positionName}`,
          order: item.gradeOrder
        }))
        .sort((a, b) => a.order - b.order)
    })

    const canVote = computed(() => hasPermission('promotion:list') || hasPermission('promotion:vote'))

    // 响应式drawer尺寸
    const drawerSize = computed(() => {
      if (window.innerWidth < 768) {
        return '90%'
      } else if (window.innerWidth < 1200) {
        return '60%'
      }
      return '45%'
    })

    const loadPositions = async () => {
      const res = await hrPositionApi.getOptions()
      if (res.code === 200) {
        positions.value = res.data || []
      } else {
        positions.value = []
      }
    }

    const loadMyPromotions = async () => {
      loadingMy.value = true
      try {
        const res = await promotionApi.getMyPromotions()
        if (res.code === 200) {
          myPromotions.value = res.data || []
        }
      } finally {
        loadingMy.value = false
      }
    }

    const loadPendingPromotions = async () => {
      if (!canVote.value) return
      loadingPending.value = true
      try {
        const res = await promotionApi.getPendingPromotions()
        if (res.code === 200) {
          pendingPromotions.value = res.data || []
        }
      } finally {
        loadingPending.value = false
      }
    }

    const openApplyDialog = () => {
      if (!availableTargetGrades.value.length) {
        ElMessage.warning('暂无比当前职级更高的目标职级，无法发起晋升')
        return
      }
      applyDialogVisible.value = true
      Object.assign(applyForm, {
        targetGrade: '',
        reason: ''
      })
    }

    const submitPromotion = () => {
      if (!applyFormRef.value) return
      applyFormRef.value.validate(async (valid) => {
        if (!valid) return
        applyLoading.value = true
        try {
          const res = await promotionApi.apply({
            targetGrade: applyForm.targetGrade,
            reason: applyForm.reason
          })
          if (res.code === 200) {
            ElMessage.success('晋升申请已提交')
            applyDialogVisible.value = false
            await loadMyPromotions()
            await loadPendingPromotions()
          }
        } finally {
          applyLoading.value = false
        }
      })
    }

    const openVoteDialog = (row) => {
      currentPromotion.value = row
      Object.assign(voteForm, {
        approve: true,
        remark: ''
      })
      voteDialogVisible.value = true
    }

    const submitVote = () => {
      if (!voteFormRef.value || !currentPromotion.value) return
      voteFormRef.value.validate(async (valid) => {
        if (!valid) return
        voteLoading.value = true
        try {
          const res = await promotionApi.vote(currentPromotion.value.id, voteForm)
          if (res.code === 200) {
            ElMessage.success('投票已提交')
            voteDialogVisible.value = false
            await loadPendingPromotions()
            await loadMyPromotions()
          }
        } finally {
          voteLoading.value = false
        }
      })
    }

    const openDetail = async (row) => {
      try {
        const res = await promotionApi.getDetail(row.id)
        if (res.code === 200) {
          detailData.value = res.data
        } else {
          detailData.value = {
            ...row,
            votes: []
          }
        }
      } catch (error) {
        detailData.value = {
          ...row,
          votes: []
        }
      }
      detailVisible.value = true
    }

    const formatTime = (time) => {
      return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
    }

    const gradeDisplay = (code) => {
      if (!code) return '-'
      return gradeText.value[code] || code
    }

    // 打印功能
    const handlePrint = () => {
      if (!detailData.value) return
      
      // 创建打印窗口
      const printWindow = window.open('', '_blank')
      const printContent = document.getElementById('promotion-detail-content')
      
      if (!printContent) {
        ElMessage.error('无法获取打印内容')
        return
      }

      // 创建打印HTML
      const printHTML = `
        <!DOCTYPE html>
        <html>
        <head>
          <meta charset="UTF-8">
          <title>晋升详情 - ${detailData.value.requestNo}</title>
          <style>
            * {
              margin: 0;
              padding: 0;
              box-sizing: border-box;
            }
            body {
              font-family: 'Microsoft YaHei', Arial, sans-serif;
              padding: 40px;
              color: #333;
              background: #fff;
            }
            .print-header {
              text-align: center;
              margin-bottom: 30px;
              padding-bottom: 20px;
              border-bottom: 2px solid #2563eb;
            }
            .print-title {
              font-size: 24px;
              font-weight: bold;
              color: #1f2937;
              margin-bottom: 10px;
            }
            .print-subtitle {
              font-size: 14px;
              color: #6b7280;
            }
            .print-section {
              margin-bottom: 30px;
              page-break-inside: avoid;
            }
            .print-section-title {
              font-size: 18px;
              font-weight: 600;
              color: #0f172a;
              margin-bottom: 15px;
              padding-bottom: 8px;
              border-bottom: 1px solid #e5e7eb;
            }
            .print-row {
              display: flex;
              margin-bottom: 12px;
              font-size: 14px;
            }
            .print-label {
              width: 120px;
              font-weight: 600;
              color: #374151;
            }
            .print-value {
              flex: 1;
              color: #111827;
            }
            .print-timeline {
              margin-top: 15px;
            }
            .print-timeline-item {
              margin-bottom: 20px;
              padding-left: 20px;
              border-left: 2px solid #3b82f6;
            }
            .print-timeline-title {
              font-weight: 600;
              color: #1f2937;
              margin-bottom: 5px;
            }
            .print-timeline-time {
              font-size: 12px;
              color: #6b7280;
              margin-bottom: 5px;
            }
            .print-timeline-desc {
              font-size: 13px;
              color: #475569;
              line-height: 1.6;
            }
            .print-content {
              line-height: 1.8;
              color: #111827;
              white-space: pre-wrap;
            }
            .print-footer {
              margin-top: 40px;
              padding-top: 20px;
              border-top: 1px solid #e5e7eb;
              text-align: center;
              font-size: 12px;
              color: #6b7280;
            }
            @media print {
              body {
                padding: 20px;
              }
              .print-section {
                page-break-inside: avoid;
              }
            }
          </style>
        </head>
        <body>
          <div class="print-header">
            <div class="print-title">晋升详情</div>
            <div class="print-subtitle">${detailData.value.requestNo}</div>
          </div>

          <div class="print-section">
            <div class="print-section-title">申请概况</div>
            <div class="print-row">
              <span class="print-label">申请人：</span>
              <span class="print-value">${detailData.value.applicantName}（${detailData.value.applicantDeptName || '未知部门'}）</span>
            </div>
            <div class="print-row">
              <span class="print-label">提交时间：</span>
              <span class="print-value">${formatTime(detailData.value.submitTime) || '-'}</span>
            </div>
            <div class="print-row">
              <span class="print-label">当前状态：</span>
              <span class="print-value">
                <span style="display: inline-block; padding: 2px 8px; border-radius: 4px; background: ${detailData.value.status === 2 ? '#f0f9ff' : detailData.value.status === 3 ? '#fef2f2' : '#fef3c7'}; color: ${detailData.value.status === 2 ? '#059669' : detailData.value.status === 3 ? '#dc2626' : '#d97706'};">
                  ${statusText[detailData.value.status] || '待投票'}
                </span>
              </span>
            </div>
            <div class="print-row">
              <span class="print-label">晋升职级：</span>
              <span class="print-value">
                <span style="display: inline-block; padding: 2px 8px; border-radius: 4px; background: #f3f4f6; color: #374151; margin-right: 8px;">
                  ${gradeDisplay(detailData.value.currentGrade)}
                </span>
                <span style="margin: 0 8px; color: #3b82f6;">→</span>
                <span style="display: inline-block; padding: 2px 8px; border-radius: 4px; background: #d1fae5; color: #059669;">
                  ${gradeDisplay(detailData.value.targetGrade)}
                </span>
              </span>
            </div>
            <div class="print-row">
              <span class="print-label">票数统计：</span>
              <span class="print-value">赞成 ${detailData.value.approveVotes || 0} / 反对 ${detailData.value.rejectVotes || 0} （需 ${detailData.value.requiredVotes || 0} 票）</span>
            </div>
          </div>

          <div class="print-section">
            <div class="print-section-title">申请理由</div>
            <div class="print-content">${detailData.value.reason || '申请人尚未填写详细理由。'}</div>
          </div>

          <div class="print-section">
            <div class="print-section-title">进度追踪</div>
            <div class="print-timeline">
              <div class="print-timeline-item">
                <div class="print-timeline-time">${formatTime(detailData.value.submitTime)}</div>
                <div class="print-timeline-title">提交晋升申请</div>
                <div class="print-timeline-desc">申请人：${detailData.value.applicantName}</div>
              </div>
              ${detailData.value.status === 1 ? `
              <div class="print-timeline-item">
                <div class="print-timeline-time">${formatTime(detailData.value.updateTime)}</div>
                <div class="print-timeline-title">投票进行中</div>
                <div class="print-timeline-desc">评审委员正在投票</div>
              </div>
              ` : ''}
              ${detailData.value.status === 2 || detailData.value.status === 3 ? `
              <div class="print-timeline-item">
                <div class="print-timeline-time">${formatTime(detailData.value.decideTime || detailData.value.updateTime)}</div>
                <div class="print-timeline-title">${detailData.value.status === 2 ? '晋升通过' : '晋升未通过'}</div>
                <div class="print-timeline-desc">最终票决：赞成 ${detailData.value.approveVotes || 0} 票 / 反对 ${detailData.value.rejectVotes || 0} 票</div>
              </div>
              ` : ''}
            </div>
          </div>

          <div class="print-footer">
            <div>打印时间：${dayjs().format('YYYY-MM-DD HH:mm:ss')}</div>
            <div>智慧园区资产管理系统</div>
          </div>
        </body>
        </html>
      `

      printWindow.document.write(printHTML)
      printWindow.document.close()
      
      // 等待内容加载后打印
      setTimeout(() => {
        printWindow.print()
      }, 500)
    }


    onMounted(async () => {
      await loadPositions()
      await loadMyPromotions()
      await loadPendingPromotions()
    })

    return {
      activeTab,
      loadingMy,
      loadingPending,
      myPromotions,
      pendingPromotions,
      statusText,
      statusTag,
      gradeText,
      canVote,
      openDetail,
      openVoteDialog,
      submitVote,
      voteDialogVisible,
      voteForm,
      voteFormRef,
      voteRules,
      voteLoading,
      currentPromotion,
      applyDialogVisible,
      applyForm,
      applyFormRef,
      applyRules,
      applyLoading,
      openApplyDialog,
      submitPromotion,
      availableTargetGrades,
      currentGradeDisplay,
      detailVisible,
      detailData,
      formatTime,
      gradeDisplay,
      handlePrint,
      Printer,
      drawerSize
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
  background: linear-gradient(120deg, rgba(37, 203, 173, 0.14), rgba(37, 99, 235, 0.08));
  box-shadow: 0 18px 32px rgba(45, 212, 191, 0.18);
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

.promotion-tabs {
  background: #fff;
  border-radius: 18px;
  padding: 16px 24px 24px;
  box-shadow: 0 18px 32px rgba(31, 41, 55, 0.08);
}

/* 响应式布局 */
@media (max-width: 768px) {
  .info-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .vote-stats {
    justify-content: space-between;
  }
  
  .vote-item {
    flex: 1;
    min-width: auto;
  }
  
  .status-card {
    flex-direction: column;
    text-align: center;
  }
}

.vote-info {
  padding: 12px 16px;
  margin-bottom: 18px;
  border-radius: 12px;
  background: rgba(45, 212, 191, 0.12);
}

.vote-info .info-row {
  display: flex;
  gap: 8px;
  margin-bottom: 6px;
  font-size: 14px;
  color: #0f172a;
}

.vote-info .label {
  font-weight: 600;
  color: #0ea5e9;
}

.detail-wrapper {
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding: 0;
}

/* 状态卡片 */
.status-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 24px;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  margin-bottom: 8px;
}

.status-card.status-2 {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.status-card.status-3 {
  background: linear-gradient(135deg, #eb3349 0%, #f45c43 100%);
}

.status-card.status-1 {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.status-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 56px;
  height: 56px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
}

.status-content {
  flex: 1;
}

.status-title {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 4px;
}

.status-subtitle {
  font-size: 13px;
  opacity: 0.9;
}

/* 详情卡片 */
.detail-card {
  border-radius: 12px;
  border: 1px solid #e5e7eb;
  overflow: hidden;
}

.detail-card :deep(.el-card__header) {
  padding: 16px 20px;
  background: #f9fafb;
  border-bottom: 1px solid #e5e7eb;
}

.detail-card :deep(.el-card__body) {
  padding: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-icon {
  font-size: 18px;
  color: #3b82f6;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

/* 信息网格 */
.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.info-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #6b7280;
  font-weight: 500;
}

.info-label .el-icon {
  font-size: 14px;
  color: #9ca3af;
}

.info-value {
  font-size: 16px;
  font-weight: 600;
  color: #111827;
  line-height: 1.5;
}

.info-extra {
  font-size: 12px;
  color: #9ca3af;
  margin-top: -4px;
}

/* 职级转换 */
.grade-transfer {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.arrow-icon {
  color: #3b82f6;
  font-size: 16px;
}

/* 票数统计 */
.vote-stats {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.vote-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px 16px;
  border-radius: 8px;
  min-width: 70px;
}

.vote-item.approve {
  background: #ecfdf5;
  border: 1px solid #a7f3d0;
}

.vote-item.reject {
  background: #fef2f2;
  border: 1px solid #fecaca;
}

.vote-item.required {
  background: #eff6ff;
  border: 1px solid #bfdbfe;
}

.vote-label {
  font-size: 12px;
  color: #6b7280;
  margin-bottom: 4px;
}

.vote-count {
  font-size: 20px;
  font-weight: 700;
  color: #111827;
}

.vote-item.approve .vote-count {
  color: #059669;
}

.vote-item.reject .vote-count {
  color: #dc2626;
}

.vote-item.required .vote-count {
  color: #2563eb;
}

/* 申请理由 */
.reason-content {
  padding: 16px;
  background: #f9fafb;
  border-radius: 8px;
  border-left: 4px solid #3b82f6;
}

.reason-content p {
  margin: 0;
  font-size: 14px;
  line-height: 1.8;
  color: #374151;
  white-space: pre-wrap;
}

/* 时间线 */
.vote-timeline {
  margin-top: 8px;
  padding-left: 8px;
}

.vote-timeline :deep(.el-timeline-item__wrapper) {
  padding-left: 20px;
}

.timeline-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.timeline-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 4px;
}

.timeline-desc {
  margin: 0;
  font-size: 13px;
  color: #6b7280;
  line-height: 1.6;
}

.vote-record {
  font-size: 14px;
  color: #1f2937;
}

.vote-record .grade {
  margin-left: 4px;
  color: #6b7280;
}

.vote-record .decision {
  margin-left: 8px;
  color: #0ea5e9;
}

.vote-record .remark {
  margin: 6px 0 0;
  color: #4b5563;
  white-space: pre-wrap;
}

.content-text {
  margin: 0;
  white-space: pre-wrap;
}

.empty-hint {
  padding: 12px;
  border-radius: 12px;
  font-size: 13px;
  color: #6b7280;
  background: rgba(148, 163, 184, 0.12);
}

.vote-header {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: #0f172a;
}

.drawer-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.drawer-actions {
  display: flex;
  gap: 8px;
}

/* 打印样式 */
@media print {
  .detail-wrapper {
    padding: 20px;
    background: #fff;
  }
  
  .detail-section {
    page-break-inside: avoid;
    margin-bottom: 20px;
  }
  
  .section-title {
    font-size: 18px;
    font-weight: 600;
    color: #0f172a;
    margin-bottom: 15px;
    padding-bottom: 8px;
    border-bottom: 1px solid #e5e7eb;
  }
  
  .detail-row {
    display: flex;
    margin-bottom: 12px;
    font-size: 14px;
  }
  
  .row-label {
    width: 120px;
    font-weight: 600;
    color: #374151;
  }
  
  .row-value {
    flex: 1;
    color: #111827;
  }
  
  .content-text {
    line-height: 1.8;
    color: #111827;
    white-space: pre-wrap;
  }
}
</style>

