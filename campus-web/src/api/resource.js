import 请求 from './request'

/**
 * 上传资源（multipart form）
 */
export function 上传资源(文件, 标题, 分类ID, 描述) {
  const 表单数据 = new FormData()
  表单数据.append('文件', 文件)
  表单数据.append('标题', 标题)
  表单数据.append('分类ID', 分类ID)
  if (描述) 表单数据.append('描述', 描述)
  return 请求.post('/resources/upload', 表单数据, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

/**
 * 获取资源分页列表
 */
export function 获取资源列表({ 页码 = 1, 每页大小 = 12, 分类ID, 关键词 } = {}) {
  return 请求.get('/resources', { params: { 页码, 每页大小, 分类ID, 关键词 } })
}

/**
 * 获取资源详情
 */
export function 获取资源详情(id) {
  return 请求.get(`/resources/${id}`)
}

/**
 * 更新资源
 */
export function 更新资源(id, 数据) {
  return 请求.put(`/resources/${id}`, 数据)
}

/**
 * 删除资源
 */
export function 删除资源(id) {
  return 请求.delete(`/resources/${id}`)
}

/**
 * 下载资源（使用 fetch 保持认证 header）
 */
export async function 下载资源(id) {
  const 令牌 = localStorage.getItem('访问令牌')
  const 响应 = await fetch(`/api/resources/${id}/download`, {
    headers: { 'Authorization': `Bearer ${令牌}` }
  })
  if (!响应.ok) {
    const 错误数据 = await 响应.json().catch(() => ({ message: '下载失败' }))
    throw new Error(错误数据.message || '下载失败')
  }
  const 文件流 = await 响应.blob()
  const 处置头 = 响应.headers.get('Content-Disposition') || ''
  const 匹配 = 处置头.match(/filename\*=UTF-8''(.+)/)
  const 文件名 = 匹配 ? decodeURIComponent(匹配[1]) : '下载文件'
  return { 文件流, 文件名 }
}

/**
 * 获取分类树
 */
export function 获取分类树() {
  return 请求.get('/categories/tree')
}

/**
 * 获取所有分类（扁平）
 */
export function 获取所有分类() {
  return 请求.get('/categories')
}

// ========== 收藏 ==========
export function 收藏资源(资源ID) {
  return 请求.post(`/favorites/${资源ID}`)
}

export function 取消收藏(资源ID) {
  return 请求.delete(`/favorites/${资源ID}`)
}

export function 检查收藏状态(资源ID) {
  return 请求.get('/favorites/status', { params: { 资源ID } })
}

export function 获取我的收藏({ 页码 = 1, 每页大小 = 10 } = {}) {
  return 请求.get('/user/favorites', { params: { 页码, 每页大小 } })
}

// ========== 版本管理 ==========
export function 上传新版本(资源ID, 文件, 更新说明) {
  const 表单数据 = new FormData()
  表单数据.append('文件', 文件)
  if (更新说明) 表单数据.append('更新说明', 更新说明)
  return 请求.post(`/resources/${资源ID}/versions`, 表单数据, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function 获取版本历史(资源ID) {
  return 请求.get(`/resources/${资源ID}/versions`)
}

// ========== 分类管理 ==========
export function 创建分类({ 名称, 父级ID, 排序序号 }) {
  return 请求.post('/categories', { 名称, 父级ID, 排序序号 })
}

export function 更新分类(id, { 名称, 父级ID, 排序序号 }) {
  return 请求.put(`/categories/${id}`, { 名称, 父级ID, 排序序号 })
}

export function 删除分类(id) {
  return 请求.delete(`/categories/${id}`)
}
