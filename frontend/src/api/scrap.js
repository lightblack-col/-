import request from '@/utils/request'

/**
 * 资产报废API
 */
export default {
  // 分页查询报废单列表
  getScrapList(params) {
    return request({
      url: '/asset/scrap/list',
      method: 'get',
      params
    })
  },

  // 获取报废单详情
  getScrapById(id) {
    return request({
      url: `/asset/scrap/${id}`,
      method: 'get'
    })
  },

  // 提交报废申请
  submitScrapRequest(data) {
    return request({
      url: '/asset/scrap',
      method: 'post',
      data
    })
  },

  // 审批报废申请
  approveScrapRequest(id, data) {
    return request({
      url: `/asset/scrap/${id}/approve`,
      method: 'put',
      data
    })
  },

  // 执行报废
  executeScrap(id) {
    return request({
      url: `/asset/scrap/${id}/execute`,
      method: 'put'
    })
  }
}

