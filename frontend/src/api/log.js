import request from '@/utils/request'

/**
 * 系统操作日志 API
 */
export default {
  // 查询日志列表
  getLogList(params) {
    return request({
      url: '/system/log/list',
      method: 'get',
      params
    })
  }
}

