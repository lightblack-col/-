import request from '@/utils/request'

/**
 * 用户管理API
 */
export default {
  // 分页查询用户列表
  getUserList(params) {
    return request({
      url: '/system/user/list',
      method: 'get',
      params
    })
  },

  // 获取用户详情
  getUserById(id) {
    return request({
      url: `/system/user/${id}`,
      method: 'get'
    })
  },

  // 新增用户
  addUser(data) {
    return request({
      url: '/system/user',
      method: 'post',
      data
    })
  },

  // 更新用户
  updateUser(id, data) {
    return request({
      url: `/system/user/${id}`,
      method: 'put',
      data
    })
  },

  // 删除用户
  deleteUser(id) {
    return request({
      url: `/system/user/${id}`,
      method: 'delete'
    })
  },

  // 批量导入用户
  importUsers(file) {
    const formData = new FormData()
    formData.append('file', file)
    return request({
      url: '/system/user/import',
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  // 导出用户数据
  exportUsers() {
    return request({
      url: '/system/user/export',
      method: 'get',
      responseType: 'blob'
    })
  },

  // 分配角色
  assignRoles(id, roleIds) {
    return request({
      url: `/system/user/${id}/assignRole`,
      method: 'post',
      data: roleIds
    })
  }
}

