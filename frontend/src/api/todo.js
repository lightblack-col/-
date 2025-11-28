import request from '@/utils/request'

/**
 * 待办中心 API
 */
export default {
  // 获取待办汇总
  getSummary() {
    return request({
      url: '/todo/summary',
      method: 'get'
    })
  }
}

