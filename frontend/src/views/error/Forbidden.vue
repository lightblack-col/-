<template>
  <div class="forbidden-page">
    <div class="content">
      <div class="code">403</div>
      <div class="message">抱歉，您没有权限访问该页面。</div>
      <div class="tips">如需访问，请联系管理员为您开通相应权限。</div>
      <div class="actions">
        <el-button type="primary" @click="goBack">返回上一页</el-button>
        <el-button @click="goHome">返回首页</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goBack = () => {
  if (window.history.length > 1) {
    router.back()
  } else {
    router.push('/dashboard')
  }
}

const goHome = () => {
  router.push('/dashboard')
}
</script>

<style scoped>
.forbidden-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f4f9ff 0%, #ffffff 100%);
}

.content {
  text-align: center;
  padding: 60px 80px;
  border-radius: 24px;
  background: #fff;
  box-shadow: 0 24px 60px rgba(64, 158, 255, 0.18);
}

.code {
  font-size: 72px;
  font-weight: 700;
  color: #2563eb;
  margin-bottom: 16px;
}

.message {
  font-size: 20px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 8px;
}

.tips {
  font-size: 14px;
  color: #6b7280;
  margin-bottom: 32px;
}

.actions {
  display: flex;
  justify-content: center;
  gap: 16px;
}
</style>

