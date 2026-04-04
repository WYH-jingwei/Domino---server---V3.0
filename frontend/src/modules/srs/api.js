import request from '@/utils/request'

export function fetchSrsToday(userId) {
  return request.get('/api/v1/srs/today', { params: { userId } })
}

export function postSrsReview(userId, word, correct = true) {
  return request.post('/api/v1/srs/review', null, {
    params: { userId, word, correct: String(correct) }
  })
}
