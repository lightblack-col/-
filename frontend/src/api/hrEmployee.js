import request from '@/utils/request'

export default {
  getEmployeeList() {
    return request({
      url: '/hr/employee/list',
      method: 'get'
    })
  },

  getEmployeeOptions() {
    return request({
      url: '/hr/employee/options',
      method: 'get',
      showLoading: false
    })
  },

  getEmployee(userId) {
    return request({
      url: `/hr/employee/${userId}`,
      method: 'get'
    })
  },

  getMyProfile() {
    return request({
      url: '/hr/employee/me',
      method: 'get'
    })
  },

  saveEmployee(data) {
    return request({
      url: '/hr/employee',
      method: 'post',
      data
    })
  },

  deleteEmployee(id) {
    return request({
      url: `/hr/employee/${id}`,
      method: 'delete'
    })
  }
}

