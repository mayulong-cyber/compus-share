import 请求 from './request'

// ========== 评论 ==========
export function 获取资源评论(资源ID, { 页码 = 1, 每页大小 = 10 } = {}) {
  return 请求.get(`/resources/${资源ID}/comments`, { params: { 页码, 每页大小 } })
}

export function 发表评论(资源ID, 内容, 父级ID = null) {
  return 请求.post(`/resources/${资源ID}/comments`, { 内容, 父级ID })
}

export function 删除评论(评论ID) {
  return 请求.delete(`/comments/${评论ID}`)
}

export function 点赞评论(评论ID) {
  return 请求.post(`/comments/${评论ID}/like`)
}

// ========== 讨论区 ==========
export function 获取版块列表() {
  return 请求.get('/discussions/sections')
}

export function 获取讨论列表({ 版块ID, 页码 = 1, 每页大小 = 10, 关键词 } = {}) {
  const params = { 页码, 每页大小 }
  if (版块ID) params.版块ID = 版块ID
  if (关键词) params.关键词 = 关键词
  return 请求.get('/discussions', { params })
}

export function 获取讨论详情(id) {
  return 请求.get(`/discussions/${id}`)
}

export function 发布帖子(版块ID, 标题, 内容) {
  return 请求.post('/discussions', { 版块ID, 标题, 内容 })
}

export function 删除帖子(id) {
  return 请求.delete(`/discussions/${id}`)
}

// ========== 关注 ==========
export function 关注用户(被关注者ID) {
  return 请求.post(`/follow/${被关注者ID}`)
}

export function 取消关注(被关注者ID) {
  return 请求.delete(`/follow/${被关注者ID}`)
}

export function 检查关注状态(被关注者ID) {
  return 请求.get('/follow/status', { params: { 被关注者ID } })
}

export function 获取关注列表(用户ID, { 页码 = 1, 每页大小 = 10 } = {}) {
  return 请求.get('/follow/following', { params: { 用户ID, 页码, 每页大小 } })
}

export function 获取粉丝列表(用户ID, { 页码 = 1, 每页大小 = 10 } = {}) {
  return 请求.get('/follow/followers', { params: { 用户ID, 页码, 每页大小 } })
}

export function 获取用户社交统计(用户ID) {
  return 请求.get(`/social/user-stats/${用户ID}`)
}

// ========== 私信 ==========
export function 发送私信(接收者ID, 内容) {
  return 请求.post('/messages', { 接收者ID, 内容 })
}

export function 获取会话列表() {
  return 请求.get('/messages/conversations')
}

export function 获取会话消息(对方用户ID, { 页码 = 1, 每页大小 = 20 } = {}) {
  return 请求.get(`/messages/with/${对方用户ID}`, { params: { 页码, 每页大小 } })
}

export function 获取未读消息数() {
  return 请求.get('/messages/unread/count')
}
