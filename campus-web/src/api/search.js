import 请求 from './request'

/** 获取热门搜索关键词 (Top 10) */
export function 获取热门搜索() {
  return 请求.get('/search/hot')
}

/** 获取搜索建议 (title prefix match, up to 5) */
export function 获取搜索建议(关键词) {
  return 请求.get('/search/suggest', { params: { 关键词 } })
}

/** 获取首页数据 (最新资源 + 热门搜索) */
export function 获取首页数据() {
  return 请求.get('/home')
}
