<template>
  <div class="首页">
    <el-row :gutter="20">
      <!-- 左侧主内容 -->
      <el-col :span="16">
        <div class="欢迎卡片">
          <h2>欢迎回来，{{ 用户仓库.用户姓名 }}</h2>
          <div class="用户概况">
            <el-tag :type="角色标签类型" size="small">{{ 用户仓库.角色 }}</el-tag>
            <el-divider direction="vertical" />
            <span class="积分信息">
              <el-icon><StarFilled /></el-icon>
              积分：{{ 用户信息.积分 ?? 用户仓库.积分 }}
            </span>
            <el-divider direction="vertical" />
            <span class="等级信息">
              <el-icon><Medal /></el-icon>
              等级：Lv.{{ 用户信息.等级 ?? 用户仓库.等级 }}
            </span>
          </div>
          <!-- 等级进度条 -->
          <div class="进度区域">
            <span class="进度文本">
              Lv.{{ 用户信息.等级 ?? 用户仓库.等级 }}
              →
              Lv.{{ (用户信息.等级 ?? 用户仓库.等级) + 1 }}
            </span>
            <el-progress
              :percentage="用户信息.等级进度百分比 ?? 0"
              :stroke-width="8"
              :show-text="false"
              color="#6c63ff"
            />
            <span class="进度文本">
              {{ 用户信息.积分 ?? 用户仓库.积分 }} / {{ 用户信息.下一级所需积分 ?? 0 }} 积分
            </span>
          </div>
        </div>

        <!-- 最新资源 -->
        <el-card class="板块卡片">
          <template #header>
            <div class="卡片头部">
              <span>最新资源</span>
              <el-button type="primary" size="small" :icon="Plus" @click="$router.push('/资源/上传')">上传资源</el-button>
            </div>
          </template>
          <div v-if="最新资源列表.length > 0" class="资源网格">
            <el-row :gutter="16">
              <el-col :span="6" v-for="资源 in 最新资源列表" :key="资源.id" style="margin-bottom: 16px">
                <el-card class="资源卡片" shadow="hover" @click="$router.push(`/资源/${资源.id}`)">
                  <div class="卡片标题">{{ 资源.标题 }}</div>
                  <div class="卡片信息">
                    <span class="上传者">{{ 资源.上传者姓名 }}</span>
                    <span class="文件大小">{{ 格式化大小(资源.文件大小) }}</span>
                  </div>
                  <div class="卡片统计">
                    <span><el-icon><View /></el-icon> {{ 资源.浏览数 }}</span>
                    <span><el-icon><Download /></el-icon> {{ 资源.下载数 }}</span>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>
          <el-empty v-else description="暂无资源数据" />
        </el-card>
      </el-col>

      <!-- 右侧边栏 -->
      <el-col :span="8">
        <el-card class="板块卡片">
          <template #header>
            <span>公告通知</span>
          </template>
          <div v-if="公告列表.length > 0" class="公告列表">
            <div
              v-for="公告 in 公告列表"
              :key="公告.公告ID"
              :class="['公告项', { '置顶': 公告.是否置顶 }]"
            >
              <div class="公告标题">
                <el-tag v-if="公告.是否置顶" type="danger" size="small" effect="dark">置顶</el-tag>
                <span>{{ 公告.标题 }}</span>
              </div>
              <div class="公告信息">
                <span>{{ 公告.发布者姓名 }}</span>
                <span>{{ 短时间(公告.创建时间) }}</span>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无公告" :image-size="60" />
        </el-card>

        <el-card class="板块卡片" style="margin-top: 16px">
          <template #header>
            <span>热门搜索</span>
          </template>
          <div v-if="热门搜索列表.length > 0" class="热门标签区">
            <el-tag
              v-for="(项, index) in 热门搜索列表"
              :key="项.关键词"
              :type="标签类型(index)"
              class="热门标签"
              @click="$router.push({ path: '/资源/浏览', query: { 关键词: 项.关键词 } })"
            >
              {{ 项.关键词 }}
              <span class="搜索次数">{{ 项.搜索次数 }}</span>
            </el-tag>
          </div>
          <el-empty v-else description="暂无数据" :image-size="60" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Plus, StarFilled, Medal, View, Download } from '@element-plus/icons-vue'
import { 使用用户仓库 } from '../store/user'
import { 获取个人信息 } from '../api/user'
import { 获取首页数据 } from '../api/search'
import { 获取公告列表 } from '../api/announcement'

const 用户仓库 = 使用用户仓库()
const 用户信息 = ref({})
const 最新资源列表 = ref([])
const 热门搜索列表 = ref([])
const 公告列表 = ref([])

const 角色标签类型 = computed(() => {
  switch (用户仓库.角色) {
    case '管理员': return 'danger'
    case '教师': return 'warning'
    default: return 'success'
  }
})

function 标签类型(index) {
  const 类型列表 = ['', 'success', 'warning', 'info', 'danger']
  return 类型列表[index % 类型列表.length]
}

function 格式化大小(bytes) {
  if (!bytes) return '未知'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  if (bytes < 1024 * 1024 * 1024) return (bytes / (1024 * 1024)).toFixed(1) + ' MB'
  return (bytes / (1024 * 1024 * 1024)).toFixed(2) + ' GB'
}

function 短时间(iso时间) {
  if (!iso时间) return ''
  const d = new Date(iso时间)
  const now = new Date()
  const h = String(d.getHours()).padStart(2, '0')
  const m = String(d.getMinutes()).padStart(2, '0')
  if (now.toDateString() === d.toDateString()) {
    return `${h}:${m}`
  }
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${month}-${day} ${h}:${m}`
}

onMounted(async () => {
  try {
    const 响应 = await 获取个人信息()
    用户信息.value = 响应.data
    用户仓库.更新用户信息(响应.data)
  } catch {
    // 忽略错误
  }
  try {
    const { data: 首页结果 } = await 获取首页数据()
    最新资源列表.value = 首页结果.data.最新资源 || []
    热门搜索列表.value = 首页结果.data.热门搜索 || []
  } catch {
    // 忽略错误
  }
  try {
    const { data: 公告结果 } = await 获取公告列表({ 每页大小: 5 })
    公告列表.value = 公告结果.data.列表 || []
  } catch {
    // 忽略错误
  }
})
</script>

<style scoped>
.首页 {
  padding: 20px;
}
.欢迎卡片 {
  background: linear-gradient(135deg, #e8f0fe 0%, #f3e8ff 100%);
  padding: 24px;
  border-radius: 8px;
  margin-bottom: 20px;
}
.欢迎卡片 h2 {
  margin: 0 0 12px;
  font-size: 20px;
  color: #303133;
}
.用户概况 {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
  font-size: 14px;
  color: #606266;
}
.积分信息, .等级信息 {
  display: flex;
  align-items: center;
  gap: 4px;
}
.进度区域 {
  display: flex;
  align-items: center;
  gap: 12px;
  max-width: 480px;
}
.进度区域 .el-progress {
  flex: 1;
}
.进度文本 {
  font-size: 12px;
  color: #909399;
  white-space: nowrap;
}
.板块卡片 {
  margin-bottom: 0;
}
.卡片头部 {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.资源卡片 {
  cursor: pointer;
  transition: transform 0.2s;
}
.资源卡片:hover {
  transform: translateY(-2px);
}
.卡片标题 {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.卡片信息 {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;
  margin-bottom: 6px;
}
.卡片统计 {
  display: flex;
  gap: 10px;
  font-size: 12px;
  color: #909399;
  align-items: center;
}
.热门标签区 {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.热门标签 {
  cursor: pointer;
}
.热门标签:hover {
  opacity: 0.8;
}
.搜索次数 {
  margin-left: 4px;
  font-size: 11px;
  color: #909399;
}
.公告列表 {
  max-height: 300px;
  overflow-y: auto;
}
.公告项 {
  padding: 10px 0;
  border-bottom: 1px solid #f5f7fa;
  cursor: pointer;
}
.公告项:last-child {
  border-bottom: none;
}
.公告项:hover {
  color: #409EFF;
}
.公告项.置顶 {
  background: #fef0f0;
  margin: 0 -20px;
  padding: 10px 20px;
}
.公告标题 {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 500;
}
.公告信息 {
  display: flex;
  justify-content: space-between;
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
}
</style>
