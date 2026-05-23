<template>
  <div class="资源详情页" v-loading="加载中">
    <el-card v-if="资源">
      <template #header>
        <div class="详情头部">
          <h2>{{ 资源.标题 }}</h2>
          <div v-if="是否所有者 || 是否管理员" class="操作按钮">
            <el-button type="warning" @click="打开编辑对话框">编辑</el-button>
            <el-button type="danger" @click="确认删除">删除</el-button>
          </div>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="上传者">{{ 资源.上传者姓名 }}</el-descriptions-item>
        <el-descriptions-item label="版本">{{ 资源.版本号 }}</el-descriptions-item>
        <el-descriptions-item label="文件大小">{{ 格式化大小(资源.文件大小) }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ 资源.状态 }}</el-descriptions-item>
        <el-descriptions-item label="浏览数">{{ 资源.浏览数 }}</el-descriptions-item>
        <el-descriptions-item label="下载数">{{ 资源.下载数 }}</el-descriptions-item>
        <el-descriptions-item label="上传时间">{{ 格式化时间(资源.创建时间) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ 格式化时间(资源.更新时间) }}</el-descriptions-item>
      </el-descriptions>

      <div class="描述区域">
        <h3>资源描述</h3>
        <p>{{ 资源.描述 || '暂无描述' }}</p>
      </div>

      <div class="下载区域">
        <el-button type="primary" size="large" @click="下载文件" :loading="下载中">
          <el-icon><Download /></el-icon>下载文件
        </el-button>
      </div>
    </el-card>

    <!-- 评论区 -->
    <el-card v-if="资源" class="评论区卡片">
      <template #header>
        <span>评论 ({{ 评论总数 }})</span>
      </template>
      <div class="评论输入区">
        <el-input
          v-model="评论内容"
          type="textarea"
          :rows="3"
          placeholder="写下你的评论..."
          maxlength="1024"
          show-word-limit
        />
        <el-button type="primary" class="发表按钮" @click="发表评论(null)" :loading="评论提交中">
          发表评论
        </el-button>
      </div>
      <div class="评论列表区" v-loading="评论加载中">
        <div v-if="评论列表.length === 0" class="暂无评论">暂无评论，快来发表第一条吧</div>
        <div v-for="评论 in 评论列表" :key="评论.评论ID" class="评论项">
          <div class="评论头部">
            <span class="评论用户">{{ 评论.用户姓名 }}</span>
            <span class="评论时间">{{ 格式化时间(评论.创建时间) }}</span>
          </div>
          <div class="评论内容">{{ 评论.内容 }}</div>
          <div class="评论操作">
            <el-button size="small" text @click="切换回复框(评论.评论ID)">回复</el-button>
            <el-button
              v-if="是否管理员 || String(评论.用户ID) === 用户仓库.用户ID"
              size="small"
              text
              type="danger"
              @click="删除指定评论(评论.评论ID)"
            >删除</el-button>
          </div>
          <!-- 回复输入 -->
          <div v-if="回复目标 === 评论.评论ID" class="回复输入区">
            <el-input
              v-model="回复内容"
              type="textarea"
              :rows="2"
              placeholder="写下你的回复..."
              maxlength="1024"
            />
            <el-button size="small" type="primary" @click="发表评论(评论.评论ID)" :loading="评论提交中">回复</el-button>
            <el-button size="small" @click="回复目标 = null">取消</el-button>
          </div>
          <!-- 子回复列表 -->
          <div v-if="评论.回复列表 && 评论.回复列表.length > 0" class="回复列表">
            <div v-for="回复 in 评论.回复列表" :key="回复.评论ID" class="回复项">
              <span class="回复用户">{{ 回复.用户姓名 }}</span>
              <span class="回复内容">{{ 回复.内容 }}</span>
              <span class="回复时间">{{ 格式化时间(回复.创建时间) }}</span>
              <el-button
                v-if="是否管理员 || String(回复.用户ID) === 用户仓库.用户ID"
                size="small"
                text
                type="danger"
                @click="删除指定评论(回复.评论ID)"
              >删除</el-button>
            </div>
          </div>
        </div>
      </div>
      <el-pagination
        v-if="评论总数 > 评论每页"
        class="评论分页"
        layout="prev, pager, next"
        :total="评论总数"
        :page-size="评论每页"
        v-model:current-page="评论当前页"
        @current-change="加载评论"
        small
      />
    </el-card>

    <el-card v-else-if="!加载中">
      <el-empty description="资源不存在或已被删除" />
    </el-card>

    <!-- 编辑对话框 -->
    <el-dialog v-model="编辑可见" title="编辑资源" width="500px">
      <el-form :model="编辑表单">
        <el-form-item label="标题">
          <el-input v-model="编辑表单.标题" maxlength="128" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="编辑表单.描述" type="textarea" :rows="4" maxlength="1024" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="编辑可见 = false">取消</el-button>
        <el-button type="primary" @click="提交编辑" :loading="提交中">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download } from '@element-plus/icons-vue'
import { 获取资源详情, 更新资源, 删除资源, 下载资源 as 下载资源API } from '../api/resource'
import { 获取资源评论, 发表评论 as 发表评论API, 删除评论 as 删除评论API } from '../api/social'
import { 使用用户仓库 } from '../store/user'

const route = useRoute()
const router = useRouter()
const 用户仓库 = 使用用户仓库()

const 资源 = ref(null)
const 加载中 = ref(true)
const 下载中 = ref(false)
const 编辑可见 = ref(false)
const 提交中 = ref(false)

const 编辑表单 = ref({ 标题: '', 描述: '' })

const 是否所有者 = computed(() => 资源.value && String(资源.value.上传者ID) === 用户仓库.用户ID)
const 是否管理员 = computed(() => 用户仓库.角色 === '管理员')

// 评论相关
const 评论列表 = ref([])
const 评论总数 = ref(0)
const 评论当前页 = ref(1)
const 评论每页 = ref(10)
const 评论内容 = ref('')
const 回复内容 = ref('')
const 回复目标 = ref(null)
const 评论加载中 = ref(false)
const 评论提交中 = ref(false)

onMounted(async () => {
  const id = route.params.id
  if (!id) return
  try {
    const { data } = await 获取资源详情(id)
    资源.value = data.data
  } catch {
    资源.value = null
  } finally {
    加载中.value = false
  }
  加载评论()
})

async function 下载文件() {
  if (!资源.value) return
  下载中.value = true
  try {
    const { 文件流, 文件名 } = await 下载资源API(资源.value.id)
    const url = URL.createObjectURL(文件流)
    const a = document.createElement('a')
    a.href = url
    a.download = 文件名
    a.click()
    URL.revokeObjectURL(url)
    ElMessage.success('下载成功')
    // 刷新数据以更新下载数
    const { data } = await 获取资源详情(资源.value.id)
    资源.value = data.data
  } catch (e) {
    ElMessage.error(e.message || '下载失败')
  } finally {
    下载中.value = false
  }
}

function 打开编辑对话框() {
  编辑表单.value = { 标题: 资源.value.标题, 描述: 资源.value.描述 || '' }
  编辑可见.value = true
}

async function 提交编辑() {
  提交中.value = true
  try {
    await 更新资源(资源.value.id, { 标题: 编辑表单.value.标题, 描述: 编辑表单.value.描述 })
    ElMessage.success('更新成功')
    编辑可见.value = false
    const { data } = await 获取资源详情(资源.value.id)
    资源.value = data.data
  } catch {
    ElMessage.error('更新失败')
  } finally {
    提交中.value = false
  }
}

async function 确认删除() {
  try {
    await ElMessageBox.confirm('确定要删除该资源吗？删除后无法恢复。', '确认删除', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await 删除资源(资源.value.id)
    ElMessage.success('删除成功')
    router.push('/资源/浏览')
  } catch {
    ElMessage.error('删除失败')
  }
}

async function 加载评论() {
  评论加载中.value = true
  try {
    const { data: 结果 } = await 获取资源评论(route.params.id, { 页码: 评论当前页.value, 每页大小: 评论每页.value })
    const d = 结果.data
    评论列表.value = d.列表 || []
    评论总数.value = d.总数 || 0
  } catch {
    评论列表.value = []
  } finally {
    评论加载中.value = false
  }
}

async function 发表评论(父级ID) {
  const 正文 = 父级ID ? 回复内容.value.trim() : 评论内容.value.trim()
  if (!正文) return
  评论提交中.value = true
  try {
    await 发表评论API(route.params.id, 正文, 父级ID)
    if (父级ID) {
      回复内容.value = ''
      回复目标.value = null
    } else {
      评论内容.value = ''
    }
    评论当前页.value = 1
    await 加载评论()
    ElMessage.success('发表成功')
  } catch (e) {
    ElMessage.error(e.message || '发表失败')
  } finally {
    评论提交中.value = false
  }
}

function 切换回复框(评论ID) {
  回复目标.value = 回复目标.value === 评论ID ? null : 评论ID
  回复内容.value = ''
}

async function 删除指定评论(评论ID) {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '确认删除', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await 删除评论API(评论ID)
    ElMessage.success('删除成功')
    await 加载评论()
  } catch {
    ElMessage.error('删除失败')
  }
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
.资源详情页 {
  max-width: 860px;
  margin: 0 auto;
}
.详情头部 {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.详情头部 h2 {
  margin: 0;
}
.描述区域 {
  margin-top: 20px;
}
.描述区域 h3 {
  margin-bottom: 8px;
}
.描述区域 p {
  color: #606266;
  line-height: 1.8;
}
.下载区域 {
  margin-top: 24px;
  text-align: center;
}
.评论区卡片 {
  margin-top: 20px;
}
.评论输入区 {
  margin-bottom: 16px;
}
.发表按钮 {
  margin-top: 10px;
}
.评论列表区 {
  min-height: 60px;
}
.暂无评论 {
  text-align: center;
  color: #909399;
  padding: 20px 0;
}
.评论项 {
  padding: 12px 0;
  border-bottom: 1px solid #ebeef5;
}
.评论头部 {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
}
.评论用户 {
  font-weight: 600;
  color: #303133;
  font-size: 14px;
}
.评论时间 {
  font-size: 12px;
  color: #909399;
}
.评论内容 {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 6px;
}
.评论操作 {
  display: flex;
  gap: 4px;
}
.回复输入区 {
  margin-top: 8px;
  display: flex;
  gap: 8px;
  align-items: flex-start;
}
.回复输入区 .el-input {
  flex: 1;
}
.回复列表 {
  margin-top: 8px;
  margin-left: 16px;
  padding-left: 12px;
  border-left: 2px solid #e4e7ed;
}
.回复项 {
  padding: 6px 0;
  font-size: 13px;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 6px;
}
.回复用户 {
  font-weight: 600;
  color: #409EFF;
}
.回复内容 {
  color: #606266;
  flex: 1;
}
.回复时间 {
  font-size: 11px;
  color: #909399;
}
.评论分页 {
  margin-top: 12px;
  display: flex;
  justify-content: center;
}
</style>
