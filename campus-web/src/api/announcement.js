import 请求 from './request'

export function 获取公告列表({ 页码 = 1, 每页大小 = 10 } = {}) {
  return 请求.get('/announcements', { params: { 页码, 每页大小 } })
}

export function 获取公告详情(id) {
  return 请求.get(`/announcements/${id}`)
}

export function 创建公告({ 标题, 内容, 是否置顶 }) {
  return 请求.post('/announcements', { 标题, 内容, 是否置顶 })
}

export function 更新公告(id, { 标题, 内容, 是否置顶 }) {
  return 请求.put(`/announcements/${id}`, { 标题, 内容, 是否置顶 })
}

export function 删除公告(id) {
  return 请求.delete(`/announcements/${id}`)
}
