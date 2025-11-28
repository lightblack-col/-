<template>
  <div class="page-container">
    <div class="summary-card">
      <div class="summary-title">待办中心</div>
      <div class="summary-subtitle">
        当前共有
        <span class="summary-number">{{ summary.total }}</span>
        项待处理事项，请按优先级及时完成。
      </div>
      <el-button type="primary" size="default" @click="loadData" :loading="loading" class="refresh-button">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
    </div>

    <el-row :gutter="20">
      <el-col
        v-for="group in summary.groups"
        :key="group.key"
        :xs="24"
        :md="12"
      >
        <el-card class="todo-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <div class="card-title">
                <el-icon class="card-icon"><Bell /></el-icon>
                <span>{{ group.name }}</span>
              </div>
              <el-tag type="danger" effect="dark">待处理 {{ group.count }}</el-tag>
            </div>
          </template>

          <div v-if="!group.items || !group.items.length" class="empty-state">
            <el-icon class="empty-icon"><Box /></el-icon>
            <div class="empty-text">暂无待处理任务</div>
          </div>
          <el-timeline v-else class="todo-timeline">
            <el-timeline-item
              v-for="item in group.items"
              :key="item.type + '-' + item.id"
              :timestamp="formatTime(item.createTime)"
              placement="top"
            >
              <div class="todo-item">
                <div class="todo-item-header">
                  <span class="todo-item-title">{{ item.title }}</span>
                  <el-tag size="small" type="warning">{{ item.statusLabel }}</el-tag>
                </div>
                <div class="todo-item-desc">{{ item.description }}</div>
                <el-button
                  v-if="item.route"
                  type="primary"
                  size="default"
                  @click="handleGoto(item.route)"
                  class="action-button"
                >
                  前往处理
                  <el-icon><ArrowRight /></el-icon>
                </el-button>
              </div>
            </el-timeline-item>
          </el-timeline>

          <div class="card-footer" v-if="group.route">
            <el-button type="primary" size="default" @click="handleGoto(group.route)" class="view-all-button">
              查看全部
              <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { Refresh, Bell, ArrowRight, Box } from '@element-plus/icons-vue'
import todoApi from '@/api/todo'

const router = useRouter()
const loading = ref(false)
const summary = reactive({
  total: 0,
  groups: []
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await todoApi.getSummary()
    if (res.code === 200 && res.data) {
      summary.total = res.data.total || 0
      summary.groups = res.data.groups || []
    } else {
      ElMessage.error(res.msg || '获取待办数据失败')
    }
  } catch (error) {
    console.error('获取待办数据失败:', error)
  } finally {
    loading.value = false
  }
}

const formatTime = (time) => {
  if (!time) {
    return ''
  }
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const handleGoto = (route) => {
  if (route) {
    router.push(route)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.summary-card {
  background: linear-gradient(135deg, #0f1f3a 0%, #1d4ed8 100%);
  border-radius: 18px;
  padding: 28px 32px;
  margin-bottom: 24px;
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 18px 32px rgba(15, 31, 58, 0.22);
}

.summary-title {
  font-size: 22px;
  font-weight: 600;
  letter-spacing: 1px;
}

.summary-subtitle {
  font-size: 14px;
  opacity: 0.85;
  margin-left: 12px;
  flex: 1;
}

.summary-number {
  font-size: 20px;
  font-weight: 600;
  margin: 0 4px;
  color: #ffd666;
}

.todo-card {
  margin-bottom: 20px;
  border-radius: 16px;
  border: none;
  box-shadow: 0 16px 30px rgba(15, 31, 58, 0.08);
  transition: all 0.3s ease;
}

.todo-card:hover {
  box-shadow: 0 20px 40px rgba(15, 31, 58, 0.12);
  transform: translateY(-2px);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-title {
  display: flex;
  align-items: center;
  font-size: 17px;
  font-weight: 600;
  color: #0f1f3a;
}

.card-icon {
  margin-right: 10px;
  color: #1d4ed8;
  font-size: 18px;
}

.todo-card :deep(.el-card__header) {
  padding: 18px 20px;
  background: #f9fafb;
  border-bottom: 1px solid #e5e7eb;
}

.todo-card :deep(.el-card__body) {
  padding: 20px;
}

.todo-timeline {
  padding-left: 8px;
  margin-top: 8px;
}

.todo-timeline :deep(.el-timeline-item__wrapper) {
  padding-left: 20px;
}

.todo-timeline :deep(.el-timeline-item__timestamp) {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: #909399;
}

.empty-icon {
  font-size: 48px;
  color: #c0c4cc;
  margin-bottom: 12px;
}

.empty-text {
  font-size: 14px;
  color: #909399;
}

.todo-item {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 12px 0;
}

.todo-item-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #1f2d3d;
}

.todo-item-desc {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 4px;
}

.action-button {
  align-self: flex-start;
  padding: 10px 20px;
  font-size: 14px;
  font-weight: 500;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(29, 78, 216, 0.2);
  transition: all 0.3s ease;
}

.action-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(29, 78, 216, 0.3);
}

.card-footer {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
  margin-top: 16px;
  border-top: 1px solid #e5e7eb;
}

.view-all-button {
  padding: 10px 24px;
  font-size: 14px;
  font-weight: 500;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(29, 78, 216, 0.2);
  transition: all 0.3s ease;
}

.view-all-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(29, 78, 216, 0.3);
}

.refresh-button {
  padding: 10px 20px;
  font-size: 14px;
  font-weight: 500;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: #ffffff;
  transition: all 0.3s ease;
}

.refresh-button:hover {
  background: rgba(255, 255, 255, 0.3);
  border-color: rgba(255, 255, 255, 0.5);
  transform: translateY(-2px);
}

@media screen and (max-width: 768px) {
  .summary-card {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .summary-subtitle {
    margin-left: 0;
  }
}
</style>

