<template>
  <div class="page-container">
    <div class="assistant-wrapper">
      <div class="assistant-header">
        <div>
          <div class="title">智慧园区 AI 助手</div>
          <div class="subtitle">Smart Park Copilot</div>
        </div>
        <div class="tips">
          <el-tag effect="plain" type="info">支持 24h 问答</el-tag>
          <el-tag effect="plain" type="success">数据分析</el-tag>
        </div>
      </div>

      <div class="conversation" ref="listRef">
        <div
          v-for="(item, index) in messages"
          :key="index"
          :class="['message-item', item.role]"
        >
          <div class="avatar">
            <el-icon>
              <component :is="item.role === 'assistant' ? icons.assistant : icons.user" />
            </el-icon>
          </div>
          <div class="bubble">
            <div class="meta">
              <span class="name">{{ item.role === 'assistant' ? 'AI 助手' : '我' }}</span>
              <span class="time">{{ item.time }}</span>
            </div>
            <div class="content" v-html="formatMessage(item.content)"></div>
            <div class="source-tag" v-if="item.source">
              <el-tag size="small" effect="plain">
                来源：{{ sourceLabel(item.source) }}
              </el-tag>
            </div>
          </div>
        </div>
        <div v-if="loading" class="loading">
          <el-icon class="is-loading">
            <component :is="icons.loading" />
          </el-icon>
          AI 正在思考中...
        </div>
      </div>

      <div class="assistant-footer">
        <el-input
          v-model="inputValue"
          type="textarea"
          :rows="3"
          maxlength="400"
          show-word-limit
          placeholder="请输入问题，例如：'帮我分析资产使用情况' 或 '未来一周的预约情况'"
        />
        <div class="footer-actions">
          <div class="quick-hints">
            <el-tag
              v-for="item in quickPrompts"
              :key="item"
              @click="applyPrompt(item)"
              size="small"
              effect="plain"
            >
              {{ item }}
            </el-tag>
          </div>
          <el-button
            type="primary"
            :loading="loading"
            :icon="icons.send"
            @click="handleSend"
          >
            发送
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import { Robot, User, Loading, Promotion } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { ElMessage } from 'element-plus'
import assistantApi from '@/api/assistant'

const icons = {
  assistant: Robot,
  user: User,
  loading: Loading,
  send: Promotion
}

const messages = ref([
  {
    role: 'assistant',
    content: '你好，我是智慧园区 AI 助手，可以帮你解答业务问题，或对资产、预约、流程等数据进行分析。',
    time: dayjs().format('HH:mm'),
    source: 'greeting'
  }
])
const inputValue = ref('')
const loading = ref(false)
const listRef = ref(null)

const quickPrompts = [
  '帮我分析当前资产使用情况',
  '未来一周预约情况如何？',
  '目前有哪些维修任务待处理？'
]

const formatMessage = (content) => {
  if (!content) return ''
  return content
    .replace(/\n/g, '<br />')
    .replace(/\*/g, '')
}

const sourceLabel = (source) => {
  const map = {
    analysis: '实时数据分析',
    model: '大模型回复',
    fallback: '系统提示',
    error: '异常信息',
    greeting: '欢迎信息'
  }
  return map[source] || source
}

const scrollToBottom = () => {
  nextTick(() => {
    if (listRef.value) {
      listRef.value.scrollTop = listRef.value.scrollHeight
    }
  })
}

const pushMessage = (role, content, source) => {
  messages.value.push({
    role,
    content,
    source,
    time: dayjs().format('HH:mm')
  })
  scrollToBottom()
}

const handleSend = async () => {
  const text = inputValue.value.trim()
  if (!text) {
    ElMessage.warning('请输入问题')
    return
  }
  pushMessage('user', text)
  inputValue.value = ''

  loading.value = true
  try {
    const res = await assistantApi.chat(text)
    const data = res.data || { reply: '未获取到有效回复', source: 'fallback' }
    pushMessage('assistant', data.reply, data.source)
  } catch (error) {
    console.error('AI 助手调用失败:', error)
    pushMessage('assistant', 'AI 助手暂时无法响应，请稍后重试。', 'error')
  } finally {
    loading.value = false
  }
}

const applyPrompt = (prompt) => {
  inputValue.value = prompt
  handleSend()
}
</script>

<style scoped>
.page-container {
  padding: 24px;
}

.assistant-wrapper {
  background: linear-gradient(135deg, #ffffff 0%, #f5f8ff 100%);
  border-radius: 18px;
  box-shadow: 0 20px 40px rgba(32, 99, 223, 0.12);
  display: flex;
  flex-direction: column;
  height: calc(100vh - 120px);
  overflow: hidden;
}

.assistant-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24px 28px 16px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.12);
}

.title {
  font-size: 20px;
  font-weight: 600;
  color: #1f2d3d;
  letter-spacing: 0.5px;
}

.subtitle {
  font-size: 12px;
  color: #8d9bb3;
  letter-spacing: 1.2px;
  text-transform: uppercase;
  margin-top: 4px;
}

.tips {
  display: flex;
  gap: 10px;
}

.conversation {
  flex: 1;
  overflow-y: auto;
  padding: 24px 28px;
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.message-item {
  display: flex;
  gap: 14px;
}

.message-item.user {
  flex-direction: row-reverse;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6aa1ff, #4083ff);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
}

.message-item.user .avatar {
  background: linear-gradient(135deg, #34d399, #10b981);
}

.avatar :deep(.el-icon) {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.avatar :deep(svg) {
  width: 20px;
  height: 20px;
}

.bubble {
  max-width: 70%;
  background: rgba(255, 255, 255, 0.92);
  border-radius: 14px;
  padding: 14px 16px;
  box-shadow: 0 10px 24px rgba(79, 114, 205, 0.12);
}

.message-item.user .bubble {
  background: linear-gradient(135deg, #4f82ff, #6aa1ff);
  color: #fff;
}

.message-item.user .meta .time {
  color: rgba(255, 255, 255, 0.7);
}

.meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.name {
  font-weight: 600;
  letter-spacing: 0.3px;
}

.time {
  font-size: 12px;
  color: #8d97a6;
}

.content {
  line-height: 1.65;
  letter-spacing: 0.2px;
  word-break: break-word;
}

.message-item.user .content {
  color: rgba(255, 255, 255, 0.95);
}

.source-tag {
  margin-top: 8px;
}

.loading {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #8d97a6;
}

.assistant-footer {
  padding: 20px 28px 24px;
  border-top: 1px solid rgba(64, 158, 255, 0.12);
  background: rgba(255, 255, 255, 0.88);
  backdrop-filter: blur(6px);
}

.footer-actions {
  margin-top: 12px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.quick-hints {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.quick-hints :deep(.el-tag) {
  cursor: pointer;
  border-radius: 12px;
}
</style>


