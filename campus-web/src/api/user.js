import 请求 from './request'

/**
 * 用户登录
 */
export function 登录(账号, 密码) {
  return 请求.post('/auth/login', { 账号, 密码 })
}

/**
 * 获取当前用户信息
 */
export function 获取个人信息() {
  return 请求.get('/user/profile')
}

/**
 * 获取用户主页
 */
export function 获取用户主页(用户ID) {
  return 请求.get(`/user/homepage/${用户ID}`)
}

/**
 * 刷新访问令牌
 */
export function 刷新令牌(刷新令牌值) {
  return 请求.post('/auth/refresh', { 刷新令牌: 刷新令牌值 })
}

/**
 * 退出登录
 */
export function 退出登录() {
  return 请求.post('/auth/logout')
}
