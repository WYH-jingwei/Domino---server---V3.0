import request from '@/utils/request'

export function fetchQuizQuestions(count = 5, difficulty = 0) {
  return request.get('/api/v1/quiz/questions', { params: { count, difficulty } })
}

export function submitQuizAnswer(userId, questionId, answer) {
  return request.post('/api/v1/quiz/submit', {
    userId,
    questionId,
    userAnswer: answer
  })
}

export function fetchQuizStats(userId) {
  return request.get('/api/v1/quiz/stats', { params: { userId } })
}
