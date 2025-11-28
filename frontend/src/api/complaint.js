import request from '@/utils/request'

export default {
  submit(data) {
    return request({
      url: '/complaint',
      method: 'post',
      data
    })
  },

  getMyList() {
    return request({
      url: '/complaint/my',
      method: 'get'
    })
  },

  getReviewList(params) {
    return request({
      url: '/complaint/list',
      method: 'get',
      params
    })
  },

  handle(id, data) {
    return request({
      url: `/complaint/${id}/handle`,
      method: 'post',
      data
    })
  }
}

