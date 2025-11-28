import request from '@/utils/request'

export default {
  apply(data) {
    return request({
      url: '/promotion',
      method: 'post',
      data
    })
  },

  getMyPromotions() {
    return request({
      url: '/promotion/my',
      method: 'get'
    })
  },

  getPendingPromotions() {
    return request({
      url: '/promotion/pending',
      method: 'get'
    })
  },

  getDetail(id) {
    return request({
      url: `/promotion/${id}`,
      method: 'get',
      suppressErrorMessage: true
    })
  },

  vote(id, data) {
    return request({
      url: `/promotion/${id}/vote`,
      method: 'post',
      data
    })
  }
}

