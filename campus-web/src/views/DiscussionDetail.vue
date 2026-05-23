<template>
  <div class="讨论详情页" v-loading="加载中">
    <div v-if="帖子">
      <el-card>
        <template #header>
          <div class="详情头部">
            <h2>{{ 帖子.标题 }}</h2>
            <div>
              <el-button @click="$router.push('/讨论区')">返回列表</el-button>
              <el-button
                v-if="是否管理员 || String(帖子.用户ID) === 用户仓库.用户ID"
                type="danger"
                @click="确认删除"
              >删除</el-button>
            </div>
          </div>
        </template>

        <div class="帖子信息">
          <el-tag size="small" type="info">{{ 帖子.版块名称 }}</el-tag>
          <span class="帖子用户">{{ 帖子.用户姓名 }}</span>
          <span class="帖子时间">发布于 {{ 格式化时间(帖子.创建时间) }}</span>
          <span v-if="帖子.更新时间 !== 帖子.创建时间" class="帖子时间">更新于 {{ 格式化时间(帖子.更新时间) }}</span>
          <span><el-icon><View /></el-icon> {{ 帖子.浏览数 }}</span>
        </div>

        <el-divider />

        <div class="帖子内容" v-html="渲染内容" />
      </el-card>
    </div>

    <el-card v-else-if="!加载中">
      <el-empty description="帖子不存在或已被删除" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { View } from '@element-plus/icons-vue'
import { marked } from 'marked'
import { 获取讨论详情, 删除帖子 } from '../api/social'
import { 使用用户仓库 } from '../store/user'

const route = useRoute()
const router = useRouter()
const 用户仓库 = 使用用户仓库()

const 帖子 = ref(null)
const 加载中 = ref(true)

const 是否管理员 = computed(() => 用户仓库.角色 === '管理员')
const 渲染内容 = computed(() => {
  if (!帖子.value || !帖子.value.内容) return ''
  return marked(帖子.value.内容)
})

onMounted(async () => {
  const id = route.params.id
  if (!id) return
  try {
    const { data } = await 获取讨论详情(id)
    帖子.value = data.data
  } catch {
    帖子.value = null
  } finally {
    加载中.value = false
  }
})

async function 确认删除() {
  try {
    await ElMessageBox.confirm('确定要删除该帖子吗？删除后无法恢复。', '确认删除', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await 删除帖子(route.params.id)
    ElMessage.success('删除成功')
    router.push('/讨论区')
  } catch {
    ElMessage.error('删除失败')
  }
}

function 格式化时间(iso时间) {
  if (!iso时间) return ''
  const d = new Date(iso时间)
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  return `${y}-${m}-${day} ${h}:${min}`
}
</script>

<style scoped>
.讨论详情页 {
  max-width: 860px;
  margin: 0 auto;
  padding: 20px;
}
.详情头部 {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.详情头部 h2 {
  margin: 0;
}
.帖子信息 {
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: 13px;
  color: #909399;
}
.帖子用户 {
  font-weight: 600;
  color: #303133;
}
.帖子时间 {
  color: #909399;
}
.帖子内容 {
  line-height: 1.8;
  font-size: 15px;
  color: #303133;
}
.帖子内容 :deep(h1),
.帖子内容 :deep(h2),
.帖子内容 :deep(h3) {
  margin-top: 16px;
  margin-bottom: 8px;
}
.帖子内容 :deep(p) {
  margin-bottom: 12px;
}
.帖子内容 :deep(code) {
  background: #f0f2f5;
  padding: 2px 6px;
  border-radius: 3px;
  font-size: 13px;
}
.帖子内容 :deep(pre) {
  background: #f0f2f5;
  padding: 12px;
  border-radius: 4px;
  overflow-x: auto;
}
</style>
