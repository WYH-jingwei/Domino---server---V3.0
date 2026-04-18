import request from '@/utils/request'

export function fetchRewardBalance(userId) {
  return request.get('/api/v1/rewards/balance', { params: { userId } })
}

export function fetchRewardLedger(userId, limit = 20) {
  return request.get('/api/v1/rewards/ledger', { params: { userId, limit } })
}

export function grantReward(userId, eventType, eventId, points) {
  return request.post('/api/v1/rewards/grant', null, {
    params: { userId, eventType, eventId, points }
  })
}

export function fetchRewardLeaderboard(userId, limit = 20) {
  return request.get('/api/v1/rewards/leaderboard', { params: { userId, limit } })
}
