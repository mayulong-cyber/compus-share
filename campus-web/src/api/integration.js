import 请求 from './request'

// ========== 图书馆 ==========
export function 检索图书({ 关键词 = '', 页码 = 1, 每页大小 = 10 } = {}) {
  return 请求.get('/integration/library/books', { params: { 关键词, 页码, 每页大小 } })
}

export function 图书详情(isbn) {
  return 请求.get(`/integration/library/books/${isbn}`)
}

// ========== 教务系统 ==========
export function 查询课表({ 学期, 页码 = 1, 每页大小 = 20 } = {}) {
  return 请求.get('/integration/academic/courses', { params: { 学期, 页码, 每页大小 } })
}

export function 查询成绩(学期) {
  return 请求.get('/integration/academic/grades', { params: { 学期 } })
}

// ========== 实验室 ==========
export function 实验室列表() {
  return 请求.get('/integration/lab/rooms')
}

export function 实验室空闲时段(实验室ID, 日期) {
  return 请求.get(`/integration/lab/rooms/${实验室ID}/schedule`, { params: { 日期 } })
}
