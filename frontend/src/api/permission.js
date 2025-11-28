import request from '@/utils/request'

/**
 * 权限管理API
 */
export default {
  // 获取权限树
  getPermissionTree() {
    return request({
      url: '/system/permission/tree',
      method: 'get'
    })
  },

  // 获取权限列表
  getPermissionList() {
    return request({
      url: '/system/permission/list',
      method: 'get'
    })
  },

  // 获取权限详情
  getPermissionById(id) {
    return request({
      url: `/system/permission/${id}`,
      method: 'get'
    })
  },

  // 新增权限
  addPermission(data) {
    return request({
      url: '/system/permission',
      method: 'post',
      data
    })
  },

  // 更新权限
  updatePermission(id, data) {
    return request({
      url: `/system/permission/${id}`,
      method: 'put',
      data
    })
  },

  // 删除权限
  deletePermission(id) {
    return request({
      url: `/system/permission/${id}`,
      method: 'delete'
    })
  }
}

