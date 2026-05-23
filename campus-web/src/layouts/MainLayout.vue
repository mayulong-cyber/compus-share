<template>
  <el-container class="主布局">
    <!-- 顶部导航 -->
    <el-header class="顶部导航">
      <div class="左侧">
        <span class="平台名称" @click="$router.push('/首页')">校内资源分享平台</span>
      </div>
      <div class="中间">
        <el-input
          v-model="搜索关键词"
          placeholder="搜索资源..."
          :prefix-icon="Search"
          size="default"
          class="搜索框"
          clearable
          @keyup.enter="执行搜索"
        />
      </div>
      <div class="右侧">
        <el-badge :value="未读消息数" :max="99" :hidden="未读消息数 === 0" class="消息图标" @click="$router.push('/消息')">
          <el-icon :size="20"><Bell /></el-icon>
        </el-badge>
        <el-dropdown @command="处理命令">
          <span class="用户区域">
            <el-avatar :size="32" :icon="UserFilled" />
            <span class="用户名">{{ 用户仓库.用户姓名 }}</span>
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="个人主页">个人主页</el-dropdown-item>
              <el-dropdown-item command="我的收藏">我的收藏</el-dropdown-item>
              <el-dropdown-item command="我的上传">我的上传</el-dropdown-item>
              <el-dropdown-item divided command="退出登录">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>

    <el-container>
      <!-- 侧边栏 -->
      <el-aside class="侧边栏" width="200px">
        <el-menu
          :default-active="当前路由"
          router
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
        >
          <el-menu-item index="/首页">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/资源/浏览">
            <el-icon><Folder /></el-icon>
            <span>资源浏览</span>
          </el-menu-item>
          <el-menu-item index="/资源/上传">
            <el-icon><Upload /></el-icon>
            <span>上传资源</span>
          </el-menu-item>
          <el-menu-item index="/讨论区">
            <el-icon><ChatDotRound /></el-icon>
            <span>讨论区</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <!-- 主内容区 -->
      <el-main class="内容区">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Search, Bell, UserFilled, ArrowDown, HomeFilled, Folder, ChatDotRound, Upload } from '@element-plus/icons-vue'
import { 使用用户仓库 } from '../store/user'
import { 获取未读消息数 } from '../api/social'

const router = useRouter()
const route = useRoute()
const 用户仓库 = 使用用户仓库()
const 搜索关键词 = ref('')
const 未读消息数 = ref(0)

const 当前路由 = ref(route.path)

let 轮询定时器 = null

async function 刷新未读消息数() {
  try {
    const { data: 结果 } = await 获取未读消息数()
    未读消息数.value = 结果.data.未读数 || 0
  } catch { /* ignore */ }
}

onMounted(() => {
  刷新未读消息数()
  轮询定时器 = setInterval(刷新未读消息数, 30000)
})

onUnmounted(() => {
  if (轮询定时器) {
    clearInterval(轮询定时器)
  }
})

async function 处理命令(命令) {
  if (命令 === '退出登录') {
    await 用户仓库.退出登录()
    router.push('/login')
  } else if (命令 === '个人主页') {
    const 用户ID = 用户仓库.用户ID
    if (用户ID) {
      router.push(`/用户/${用户ID}`)
    }
  }
}

function 执行搜索() {
  const 关键词 = 搜索关键词.value.trim()
  if (关键词) {
    router.push({ path: '/资源/浏览', query: { 关键词 } })
  } else {
    router.push('/资源/浏览')
  }
}
</script>

<style scoped>
.主布局 {
  height: 100vh;
}
.顶部导航 {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #1a73e8;
  padding: 0 24px;
  height: 56px;
}
.左侧 .平台名称 {
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  cursor: pointer;
  letter-spacing: 2px;
}
.中间 .搜索框 {
  width: 360px;
}
.右侧 {
  display: flex;
  align-items: center;
  gap: 20px;
  color: #fff;
}
.消息图标 {
  cursor: pointer;
}
.用户区域 {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}
.用户名 {
  color: #fff;
  font-size: 14px;
}
.侧边栏 {
  background: #304156;
  overflow-y: auto;
}
.内容区 {
  background: #f0f2f5;
  overflow-y: auto;
}
</style>
