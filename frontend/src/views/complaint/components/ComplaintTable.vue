<template>
  <el-table
    :data="list"
    border
    stripe
    :loading="loading"
    class="complaint-table"
  >
    <el-table-column prop="complaintNo" label="投诉编号" min-width="160" />
    <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
    <el-table-column prop="priority" label="优先级" width="100" align="center">
      <template #default="{ row }">
        <el-tag :type="priorityTag[row.priority] || 'info'">
          {{ priorityText[row.priority] || '普通' }}
        </el-tag>
      </template>
    </el-table-column>
    <el-table-column label="状态" width="110" align="center">
      <template #default="{ row }">
        <el-tag :type="statusTag[row.status] || 'info'">
          {{ statusText[row.status] || '待处理' }}
        </el-tag>
      </template>
    </el-table-column>
    <el-table-column v-if="showHandler" prop="handlerName" label="处理人" width="140" />
    <el-table-column prop="createTime" label="提交时间" width="180">
      <template #default="{ row }">
        {{ formatTime(row.createTime) }}
      </template>
    </el-table-column>
    <el-table-column v-if="showActions" label="操作" fixed="right" width="120" align="center">
      <template #default="{ row }">
        <el-button
          v-if="row.status === 0 || row.status === 1"
          link
          type="primary"
          size="small"
          @click="$emit('handle', row)"
        >
          处理
        </el-button>
        <el-button
          link
          type="info"
          size="small"
          @click="viewDetail(row)"
        >
          详情
        </el-button>
      </template>
    </el-table-column>
  </el-table>

  <el-drawer
    v-model="detailVisible"
    :title="detailData?.title || '投诉详情'"
    size="45%"
  >
    <div v-if="detailData" class="detail-wrapper">
      <section class="detail-section">
        <h4 class="section-title">投诉概况</h4>
        <div class="detail-row">
          <span class="row-label">投诉编号</span>
          <span class="row-value">{{ detailData.complaintNo || '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="row-label">提交时间</span>
          <span class="row-value">{{ formatTime(detailData.createTime) }}</span>
        </div>
        <div class="detail-row">
          <span class="row-label">投诉人</span>
          <span class="row-value">
            {{ detailData.applicantName || '未知' }}（{{ detailData.applicantDeptName || '未知部门' }}）
          </span>
        </div>
        <div class="detail-row">
          <span class="row-label">优先级</span>
          <span class="row-value">
            <el-tag :type="priorityTag[detailData.priority] || 'info'">
              {{ priorityText[detailData.priority] || '普通' }}
            </el-tag>
          </span>
        </div>
        <div class="detail-row">
          <span class="row-label">当前状态</span>
          <span class="row-value">
            <el-tag :type="statusTag[detailData.status] || 'info'">
              {{ statusText[detailData.status] || '待处理' }}
            </el-tag>
          </span>
        </div>
      </section>

      <section class="detail-section">
        <h4 class="section-title">投诉内容</h4>
        <p class="content-text">{{ detailData.content || '暂无描述' }}</p>
        <div v-if="detailData.attachments" class="attachment-block">
          <span class="attachment-label">附件 / 备注：</span>
          <pre class="attachment-text">{{ detailData.attachments }}</pre>
        </div>
      </section>

      <section class="detail-section">
        <h4 class="section-title">处理进度</h4>
        <el-timeline class="timeline">
          <el-timeline-item
            :timestamp="formatTime(detailData.createTime)"
            type="primary"
          >
            <div class="timeline-item">
              <strong>提交投诉</strong>
              <p class="timeline-desc">由 {{ detailData.applicantName || '用户' }} 创建诉求</p>
            </div>
          </el-timeline-item>
          <el-timeline-item
            v-if="detailData.status === 1"
            :timestamp="formatTime(detailData.updateTime)"
            type="warning"
          >
            <div class="timeline-item">
              <strong>正在处理中</strong>
              <p class="timeline-desc">稽查人员正在跟进</p>
            </div>
          </el-timeline-item>
          <el-timeline-item
            v-if="detailData.status === 2 || detailData.status === 3"
            :timestamp="formatTime(detailData.handleTime || detailData.updateTime)"
            :type="detailData.status === 2 ? 'success' : 'danger'"
          >
            <div class="timeline-item">
              <strong>{{ detailData.status === 2 ? '已处理完毕' : '已驳回' }}</strong>
              <p class="timeline-desc">
                处理人：{{ detailData.handlerName || '稽查部' }}
              </p>
              <p v-if="detailData.handleResult" class="timeline-desc">
                处理意见：{{ detailData.handleResult }}
              </p>
            </div>
          </el-timeline-item>
        </el-timeline>
      </section>

      <section v-if="detailData.remark || detailData.handleResult" class="detail-section">
        <h4 class="section-title">处理补充</h4>
        <div v-if="detailData.handlerName" class="detail-row">
          <span class="row-label">处理人</span>
          <span class="row-value">{{ detailData.handlerName }}</span>
        </div>
        <div v-if="detailData.handleResult" class="detail-row">
          <span class="row-label">处理意见</span>
          <span class="row-value">{{ detailData.handleResult }}</span>
        </div>
        <div v-if="detailData.remark" class="detail-row">
          <span class="row-label">备注</span>
          <span class="row-value">{{ detailData.remark }}</span>
        </div>
      </section>
    </div>
  </el-drawer>
</template>

<script>
import dayjs from 'dayjs'

export default {
  name: 'ComplaintTable',
  props: {
    loading: {
      type: Boolean,
      default: false
    },
    list: {
      type: Array,
      default: () => []
    },
    showHandler: {
      type: Boolean,
      default: false
    },
    showActions: {
      type: Boolean,
      default: false
    }
  },
  emits: ['handle'],
  data() {
    return {
      detailVisible: false,
      detailData: null,
      priorityText: {
        1: '普通',
        2: '紧急',
        3: '严重'
      },
      priorityTag: {
        1: 'info',
        2: 'warning',
        3: 'danger'
      },
      statusText: {
        0: '待处理',
        1: '处理中',
        2: '已完成',
        3: '已驳回'
      },
      statusTag: {
        0: 'warning',
        1: 'info',
        2: 'success',
        3: 'danger'
      }
    }
  },
  methods: {
    formatTime(time) {
      return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
    },
    viewDetail(row) {
      this.detailData = row
      this.detailVisible = true
    }
  }
}
</script>

<style scoped>
.complaint-table {
  width: 100%;
}

.detail-section {
  padding: 16px 0;
  border-bottom: 1px solid rgba(148, 163, 184, 0.12);
}

.detail-section:last-child {
  border-bottom: none;
}

.section-title {
  margin: 0 0 12px;
  font-size: 15px;
  color: #0f172a;
  font-weight: 600;
}

.detail-row {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 8px;
  font-size: 14px;
}

.detail-row:last-child {
  margin-bottom: 0;
}

.row-label {
  color: #64748b;
  width: 88px;
  flex-shrink: 0;
}

.row-value {
  color: #111827;
  flex: 1;
  line-height: 1.6;
}

.detail-wrapper {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.timeline {
  padding-left: 8px;
}

.timeline-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  color: #0f172a;
}

.timeline-desc {
  margin: 0;
  font-size: 13px;
  color: #475569;
  line-height: 1.6;
}

.attachment-block {
  margin-top: 10px;
  padding: 12px;
  border-radius: 12px;
  background: rgba(14, 165, 233, 0.08);
  border: 1px dashed rgba(14, 165, 233, 0.3);
}

.attachment-label {
  display: block;
  font-size: 13px;
  color: #0ea5e9;
  margin-bottom: 6px;
}

.attachment-text {
  margin: 0;
  white-space: pre-wrap;
  font-size: 13px;
  color: #0f172a;
}

.content-text {
  white-space: pre-wrap;
  margin: 0;
}
</style>

