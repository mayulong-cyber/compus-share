<template>
  <div v-if="验证完成" style="height: 100%">
    <router-view />
  </div>
  <div v-else style="display: flex; align-items: center; justify-content: center; height: 100%;">
    <el-icon class="加载图标" :size="32"><Loading /></el-icon>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Loading } from '@element-plus/icons-vue'
import 请求 from './api/request'

const router = useRouter()
const 验证完成 = ref(false)

onMounted(async () => {
  const 令牌 = localStorage.getItem('访问令牌')
  if (令牌) {
    try {
      // 调用 profile 验证令牌是否有效
      await 请求.get('/user/profile')
    } catch {
      // 令牌无效，清除所有登录状态
      localStorage.clear()
      router.replace('/login')
    }
  }
  验证完成.value = true
})
</script>

<style>
html, body, #app {
  margin: 0;
  padding: 0;
  height: 100%;
  font-family: "Microsoft YaHei", "微软雅黑", "PingFang SC", "Helvetica Neue", sans-serif;
}
.加载图标 {
  animation: spin 1s linear infinite;
  color: #409EFF;
}
@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
</style>
