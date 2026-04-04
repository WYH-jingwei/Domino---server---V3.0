import request from '@/utils/request'

export function fetchComments(targetType, targetId) {
  return request.get('/api/v1/comments', { params: { targetType, targetId } })
}

export function postComment(userId, targetType, targetId, body) {
  return request.post('/api/v1/comments', { body }, {
    params: { userId, targetType, targetId }
  })
}

export function deleteComment(id, userId) {
  return request.delete(`/api/v1/comments/${id}`, { params: { userId } })
}
