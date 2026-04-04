import request from '@/utils/request'

export function fetchRewardBalance(userId) {
  return request.get('/api/v1/rewards/balance', { params: { userId } })
}

export function fetchRewardLedger(userId, limit = 20) {
  return request.get('/api/v1/rewards/ledger', { params: { userId, limit } })
}
