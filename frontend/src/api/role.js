import request from '@/utils/request'

/**
 * 角色管理API
 */
export default {
  // 分页查询角色列表
  getRoleList(params) {
    return request({
      url: '/system/role/list',
      method: 'get',
      params
    })
  },

  // 获取所有角色列表
  getAllRoles() {
    return request({
      url: '/system/role/all',
      method: 'get'
    })
  },

  // 获取角色详情
  getRoleById(id) {
    return request({
      url: `/system/role/${id}`,
      method: 'get'
    })
  },

  // 新增角色
  addRole(data) {
    return request({
      url: '/system/role',
      method: 'post',
      data
    })
  },

  // 更新角色
  updateRole(id, data) {
    return request({
      url: `/system/role/${id}`,
      method: 'put',
      data
    })
  },

  // 删除角色
  deleteRole(id) {
    return request({
      url: `/system/role/${id}`,
      method: 'delete'
    })
  },

  // 为角色分配权限
  assignPermissions(id, permissionIds) {
    return request({
      url: `/system/role/${id}/assignPermission`,
      method: 'post',
      data: permissionIds
    })
  }
}

