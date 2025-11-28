import request from '@/utils/request'

export default {
  getLedgerList() {
    return request({
      url: '/asset/ledger',
      method: 'get'
    })
  },
  getLedgerDetail(assetId) {
    return request({
      url: `/asset/ledger/${assetId}`,
      method: 'get'
    })
  }
}

