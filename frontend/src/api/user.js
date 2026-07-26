import request from '../utils/request'

/**
 * 用户注册
 */
export function register(data) {
  return request.post('/user/register', data)
}

/**
 * 用户登录
 */
export function login(data) {
  return request.post('/user/login', data)
}

/**
 * 获取当前用户信息
 */
export function getCurrentUser() {
  return request.get('/user/me')
}

/**
 * 修改个人资料
 */
export function updateProfile(data) {
  return request.put('/user/profile', data)
}
