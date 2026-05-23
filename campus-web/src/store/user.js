import { defineStore } from 'pinia'
import { ref } from 'vue'

export const 使用用户仓库 = defineStore('用户', () => {
  const 用户ID = ref(localStorage.getItem('用户ID') || '')
  const 用户姓名 = ref(localStorage.getItem('用户姓名') || '')
  const 角色 = ref(localStorage.getItem('角色') || '')
  const 访问令牌 = ref(localStorage.getItem('访问令牌') || '')
  const 积分 = ref(parseInt(localStorage.getItem('积分') || '0'))
  const 等级 = ref(parseInt(localStorage.getItem('等级') || '1'))

  function 设置用户信息(信息) {
    用户ID.value = 信息.用户ID || ''
    用户姓名.value = 信息.用户姓名 || ''
    角色.value = 信息.角色 || ''
    访问令牌.value = 信息.访问令牌 || ''
    积分.value = 信息.积分 || 0
    等级.value = 信息.等级 || 1

    localStorage.setItem('访问令牌', 信息.访问令牌 || '')
    localStorage.setItem('刷新令牌', 信息.刷新令牌 || '')
    localStorage.setItem('用户ID', 用户ID.value)
    localStorage.setItem('用户姓名', 用户姓名.value)
    localStorage.setItem('角色', 角色.value)
    localStorage.setItem('积分', String(积分.value))
    localStorage.setItem('等级', String(等级.value))
  }

  function 更新用户信息(信息) {
    积分.value = 信息.积分 || 积分.value
    等级.value = 信息.等级 || 等级.value
    localStorage.setItem('积分', String(积分.value))
    localStorage.setItem('等级', String(等级.value))
  }

  async function 退出登录() {
    try {
      const { 退出登录 } = await import('../api/user')
      await 退出登录()
    } catch {
      // 忽略错误
    }
    用户ID.value = ''
    用户姓名.value = ''
    角色.value = ''
    访问令牌.value = ''
    积分.value = 0
    等级.value = 1
    localStorage.clear()
  }

  function 是否已登录() {
    return !!访问令牌.value
  }

  return { 用户ID, 用户姓名, 角色, 访问令牌, 积分, 等级, 设置用户信息, 更新用户信息, 退出登录, 是否已登录 }
})
