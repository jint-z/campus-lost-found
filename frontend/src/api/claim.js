import request from '../utils/request'

/**
 * 提交认领申请
 */
export function createClaim(data) {
  return request.post('/claims', data)
}

/**
 * 查询某条信息下的认领申请（发布者可见）
 */
export function getClaimsByItemId(itemId) {
  return request.get(`/claims/item/${itemId}`)
}

/**
 * 分页查询我的认领申请
 */
export function getMyClaims(params) {
  return request.get('/claims/my', { params })
}

/**
 * 通过认领
 */
export function approveClaim(id) {
  return request.put(`/claims/${id}/approve`)
}

/**
 * 拒绝认领
 */
export function rejectClaim(id) {
  return request.put(`/claims/${id}/reject`)
}

/**
 * 撤销认领申请
 */
export function cancelClaim(id) {
  return request.delete(`/claims/${id}`)
}
