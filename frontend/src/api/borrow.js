import request from '@/utils/request'

/**
 * 资产领用API
 */
export default {
  // 分页查询领用单列表
  getBorrowList(params) {
    return request({
      url: '/asset/borrow/list',
      method: 'get',
      params
    })
  },

  // 获取领用单详情
  getBorrowById(id) {
    return request({
      url: `/asset/borrow/${id}`,
      method: 'get'
    })
  },

  // 提交领用申请
  submitBorrowRequest(data) {
    return request({
      url: '/asset/borrow',
      method: 'post',
      data
    })
  },

  // 审批领用申请
  approveBorrowRequest(id, data) {
    return request({
      url: `/asset/borrow/${id}/approve`,
      method: 'put',
      data
    })
  },

  // 归还资产
  returnAsset(id, data) {
    return request({
      url: `/asset/borrow/${id}/return`,
      method: 'put',
      data
    })
  }
}

