import request from '@/utils/request'

/**
 * 预约管理API
 */
export default {
  // 查询预约列表
  getBookingList(params) {
    return request({
      url: '/booking/list',
      method: 'get',
      params
    })
  },

  // 创建预约
  createBooking(data) {
    return request({
      url: '/booking',
      method: 'post',
      data
    })
  },

  // 取消预约
  cancelBooking(id) {
    return request({
      url: `/booking/${id}/cancel`,
      method: 'put'
    })
  },

  // 获取预约日历数据
  getBookingCalendar(params) {
    return request({
      url: '/booking/calendar',
      method: 'get',
      params
    })
  },

  // 查询我的预约
  getMyBooking(params) {
    return request({
      url: '/booking/my',
      method: 'get',
      params
    })
  }
}

