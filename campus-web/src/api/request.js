import axios from 'axios'
import { ElMessage } from 'element-plus'

const 请求 = axios.create({
  baseURL: '/api',
  timeout: 15000
})

// 标记是否正在刷新令牌
let 刷新中 = false
let 待重试请求队列 = []

// 防止重复弹出相同错误
let 上次错误消息 = ''
let 上次错误时间 = 0

function 弹出错误(消息) {
  const now = Date.now()
  // 2 秒内相同消息不重复弹出
  if (消息 !== 上次错误消息 || now - 上次错误时间 > 2000) {
    上次错误消息 = 消息
    上次错误时间 = now
    ElMessage.error(消息)
  }
}

// 清除登录状态并跳转
function 强制登出(消息) {
  localStorage.clear()
  if (window.location.pathname !== '/login') {
    ElMessage.error(消息 || '登录已失效，请重新登录')
    window.location.href = '/login'
  }
}

// 请求拦截器：自动带令牌
请求.interceptors.request.use(
  (config) => {
    const 令牌 = localStorage.getItem('访问令牌')
    if (令牌) {
      config.headers.Authorization = `Bearer ${令牌}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器
请求.interceptors.response.use(
  (response) => {
    const 数据 = response.data
    if (数据.code !== 200) {
      // 401/403 不在拦截器中弹 toast，由业务代码决定是否提示
      if (数据.code !== 401 && 数据.code !== 403) {
        弹出错误(数据.message || '请求失败')
      }
      return Promise.reject(new Error(数据.message))
    }
    return 数据
  },
  async (error) => {
    const 原始请求 = error.config

    // HTTP 401 — 尝试刷新令牌
    if (error.response && error.response.status === 401 && !原始请求._重试过) {
      if (!刷新中) {
        刷新中 = true
        原始请求._重试过 = true
        try {
          const 刷新令牌 = localStorage.getItem('刷新令牌')
          if (刷新令牌) {
            const 响应 = await axios.post('/api/auth/refresh', { 刷新令牌 })
            if (响应.data.code === 200) {
              const 新令牌 = 响应.data.data.访问令牌
              localStorage.setItem('访问令牌', 新令牌)
              待重试请求队列.forEach(cb => cb(新令牌))
              待重试请求队列 = []
              原始请求.headers.Authorization = `Bearer ${新令牌}`
              return 请求(原始请求)
            }
          }
        } catch {
          // 刷新失败
        } finally {
          刷新中 = false
        }
      } else {
        // 等待正在进行的刷新
        return new Promise((resolve) => {
          待重试请求队列.push((新令牌) => {
            原始请求.headers.Authorization = `Bearer ${新令牌}`
            resolve(请求(原始请求))
          })
        })
      }
      // 刷新失败 — 强制登出
      强制登出()
      return Promise.reject(error)
    }

    // HTTP 403 — 只提示一次
    if (error.response && error.response.status === 403) {
      弹出错误('权限不足')
      return Promise.reject(error)
    }

    // 网络错误
    if (!error.response) {
      弹出错误('网络连接失败，请检查网络')
    } else {
      弹出错误('服务器繁忙，请稍后重试')
    }
    return Promise.reject(error)
  }
)

export default 请求
