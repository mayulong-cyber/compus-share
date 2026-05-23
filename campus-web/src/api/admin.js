import 请求 from './request'

// ========== 用户管理 ==========
export function 获取用户列表({ 页码 = 1, 每页大小 = 10, 关键词, 角色, 状态 } = {}) {
  const params = { 页码, 每页大小 }
  if (关键词) params.关键词 = 关键词
  if (角色) params.角色 = 角色
  if (状态) params.状态 = 状态
  return 请求.get('/admin/users', { params })
}

export function 更新用户状态(用户ID, 状态) {
  return 请求.put(`/admin/users/${用户ID}/status`, { 状态 })
}

// ========== 资源审核 ==========
export function 获取审核资源列表({ 页码 = 1, 每页大小 = 10 } = {}) {
  return 请求.get('/admin/resources/audit', { params: { 页码, 每页大小 } })
}

export function 审核资源(资源ID, 通过 = true) {
  return 请求.put(`/admin/resources/${资源ID}/audit`, { 通过 })
}

// ========== 统计面板 ==========
export function 获取统计数据() {
  return 请求.get('/admin/statistics')
}
