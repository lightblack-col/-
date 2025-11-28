<template>
  <el-table
    :data="list"
    border
    stripe
    :loading="loading"
    class="promotion-table"
  >
    <el-table-column prop="requestNo" label="晋升单号" min-width="160" />
    <el-table-column prop="applicantName" label="申请人" min-width="140">
      <template #default="{ row }">
        <div class="applicant-cell">
          <span>{{ row.applicantName }}</span>
          <span class="dept" v-if="row.applicantDeptName">（{{ row.applicantDeptName }}）</span>
        </div>
      </template>
    </el-table-column>
    <el-table-column label="晋升职级" min-width="180">
      <template #default="{ row }">
        <span>{{ gradeText[row.currentGrade] || row.currentGrade }}</span>
        <el-icon class="arrow-icon"><ArrowRight /></el-icon>
        <span>{{ gradeText[row.targetGrade] || row.targetGrade }}</span>
      </template>
    </el-table-column>
    <el-table-column prop="submitTime" label="提交时间" width="180">
      <template #default="{ row }">
        {{ formatTime(row.submitTime) }}
      </template>
    </el-table-column>
    <el-table-column label="当前状态" width="140" align="center">
      <template #default="{ row }">
        <el-tag :type="statusTag[row.status] || 'info'">
          {{ statusText[row.status] || '待投票' }}
        </el-tag>
      </template>
    </el-table-column>
    <el-table-column label="票数 / 需求" width="160" align="center">
      <template #default="{ row }">
        {{ row.approveVotes || 0 }} / {{ row.rejectVotes || 0 }} / {{ row.requiredVotes }}
      </template>
    </el-table-column>
    <el-table-column
      label="操作"
      fixed="right"
      width="160"
      align="center"
    >
      <template #default="{ row }">
        <el-button
          v-if="showVoteColumn && row.canVote"
          type="primary"
          link
          size="small"
          @click="$emit('vote', row)"
        >
          投票
        </el-button>
        <el-tag v-else-if="showVoteColumn" type="info" size="small">已投票</el-tag>
        <el-button
          type="info"
          link
          size="small"
          @click="$emit('show-detail', row)"
        >
          详情
        </el-button>
      </template>
    </el-table-column>
  </el-table>
</template>

<script>
import dayjs from 'dayjs'
import { ArrowRight } from '@element-plus/icons-vue'

export default {
  name: 'PromotionTable',
  props: {
    loading: {
      type: Boolean,
      default: false
    },
    list: {
      type: Array,
      default: () => []
    },
    statusText: {
      type: Object,
      default: () => ({})
    },
    statusTag: {
      type: Object,
      default: () => ({})
    },
    gradeText: {
      type: Object,
      default: () => ({})
    },
    showVoteColumn: {
      type: Boolean,
      default: false
    }
  },
  emits: ['vote', 'show-detail'],
  methods: {
    formatTime(time) {
      return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
    }
  },
  components: {
    ArrowRight
  }
}
</script>

<style scoped>
.promotion-table {
  width: 100%;
}

.applicant-cell {
  display: flex;
  align-items: center;
  gap: 4px;
}

.applicant-cell .dept {
  color: #6b7280;
  font-size: 12px;
}

.arrow-icon {
  margin: 0 6px;
  color: #3b82f6;
  vertical-align: middle;
}
</style>

