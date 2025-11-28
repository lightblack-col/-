import request from '@/utils/request'

/**
 * 认证相关API
 */
export default {
  // 登录
  login(data) {
    return request({
      url: '/auth/login',
      method: 'post',
      data
    })
  },

  // 退出登录
  logout() {
    return request({
      url: '/auth/logout',
      method: 'post'
    })
  },

  // 获取当前用户信息
  getInfo() {
    return request({
      url: '/auth/info',
      method: 'get'
    })
  },

  // 更新个人资料
  updateProfile(data) {
    return request({
      url: '/auth/profile',
      method: 'put',
      data
    })
  },

  // 修改密码
  changePassword(data) {
    return request({
      url: '/auth/password',
      method: 'put',
      data
    })
  }
}

