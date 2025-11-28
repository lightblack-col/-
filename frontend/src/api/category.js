import request from '@/utils/request'

/**
 * 资产分类API
 */
export default {
  // 获取分类列表
  getCategoryList() {
    return request({
      url: '/asset/category/list',
      method: 'get'
    })
  },

  // 获取分类树
  getCategoryTree() {
    return request({
      url: '/asset/category/tree',
      method: 'get'
    })
  },

  // 获取分类详情
  getCategoryById(id) {
    return request({
      url: `/asset/category/${id}`,
      method: 'get'
    })
  },

  // 新增分类
  addCategory(data) {
    return request({
      url: '/asset/category',
      method: 'post',
      data
    })
  },

  // 更新分类
  updateCategory(id, data) {
    return request({
      url: `/asset/category/${id}`,
      method: 'put',
      data
    })
  },

  // 删除分类
  deleteCategory(id) {
    return request({
      url: `/asset/category/${id}`,
      method: 'delete'
    })
  }
}

