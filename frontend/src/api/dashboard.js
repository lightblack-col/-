import request from '@/utils/request'

/**
 * 仪表盘统计 API
 */
export default {
  getOverview() {
    return request({
      url: '/dashboard/overview',
      method: 'get'
    })
  }
}


