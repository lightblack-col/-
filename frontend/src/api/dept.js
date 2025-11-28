import request from '@/utils/request'

/**
 * 部门管理API
 */
export default {
  // 获取部门树
  getDeptTree() {
    return request({
      url: '/system/dept/tree',
      method: 'get'
    })
  },

  // 获取部门列表
  getDeptList() {
    return request({
      url: '/system/dept/list',
      method: 'get'
    })
  },

  // 获取部门详情
  getDeptById(id) {
    return request({
      url: `/system/dept/${id}`,
      method: 'get'
    })
  },

  // 新增部门
  addDept(data) {
    return request({
      url: '/system/dept',
      method: 'post',
      data
    })
  },

  // 更新部门
  updateDept(id, data) {
    return request({
      url: `/system/dept/${id}`,
      method: 'put',
      data
    })
  },

  // 删除部门
  deleteDept(id) {
    return request({
      url: `/system/dept/${id}`,
      method: 'delete'
    })
  }
}

