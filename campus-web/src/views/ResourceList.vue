<template>
  <div class="资源列表页">
    <el-row :gutter="20">
      <el-col :span="4">
        <el-card class="分类面板">
          <template #header>分类筛选</template>
          <el-tree
            :data="分类树"
            :props="{ label: '名称', children: '子分类' }"
            node-key="id"
            highlight-current
            :current-node-key="选中分类ID"
            @node-click="分类点击"
          />
          <el-button v-if="选中分类ID" size="small" text @click="清除筛选">清除筛选</el-button>
        </el-card>
      </el-col>
      <el-col :span="20">
        <div class="操作栏">
          <el-input
            v-model="搜索关键词"
            placeholder="搜索资源标题..."
            clearable
            @clear="搜索"
            @keyup.enter="搜索"
            class="搜索输入"
          >
            <template #append>
              <el-button @click="搜索">
                <el-icon><Search /></el-icon>搜索
              </el-button>
            </template>
          </el-input>
          <el-button type="primary" @click="$router.push('/资源/上传')">
            <el-icon><Plus /></el-icon>上传资源
          </el-button>
        </div>

        <div v-if="热门搜索列表.length > 0" class="热门搜索行">
          <span class="热门标签">热门搜索：</span>
          <el-tag
            v-for="项 in 热门搜索列表"
            :key="项.关键词"
            size="small"
            class="热门标签"
            @click="使用热门搜索(项.关键词)"
          >
            {{ 项.关键词 }}
          </el-tag>
        </div>

        <div v-loading="加载中" class="资源网格">
          <el-row :gutter="16">
            <el-col :span="6" v-for="资源 in 资源列表" :key="资源.id" style="margin-bottom: 16px">
              <el-card class="资源卡片" shadow="hover" @click="$router.push(`/资源/${资源.id}`)">
                <div class="卡片标题">{{ 资源.标题 }}</div>
                <div class="卡片信息">
                  <span class="上传者">{{ 资源.上传者姓名 }}</span>
                  <span class="文件大小">{{ 格式化大小(资源.文件大小) }}</span>
                </div>
                <div class="卡片统计">
                  <span><el-icon><View /></el-icon> {{ 资源.浏览数 }}</span>
                  <span><el-icon><Download /></el-icon> {{ 资源.下载数 }}</span>
                  <span class="时间">{{ 格式化时间(资源.创建时间) }}</span>
                </div>
              </el-card>
            </el-col>
          </el-row>
          <el-empty v-if="资源列表.length === 0 && !加载中" description="暂无资源" />
        </div>

        <el-pagination
          v-if="总数 > 每页大小"
          class="分页"
          background
          layout="prev, pager, next"
          :total="总数"
          :page-size="每页大小"
          v-model:current-page="当前页码"
          @current-change="加载资源列表"
        />
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Search, Plus, View, Download } from '@element-plus/icons-vue'
import { 获取资源列表, 获取分类树 } from '../api/resource'
import { 获取热门搜索 } from '../api/search'

const route = useRoute()

const 分类树 = ref([])
const 资源列表 = ref([])
const 加载中 = ref(false)
const 搜索关键词 = ref('')
const 选中分类ID = ref(null)
const 当前页码 = ref(1)
const 每页大小 = ref(12)
const 总数 = ref(0)
const 热门搜索列表 = ref([])

onMounted(async () => {
  if (route.query.关键词) {
    搜索关键词.value = route.query.关键词
  }
  await Promise.all([加载分类(), 加载资源列表(), 加载热门搜索()])
})

async function 加载分类() {
  try {
    const { data } = await 获取分类树()
    分类树.value = data.data || []
  } catch {
    // ignore
  }
}

async function 加载热门搜索() {
  try {
    const { data } = await 获取热门搜索()
    热门搜索列表.value = data.data || []
  } catch {
    // ignore
  }
}

async function 使用热门搜索(关键词) {
  搜索关键词.value = 关键词
  搜索()
}

async function 加载资源列表() {
  加载中.value = true
  try {
    const { data: 结果 } = await 获取资源列表({
      页码: 当前页码.value,
      每页大小: 每页大小.value,
      分类ID: 选中分类ID.value || undefined,
      关键词: 搜索关键词.value || undefined
    })
    const d = 结果.data
    资源列表.value = d.列表 || []
    总数.value = d.总数 || 0
  } catch {
    资源列表.value = []
  } finally {
    加载中.value = false
  }
}

function 搜索() {
  当前页码.value = 1
  加载资源列表()
}

function 分类点击(节点) {
  选中分类ID.value = 节点.id
  当前页码.value = 1
  加载资源列表()
}

function 清除筛选() {
  选中分类ID.value = null
  当前页码.value = 1
  加载资源列表()
}

function 格式化大小(bytes) {
  if (!bytes) return '未知'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  if (bytes < 1024 * 1024 * 1024) return (bytes / (1024 * 1024)).toFixed(1) + ' MB'
  return (bytes / (1024 * 1024 * 1024)).toFixed(2) + ' GB'
}

function 格式化时间(iso时间) {
  if (!iso时间) return ''
  const d = new Date(iso时间)
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}
</script>

<style scoped>
.资源列表页 {
  height: 100%;
}
.分类面板 {
  position: sticky;
  top: 0;
}
.操作栏 {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}
.搜索输入 {
  flex: 1;
}
.资源卡片 {
  cursor: pointer;
  transition: transform 0.2s;
}
.资源卡片:hover {
  transform: translateY(-2px);
}
.卡片标题 {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.卡片信息 {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}
.卡片统计 {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #909399;
  align-items: center;
}
.卡片统计 .时间 {
  margin-left: auto;
}
.分页 {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
.热门搜索行 {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;
  font-size: 13px;
  color: #606266;
}
.热门标签 {
  cursor: pointer;
}
</style>
