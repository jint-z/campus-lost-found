import request from '../utils/request'

/**
 * 发布留言
 */
export function createComment(data) {
  return request.post('/comments', data)
}

/**
 * 查询某条信息下的留言
 */
export function getCommentsByItemId(itemId) {
  return request.get(`/comments/item/${itemId}`)
}

/**
 * 删除留言
 */
export function deleteComment(id) {
  return request.delete(`/comments/${id}`)
}
