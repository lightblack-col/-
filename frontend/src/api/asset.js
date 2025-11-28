import request from '@/utils/request'

/**
 * 资产管理API
 */
export default {
  // 分页查询资产列表
  getAssetList(params) {
    return request({
      url: '/asset/list',
      method: 'get',
      params
    })
  },

  // 获取资产详情
  getAssetById(id) {
    return request({
      url: `/asset/${id}`,
      method: 'get'
    })
  },

  // 新增资产
  addAsset(data) {
    return request({
      url: '/asset',
      method: 'post',
      data
    })
  },

  // 更新资产
  updateAsset(id, data) {
    return request({
      url: `/asset/${id}`,
      method: 'put',
      data
    })
  },

  // 删除资产
  deleteAsset(id) {
    return request({
      url: `/asset/${id}`,
      method: 'delete'
    })
  },

  // 批量导入资产
  importAssets(file) {
    const formData = new FormData()
    formData.append('file', file)
    return request({
      url: '/asset/import',
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  // 导出资产数据
  exportAssets(params) {
    return request({
      url: '/asset/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
  }
}

