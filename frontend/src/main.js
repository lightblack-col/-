import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import './styles/index.css'
const resizeObserverErrorMsgs = new Set([
  'ResizeObserver loop completed with undelivered notifications.',
  'ResizeObserver loop limit exceeded'
])

const isResizeObserverError = (message) =>
  typeof message === 'string' && resizeObserverErrorMsgs.has(message)

const ignoreResizeObserverError = (event) => {
  const message = event?.message || event?.error?.message
  if (isResizeObserverError(message)) {
    event.preventDefault?.()
    event.stopImmediatePropagation?.()
    return true
  }
  return false
}

window.addEventListener('error', ignoreResizeObserverError, true)

const originalOnError = window.onerror
window.onerror = (message, source, lineno, colno, error) => {
  if (isResizeObserverError(message) || isResizeObserverError(error?.message)) {
    return true
  }
  if (originalOnError) {
    return originalOnError(message, source, lineno, colno, error)
  }
  return false
}

const originalOnUnhandledRejection = window.onunhandledrejection
window.addEventListener(
  'unhandledrejection',
  (event) => {
    const reasonMessage = event?.reason?.message || event?.reason
    if (isResizeObserverError(reasonMessage)) {
      event.preventDefault()
    } else if (originalOnUnhandledRejection) {
      originalOnUnhandledRejection(event)
    }
  },
  true
)

const app = createApp(App)

// 注册Element Plus图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(store)
app.use(router)
app.use(ElementPlus, {
  locale: zhCn,
  size: 'default'
})

// 全局错误处理
app.config.errorHandler = (err, vm, info) => {
  console.error('全局错误:', err, info)
  // 可以在这里添加错误上报逻辑
}

app.mount('#app')

