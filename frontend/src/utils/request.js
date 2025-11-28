import axios from 'axios'
import { ElMessage, ElLoading } from 'element-plus'
import router from '@/router'

// 创建axios实例
const service = axios.create({
  baseURL: '/api',
  timeout: 30000
})

// 请求计数器
let requestCount = 0
let loadingInstance = null

// 显示加载动画
const showLoading = () => {
  if (requestCount === 0) {
    loadingInstance = ElLoading.service({
      lock: true,
      text: '加载中...',
      background: 'rgba(0, 0, 0, 0.7)'
    })
  }
  requestCount++
}

// 隐藏加载动画
const hideLoading = () => {
  requestCount--
  if (requestCount <= 0) {
    if (loadingInstance) {
      loadingInstance.close()
      loadingInstance = null
    }
    requestCount = 0
  }
}

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 显示加载动画
    if (config.showLoading !== false) {
      showLoading()
    }
    
    // 从localStorage获取token
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    hideLoading()
    console.error('请求错误:', error)
    ElMessage.error('请求失败，请检查网络连接')
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    // 隐藏加载动画
    if (response.config.showLoading !== false) {
      hideLoading()
    }
    
    // 如果是 blob 响应，直接返回
    if (response.config.responseType === 'blob') {
      // 检查是否是错误响应（错误响应通常是 JSON 格式的 blob）
      if (response.data.type && response.data.type.includes('application/json')) {
        return new Promise((resolve, reject) => {
          const reader = new FileReader()
          reader.onload = () => {
            try {
              const json = JSON.parse(reader.result)
              if (json.code !== 200) {
                const errorMessage = json.message || '请求失败'
                ElMessage.error(errorMessage)
                reject(new Error(errorMessage))
              } else {
                resolve(response)
              }
            } catch (e) {
              reject(new Error('解析响应失败'))
            }
          }
          reader.readAsText(response.data)
        })
      }
      // 保存响应头信息到 response 对象上，以便后续使用
      response.headers = response.headers || {}
      return response
    }
    
    const res = response.data
    
    // 如果返回的状态码不是200，说明有错误
    if (res.code !== 200) {
      // 根据错误码显示不同的错误信息
      let errorMessage = res.message || '请求失败'
      
      if (res.code === 401) {
        errorMessage = '登录已过期，请重新登录'
        // 清除token并跳转到登录页
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        setTimeout(() => {
          router.push('/login')
        }, 1500)
      } else if (res.code === 403) {
        errorMessage = '无权限访问'
      } else if (res.code === 404) {
        errorMessage = '资源不存在'
      } else if (res.code === 500) {
        errorMessage = '服务器错误，请稍后重试'
      }
      
      if (response.config.suppressErrorMessage !== true) {
        ElMessage.error(errorMessage)
      }
      return Promise.reject(new Error(errorMessage))
    } else {
      return res
    }
  },
  error => {
    // 隐藏加载动画
    hideLoading()
    
    console.error('响应错误:', error)
    
    // 处理不同的错误情况
    let errorMessage = '网络错误，请稍后重试'
    
    if (error.response) {
      // 服务器返回了错误状态码
      const status = error.response.status
      switch (status) {
        case 400:
          errorMessage = '请求参数错误'
          break
        case 401:
          errorMessage = '登录已过期，请重新登录'
          localStorage.removeItem('token')
          localStorage.removeItem('userInfo')
          setTimeout(() => {
            router.push('/login')
          }, 1500)
          break
        case 403:
          errorMessage = '无权限访问'
          break
        case 404:
          errorMessage = '请求的资源不存在'
          break
        case 500:
          errorMessage = '服务器内部错误'
          break
        case 502:
          errorMessage = '网关错误'
          break
        case 503:
          errorMessage = '服务不可用'
          break
        case 504:
          errorMessage = '网关超时'
          break
        default:
          errorMessage = `请求失败 (${status})`
      }
    } else if (error.request) {
      // 请求已发出但没有收到响应
      errorMessage = '网络连接失败，请检查网络'
    } else {
      // 其他错误
      errorMessage = error.message || '请求失败'
    }
    
    const suppress = error.config && error.config.suppressErrorMessage === true
    if (!suppress) {
      ElMessage.error(errorMessage)
    }
    return Promise.reject(error)
  }
)

export default service

