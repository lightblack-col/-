import request from '@/utils/request'

/**
 * AI 助手 API
 */
export default {
  chat(message) {
    return request({
      url: '/assistant/chat',
      method: 'post',
      data: { message }
    })
  }
}


