<template>
  <div class="私信页">
    <el-row :gutter="0" class="私信容器">
      <!-- 左侧会话列表 -->
      <el-col :span="8" class="会话面板">
        <div class="面板标题">私信</div>
        <div v-loading="会话加载中" class="会话列表">
          <div
            v-for="会话 in 会话列表"
            :key="会话.对方用户ID"
            :class="['会话项', { 当前选中: 选中会话 === 会话.对方用户ID }]"
            @click="打开会话(会话)"
          >
            <div class="会话头像">
              <el-avatar :size="40" :icon="UserFilled" />
            </div>
            <div class="会话信息">
              <div class="会话头部">
                <span class="会话用户">{{ 会话.对方用户姓名 }}</span>
                <span class="会话时间">{{ 短时间(会话.最后消息时间) }}</span>
              </div>
              <div class="会话预览">
                <span class="预览内容">{{ 会话.最后一条内容 }}</span>
                <el-badge v-if="会话.未读数 > 0" :value="会话.未读数" :max="99" />
              </div>
            </div>
          </div>
          <el-empty v-if="会话列表.length === 0 && !会话加载中" description="暂无消息" :image-size="60" />
        </div>
      </el-col>

      <!-- 右侧消息区域 -->
      <el-col :span="16" class="消息面板">
        <template v-if="选中会话">
          <div class="消息头部">
            <span>{{ 当前会话用户姓名 }}</span>
          </div>
          <div class="消息列表" ref="消息列表容器" v-loading="消息加载中">
            <div v-if="消息列表.length === 0 && !消息加载中" class="空消息">暂无消息，发送第一条吧</div>
            <div
              v-for="msg in 消息列表"
              :key="msg.消息ID"
              :class="['消息项', String(msg.发送者ID) === 用户仓库.用户ID ? '消息右侧' : '消息左侧']"
            >
              <div class="消息气泡">
                <div class="消息内容">{{ msg.内容 }}</div>
                <div class="消息时间">{{ 短时间(msg.创建时间) }}</div>
              </div>
            </div>
          </div>
          <div class="消息输入区">
            <el-input
              v-model="消息内容"
              type="textarea"
              :rows="2"
              placeholder="输入消息..."
              @keyup.enter.exact="发送消息"
            />
            <el-button type="primary" @click="发送消息" :loading="发送中">发送</el-button>
          </div>
        </template>
        <template v-else>
          <div class="无选中">选择一个会话开始聊天</div>
        </template>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { UserFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { 获取会话列表, 获取会话消息, 发送私信 } from '../api/social'
import { 使用用户仓库 } from '../store/user'

const 用户仓库 = 使用用户仓库()

const 会话列表 = ref([])
const 会话加载中 = ref(false)
const 选中会话 = ref(null)
const 当前会话用户姓名 = ref('')
const 消息列表 = ref([])
const 消息加载中 = ref(false)
const 消息内容 = ref('')
const 发送中 = ref(false)
const 消息列表容器 = ref(null)

onMounted(async () => {
  await 加载会话列表()
})

async function 加载会话列表() {
  会话加载中.value = true
  try {
    const { data: 结果 } = await 获取会话列表()
    会话列表.value = 结果.data.列表 || []
  } catch { /* ignore */ } finally {
    会话加载中.value = false
  }
}

async function 打开会话(会话) {
  选中会话.value = 会话.对方用户ID
  当前会话用户姓名.value = 会话.对方用户姓名
  await 加载消息()
}

async function 加载消息() {
  if (!选中会话.value) return
  消息加载中.value = true
  try {
    const { data: 结果 } = await 获取会话消息(选中会话.value, { 页码: 1, 每页大小: 50 })
    消息列表.value = (结果.data.列表 || []).reverse()
    await nextTick()
    scrollToBottom()
  } catch { /* ignore */ } finally {
    消息加载中.value = false
  }
}

function scrollToBottom() {
  if (消息列表容器.value) {
    消息列表容器.value.scrollTop = 消息列表容器.value.scrollHeight
  }
}

async function 发送消息() {
  const 内容 = 消息内容.value.trim()
  if (!内容) return
  发送中.value = true
  try {
    await 发送私信(选中会话.value, 内容)
    消息内容.value = ''
    await 加载消息()
    await 加载会话列表()
  } catch (e) {
    ElMessage.error(e.message || '发送失败')
  } finally {
    发送中.value = false
  }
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
</script>

<style scoped>
.私信页 {
  height: calc(100vh - 116px);
}
.私信容器 {
  height: 100%;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  background: #fff;
}
.会话面板 {
  border-right: 1px solid #e4e7ed;
  height: 100%;
  display: flex;
  flex-direction: column;
}
.面板标题 {
  padding: 16px;
  font-size: 16px;
  font-weight: 600;
  border-bottom: 1px solid #ebeef5;
}
.会话列表 {
  flex: 1;
  overflow-y: auto;
}
.会话项 {
  display: flex;
  padding: 12px 16px;
  gap: 12px;
  cursor: pointer;
  border-bottom: 1px solid #f5f7fa;
}
.会话项:hover { background: #f5f7fa; }
.当前选中 { background: #ecf5ff; }
.会话信息 { flex: 1; min-width: 0; }
.会话头部 {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4px;
}
.会话用户 { font-weight: 600; font-size: 14px; }
.会话时间 { font-size: 11px; color: #909399; }
.会话预览 {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.预览内容 {
  font-size: 12px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
}
.消息面板 {
  height: 100%;
  display: flex;
  flex-direction: column;
}
.消息头部 {
  padding: 16px;
  font-size: 15px;
  font-weight: 600;
  border-bottom: 1px solid #ebeef5;
}
.消息列表 {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  background: #f5f7fa;
}
.空消息, .无选中 {
  text-align: center;
  color: #909399;
  padding: 60px 0;
  font-size: 14px;
}
.消息项 {
  margin-bottom: 12px;
  display: flex;
}
.消息左侧 { justify-content: flex-start; }
.消息右侧 { justify-content: flex-end; }
.消息气泡 {
  max-width: 70%;
  padding: 10px 14px;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 1px 3px rgba(0,0,0,0.08);
}
.消息右侧 .消息气泡 { background: #409EFF; color: #fff; }
.消息内容 { font-size: 14px; line-height: 1.5; }
.消息时间 { font-size: 11px; color: #909399; margin-top: 4px; }
.消息右侧 .消息时间 { color: rgba(255,255,255,0.7); }
.消息输入区 {
  padding: 12px 16px;
  border-top: 1px solid #ebeef5;
  display: flex;
  gap: 10px;
  align-items: flex-end;
}
.消息输入区 .el-textarea { flex: 1; }
</style>
