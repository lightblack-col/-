import request from '@/utils/request'

/**
 * 资产维修API
 */
export default {
  // 分页查询维修单列表
  getRepairList(params) {
    return request({
      url: '/asset/repair/list',
      method: 'get',
      params
    })
  },

  // 获取维修单详情
  getRepairById(id) {
    return request({
      url: `/asset/repair/${id}`,
      method: 'get'
    })
  },

  // 提交维修申请
  submitRepairRequest(data) {
    return request({
      url: '/asset/repair',
      method: 'post',
      data
    })
  },

  // 审批维修申请
  approveRepairRequest(id, data) {
    return request({
      url: `/asset/repair/${id}/approve`,
      method: 'put',
      data
    })
  },

  // 派单给维修人员
  assignRepair(id, data) {
    return request({
      url: `/asset/repair/${id}/assign`,
      method: 'put',
      data
    })
  },

  // 完成维修
  completeRepair(id, data) {
    return request({
      url: `/asset/repair/${id}/complete`,
      method: 'put',
      data
    })
  },

  // 确认维修结果
  confirmRepair(id) {
    return request({
      url: `/asset/repair/${id}/confirm`,
      method: 'put'
    })
  },

  // 维修人员接单
  acceptRepair(id) {
    return request({
      url: `/asset/repair/${id}/accept`,
      method: 'put'
    })
  },

  // 查询我的维修任务列表
  getMyRepairList(params) {
    return request({
      url: '/asset/repair/my/list',
      method: 'get',
      params
    })
  },

  // 查询待接单列表
  getPendingRepairList(params) {
    return request({
      url: '/asset/repair/pending/list',
      method: 'get',
      params
    })
  }
}

