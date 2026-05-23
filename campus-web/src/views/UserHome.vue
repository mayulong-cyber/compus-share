<template>
  <div class="用户主页">
    <!-- 用户信息头部 -->
    <el-card class="头部卡片">
      <div class="头部内容">
        <el-avatar :size="80" :icon="UserFilled" class="头像" />
        <div class="基本信息">
          <h2>{{ 用户数据.姓名 || '加载中...' }}</h2>
          <div class="标签行">
            <el-tag :type="角色标签类型" size="small">{{ 用户数据.角色 }}</el-tag>
            <span class="等级标签">Lv.{{ 用户数据.等级 }}</span>
          </div>
          <p class="注册时间">加入于 {{ 格式化时间(用户数据.创建时间) }}</p>
        </div>
        <div class="关注按钮区" v-if="是否他人主页">
          <el-button
            v-if="已关注"
            @click="切换关注"
            :loading="关注操作中"
          >已关注</el-button>
          <el-button
            v-else
            type="primary"
            @click="切换关注"
            :loading="关注操作中"
          >关注</el-button>
        </div>
      </div>

      <!-- 等级进度 -->
      <div class="等级区域">
        <div class="等级头部">
          <span>当前等级：Lv.{{ 用户数据.等级 }}</span>
          <span>下一级：Lv.{{ (用户数据.等级 || 0) + 1 > 6 ? 6 : (用户数据.等级 || 0) + 1 }}</span>
        </div>
        <el-progress
          :percentage="用户数据.等级进度百分比 || 0"
          :stroke-width="10"
          color="#6c63ff"
        >
          <span class="进度标签">{{ 用户数据.积分 || 0 }} 积分</span>
        </el-progress>
      </div>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="统计行">
      <el-col :span="4">
        <el-card shadow="hover" class="统计卡片">
          <div class="统计数">{{ 用户数据.上传数 || 0 }}</div>
          <div class="统计名">上传</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" class="统计卡片">
          <div class="统计数">{{ 用户数据.收藏数 || 0 }}</div>
          <div class="统计名">收藏</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" class="统计卡片">
          <div class="统计数">{{ 用户数据.下载数 || 0 }}</div>
          <div class="统计名">下载</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" class="统计卡片">
          <div class="统计数">{{ 用户数据.获赞数 || 0 }}</div>
          <div class="统计名">获赞</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" class="统计卡片">
          <div class="统计数">{{ 用户数据.关注数 || 0 }}</div>
          <div class="统计名">关注</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" class="统计卡片">
          <div class="统计数">{{ 用户数据.粉丝数 || 0 }}</div>
          <div class="统计名">粉丝</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 最近上传 -->
    <el-card class="板块卡片">
      <template #header>
        <span>最近上传的资源</span>
      </template>
      <el-empty description="暂无上传记录" :image-size="80" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { UserFilled } from '@element-plus/icons-vue'
import { 获取用户主页 } from '../api/user'
import { 获取用户社交统计, 关注用户, 取消关注, 检查关注状态 } from '../api/social'
import { 使用用户仓库 } from '../store/user'

const route = useRoute()
const 用户仓库 = 使用用户仓库()
const 用户数据 = ref({})
const 已关注 = ref(false)
const 关注操作中 = ref(false)

const 当前用户ID = computed(() => 用户仓库.用户ID)
const 查看用户ID = computed(() => route.params.id)
const 是否他人主页 = computed(() => String(当前用户ID.value) !== String(查看用户ID.value))

const 角色标签类型 = computed(() => {
  switch (用户数据.value.角色) {
    case '管理员': return 'danger'
    case '教师': return 'warning'
    default: return 'success'
  }
})

async function 切换关注() {
  关注操作中.value = true
  try {
    if (已关注.value) {
      await 取消关注(查看用户ID.value)
      已关注.value = false
      用户数据.value.粉丝数 = Math.max(0, (用户数据.value.粉丝数 || 1) - 1)
    } else {
      await 关注用户(查看用户ID.value)
      已关注.value = true
      用户数据.value.粉丝数 = (用户数据.value.粉丝数 || 0) + 1
    }
  } catch (e) {
    // ignore
  } finally {
    关注操作中.value = false
  }
}

function 格式化时间(时间) {
  if (!时间) return ''
  return new Date(时间).toLocaleDateString('zh-CN', {
    year: 'numeric', month: 'long', day: 'numeric'
  })
}

onMounted(async () => {
  try {
    const 用户ID = route.params.id
    const 响应 = await 获取用户主页(用户ID)
    用户数据.value = 响应.data
  } catch {
    // 忽略错误
  }

  // 加载社交统计
  try {
    const { data: 统计结果 } = await 获取用户社交统计(查看用户ID.value)
    const 统计 = 统计结果.data || {}
    用户数据.value.关注数 = 统计.关注数 || 0
    用户数据.value.粉丝数 = 统计.粉丝数 || 0
  } catch { /* ignore */ }

  // 检查关注状态（仅当查看他人主页时）
  if (是否他人主页.value) {
    try {
      const { data: 状态结果 } = await 检查关注状态(查看用户ID.value)
      已关注.value = 状态结果.data.已关注 || false
    } catch { /* ignore */ }
  }
})
</script>

<style scoped>
.用户主页 {
  padding: 20px;
  max-width: 900px;
}
.头部卡片 {
  margin-bottom: 20px;
}
.头部内容 {
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 20px;
}
.头像 {
  flex-shrink: 0;
}
.基本信息 h2 {
  margin: 0 0 8px;
  font-size: 22px;
  color: #303133;
}
.关注按钮区 {
  margin-left: auto;
}
.标签行 {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 4px;
}
.等级标签 {
  font-size: 14px;
  color: #6c63ff;
  font-weight: bold;
}
.注册时间 {
  margin: 4px 0 0;
  font-size: 13px;
  color: #909399;
}
.等级区域 {
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}
.等级头部 {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 13px;
  color: #606266;
}
.进度标签 {
  font-size: 12px;
  color: #6c63ff;
}
.统计行 {
  margin-bottom: 20px;
}
.统计卡片 {
  text-align: center;
}
.统计数 {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}
.统计名 {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}
.板块卡片 {
  margin: 0;
}
</style>
