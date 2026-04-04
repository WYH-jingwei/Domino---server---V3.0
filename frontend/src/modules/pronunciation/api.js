import request from '@/utils/request'

export function pronunciationHealth() {
  return fetch('/api/v1/pronunciation/health').then((r) => r.text())
}

export function submitPronunciationJob(userId, referenceText) {
  const params = new URLSearchParams()
  if (userId) params.set('userId', String(userId))
  if (referenceText) params.set('referenceText', referenceText)
  return fetch(`/api/v1/pronunciation/jobs?${params}`, { method: 'POST' }).then((r) => r.json())
}

export function getPronunciationJob(jobId) {
  return request.get(`/api/v1/pronunciation/jobs/${jobId}`)
}
