import request from '@/utils/request'

/** 批量音标查询（手册 1.1） */
export function batchQuery(text, userId) {
  return request.post('/queries', { text }, { params: userId ? { userId } : {} })
}
