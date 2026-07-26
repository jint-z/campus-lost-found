import request from '../utils/request'

/**
 * 发布失物招领信息
 */
export function createItem(data) {
  return request.post('/items', data)
}

/**
 * 分页查询信息列表
 */
export function getItemList(params) {
  return request.get('/items', { params })
}

/**
 * 查询详情
 */
export function getItemDetail(id) {
  return request.get(`/items/${id}`)
}

/**
 * 修改信息
 */
export function updateItem(id, data) {
  return request.put(`/items/${id}`, data)
}

/**
 * 删除信息
 */
export function deleteItem(id) {
  return request.delete(`/items/${id}`)
}

/**
 * 标记已完成
 */
export function finishItem(id) {
  return request.put(`/items/${id}/finish`)
}

/**
 * 查询我的发布
 */
export function getMyItems(params) {
  return request.get('/items/my', { params })
}
