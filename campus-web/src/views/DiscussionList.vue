<template>
  <div class="讨论区页">
    <el-row :gutter="20">
      <el-col :span="24">
        <div class="操作栏">
          <el-button type="primary" @click="打开发帖对话框" v-if="已登录">
            <el-icon><Edit /></el-icon>发布新帖
          </el-button>
          <el-input
            v-model="搜索关键词"
            placeholder="搜索帖子标题..."
            clearable
            @clear="搜索"
            @keyup.enter="搜索"
            class="搜索输入"
          />
        </div>

        <!-- 版块标签 -->
        <el-tabs v-model="当前版块" @tab-change="版块切换" class="版块标签">
          <el-tab-pane label="全部" :name="0" />
          <el-tab-pane
            v-for="版块 in 版块列表"
            :key="版块.版块ID"
            :label="版块.版块名称"
            :name="版块.版块ID"
          />
        </el-tabs>

        <!-- 帖子列表 -->
        <div v-loading="加载中">
          <div v-if="帖子列表.length === 0 && !加载中" class="空状态">
            <el-empty description="暂无帖子" />
          </div>
          <div v-for="帖子 in 帖子列表" :key="帖子.帖子ID" class="帖子项" @click="$router.push(`/讨论区/${帖子.帖子ID}`)">
            <div class="帖子头部">
              <el-tag v-if="帖子.是否置顶" type="danger" size="small" class="置顶标签">置顶</el-tag>
              <span class="帖子标题">{{ 帖子.标题 }}</span>
              <el-tag size="small" type="info">{{ 帖子.版块名称 }}</el-tag>
            </div>
            <div class="帖子信息">
              <span>{{ 帖子.用户姓名 }}</span>
              <span><el-icon><View /></el-icon> {{ 帖子.浏览数 }}</span>
              <span>{{ 格式化时间(帖子.创建时间) }}</span>
            </div>
          </div>
        </div>

        <el-pagination
          v-if="总数 > 每页大小"
          class="分页"
          background
          layout="prev, pager, next"
          :total="总数"
          :page-size="每页大小"
          v-model:current-page="当前页码"
          @current-change="加载帖子"
        />
      </el-col>
    </el-row>

    <!-- 发帖对话框 -->
    <el-dialog v-model="发帖可见" title="发布新帖" width="600px">
      <el-form :model="发帖表单">
        <el-form-item label="版块">
          <el-select v-model="发帖表单.版块ID" placeholder="选择版块">
            <el-option v-for="版块 in 版块列表" :key="版块.版块ID" :label="版块.版块名称" :value="版块.版块ID" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model="发帖表单.标题" maxlength="128" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="发帖表单.内容" type="textarea" :rows="8" maxlength="10000" show-word-limit placeholder="支持 Markdown 格式..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="发帖可见 = false">取消</el-button>
        <el-button type="primary" @click="提交发帖" :loading="提交中">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Edit, View } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { 获取版块列表, 获取讨论列表, 发布帖子 } from '../api/social'
import { 使用用户仓库 } from '../store/user'

const 用户仓库 = 使用用户仓库()
const 已登录 = ref(!!用户仓库.用户ID)

const 版块列表 = ref([])
const 帖子列表 = ref([])
const 加载中 = ref(false)
const 当前版块 = ref(0)
const 当前页码 = ref(1)
const 每页大小 = ref(10)
const 总数 = ref(0)
const 搜索关键词 = ref('')

const 发帖可见 = ref(false)
const 提交中 = ref(false)
const 发帖表单 = ref({ 版块ID: null, 标题: '', 内容: '' })

onMounted(async () => {
  await Promise.all([加载版块(), 加载帖子()])
})

async function 加载版块() {
  try {
    const { data } = await 获取版块列表()
    版块列表.value = data.data || []
  } catch { /* ignore */ }
}

async function 加载帖子() {
  加载中.value = true
  try {
    const params = { 页码: 当前页码.value, 每页大小: 每页大小.value }
    if (当前版块.value > 0) params.版块ID = 当前版块.value
    if (搜索关键词.value) params.关键词 = 搜索关键词.value
    const { data: 结果 } = await 获取讨论列表(params)
    const d = 结果.data
    帖子列表.value = d.列表 || []
    总数.value = d.总数 || 0
  } catch {
    帖子列表.value = []
  } finally {
    加载中.value = false
  }
}

function 版块切换() {
  当前页码.value = 1
  加载帖子()
}

function 搜索() {
  当前页码.value = 1
  加载帖子()
}

function 打开发帖对话框() {
  if (!已登录.value) {
    ElMessage.warning('请先登录')
    return
  }
  发帖表单.value = { 版块ID: 版块列表.value.length > 0 ? 版块列表.value[0].版块ID : 1, 标题: '', 内容: '' }
  发帖可见.value = true
}

async function 提交发帖() {
  if (!发帖表单.value.标题.trim() || !发帖表单.value.内容.trim()) {
    ElMessage.warning('标题和内容不能为空')
    return
  }
  提交中.value = true
  try {
    await 发布帖子(发帖表单.value.版块ID, 发帖表单.value.标题, 发帖表单.value.内容)
    ElMessage.success('发布成功')
    发帖可见.value = false
    当前页码.value = 1
    await 加载帖子()
  } catch (e) {
    ElMessage.error(e.message || '发布失败')
  } finally {
    提交中.value = false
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
.讨论区页 {
  padding: 20px;
}
.操作栏 {
  display: flex;
  gap: 12px;
  margin-bottom: 8px;
}
.搜索输入 {
  flex: 1;
  max-width: 360px;
}
.版块标签 {
  margin-bottom: 16px;
}
.帖子项 {
  cursor: pointer;
  padding: 14px 16px;
  border-bottom: 1px solid #ebeef5;
  transition: background 0.2s;
}
.帖子项:hover {
  background: #f5f7fa;
}
.帖子头部 {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}
.置顶标签 {
  flex-shrink: 0;
}
.帖子标题 {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  flex: 1;
}
.帖子信息 {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #909399;
}
.分页 {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
.空状态 {
  padding: 40px 0;
}
</style>
