import request from '@/utils/request'

export default {
  getList() {
    return request({
      url: '/hr/position/list',
      method: 'get'
    })
  },

  getOptions() {
    return request({
      url: '/hr/position/options',
      method: 'get',
      showLoading: false
    })
  },

  getById(id) {
    return request({
      url: `/hr/position/${id}`,
      method: 'get'
    })
  },

  save(data) {
    return request({
      url: '/hr/position',
      method: 'post',
      data
    })
  },

  delete(id) {
    return request({
      url: `/hr/position/${id}`,
      method: 'delete'
    })
  }
}

