import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'

/**
 * 消息提示工具类
 */
export default {
  // 成功提示
  success(message, duration = 3000) {
    ElMessage.success({
      message,
      duration
    })
  },

  // 错误提示
  error(message, duration = 3000) {
    ElMessage.error({
      message,
      duration
    })
  },

  // 警告提示
  warning(message, duration = 3000) {
    ElMessage.warning({
      message,
      duration
    })
  },

  // 信息提示
  info(message, duration = 3000) {
    ElMessage.info({
      message,
      duration
    })
  },

  // 确认对话框
  confirm(message, title = '提示', options = {}) {
    return ElMessageBox.confirm(message, title, {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
      ...options
    })
  },

  // 通知
  notify(title, message, type = 'success') {
    ElNotification({
      title,
      message,
      type,
      duration: 3000
    })
  }
}

