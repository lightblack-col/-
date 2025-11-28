import request from '@/utils/request'

/**
 * 资产申购API
 */
export default {
  // 分页查询申购单列表
  getPurchaseRequestList(params) {
    return request({
      url: '/asset/purchase/list',
      method: 'get',
      params
    })
  },

  // 获取申购单详情
  getPurchaseRequestById(id) {
    return request({
      url: `/asset/purchase/${id}`,
      method: 'get'
    })
  },

  // 提交申购单
  submitPurchaseRequest(data) {
    return request({
      url: '/asset/purchase/request',
      method: 'post',
      data
    })
  },

  // 审批申购单
  approvePurchaseRequest(id, data) {
    return request({
      url: `/asset/purchase/${id}/approve`,
      method: 'put',
      data
    })
  },

  // 采购入库
  purchaseAndStock(id) {
    return request({
      url: `/asset/purchase/${id}/purchase`,
      method: 'put'
    })
  }
}

