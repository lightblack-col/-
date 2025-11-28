import request from '@/utils/request'

/**
 * 审批中心 API
 */
export default {
  // 获取待审批任务
  getTasks() {
    return request({
      url: '/approval/tasks',
      method: 'get'
    })
  },

  // 执行审批
  handle(data) {
    return request({
      url: '/approval/handle',
      method: 'post',
      data
    })
  }
}

