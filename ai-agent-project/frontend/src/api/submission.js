import request from '@/utils/request'

/**
 * 获取提交列表（分页）
 */
export function getSubmissions(params) {
  return request.get('/submissions', { params })
}

/**
 * 获取单条详情
 */
export function getSubmission(id) {
  return request.get(`/submissions/${id}`)
}

/**
 * 新建提交
 */
export function createSubmission(data) {
  return request.post('/submissions', data)
}

/**
 * 更新提交
 */
export function updateSubmission(id, data) {
  return request.put(`/submissions/${id}`, data)
}

/**
 * 删除提交
 */
export function deleteSubmission(id) {
  return request.delete(`/submissions/${id}`)
}

/**
 * 获取统计数据
 */
export function getStatistics() {
  return request.get('/submissions/statistics')
}
