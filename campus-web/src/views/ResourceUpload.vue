<template>
  <div class="资源上传页">
    <el-card>
      <template #header>
        <div class="卡片头部">
          <h2>上传资源</h2>
          <el-button v-if="可管理分类" type="warning" size="small" @click="打开分类管理">管理分类</el-button>
        </div>
      </template>
      <el-form :model="表单" :rules="规则" ref="表单引用" label-width="100px">
        <el-form-item label="选择文件" prop="文件">
          <el-upload
            ref="上传引用"
            :auto-upload="false"
            :on-change="文件变更"
            :on-remove="文件移除"
            :limit="1"
            accept=".pdf,.doc,.docx,.ppt,.pptx,.xls,.xlsx,.txt,.zip,.rar,.jpg,.jpeg,.png,.gif"
            drag
          >
            <el-icon :size="40"><UploadFilled /></el-icon>
            <div>将文件拖拽到此处，或<em>点击上传</em></div>
            <template #tip>
              <div class="上传提示">支持 PDF、Office、压缩包、图片等格式，单个文件不超过 50MB</div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="资源标题" prop="标题">
          <el-input v-model="表单.标题" placeholder="请输入资源标题" maxlength="128" />
        </el-form-item>
        <el-form-item label="所属分类" prop="分类ID">
          <div style="display: flex; gap: 8px; width: 100%;">
            <el-tree-select
              v-model="表单.分类ID"
              :data="分类树"
              check-strictly
              node-key="id"
              :props="{ label: '名称', value: 'id', children: '子分类' }"
              placeholder="请选择分类"
              style="flex: 1"
            />
          </div>
        </el-form-item>
        <el-form-item label="资源描述" prop="描述">
          <el-input v-model="表单.描述" type="textarea" :rows="4" placeholder="请输入资源描述" maxlength="1024" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="提交上传" :loading="上传中">上传</el-button>
          <el-button @click="$router.push('/资源/浏览')">取消</el-button>
        </el-form-item>
      </el-form>
      <el-progress v-if="上传中" :percentage="上传进度" :stroke-width="20" />
    </el-card>

    <!-- 分类管理对话框 -->
    <el-dialog v-model="分类对话框可见" title="分类管理" width="600px" destroy-on-close>
      <div style="margin-bottom: 12px;">
        <el-button type="primary" size="small" @click="打开新建对话框">新建一级分类</el-button>
      </div>
      <el-table :data="所有分类列表" border size="small" max-height="400">
        <el-table-column prop="名称" label="分类名称" />
        <el-table-column prop="父级ID" label="父级ID" width="80" />
        <el-table-column prop="排序序号" label="排序" width="60" />
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="打开编辑对话框(row)">编辑</el-button>
            <el-button type="primary" size="small" link @click="新建子分类(row)">添加子分类</el-button>
            <el-button type="danger" size="small" link @click="处理删除(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 新建/编辑分类对话框 -->
    <el-dialog v-model="编辑对话框可见" :title="编辑模式 === '新建' ? '新建分类' : '编辑分类'" width="480px" destroy-on-close>
      <el-form :model="编辑表单" label-width="90px">
        <el-form-item label="分类名称">
          <el-input v-model="编辑表单.名称" placeholder="请输入分类名称" maxlength="32" />
        </el-form-item>
        <el-form-item label="父级分类">
          <el-tree-select
            v-model="编辑表单.父级ID"
            :data="分类树"
            check-strictly
            node-key="id"
            :props="{ label: '名称', value: 'id', children: '子分类' }"
            placeholder="留空则为一级分类"
            clearable
          />
        </el-form-item>
        <el-form-item label="排序序号">
          <el-input-number v-model="编辑表单.排序序号" :min="0" :max="999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="编辑对话框可见 = false">取消</el-button>
        <el-button type="primary" @click="提交分类">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'
import { 上传资源, 获取分类树, 获取所有分类, 创建分类, 更新分类, 删除分类 } from '../api/resource'
import { 使用用户仓库 } from '../store/user'

const router = useRouter()
const 用户仓库 = 使用用户仓库()
const 表单引用 = ref(null)
const 上传引用 = ref(null)
const 上传中 = ref(false)
const 上传进度 = ref(0)
const 分类树 = ref([])
const 所有分类列表 = ref([])
const 选中文件 = ref(null)

const 分类对话框可见 = ref(false)
const 编辑对话框可见 = ref(false)
const 编辑模式 = ref('新建') // '新建' | '编辑'
const 编辑目标ID = ref(null)

const 可管理分类 = computed(() => {
  return 用户仓库.角色 === '管理员' || 用户仓库.角色 === '教师'
})

const 表单 = reactive({
  文件: null,
  标题: '',
  分类ID: null,
  描述: ''
})

const 编辑表单 = reactive({
  名称: '',
  父级ID: null,
  排序序号: 0
})

const 规则 = {
  文件: [{ required: true, message: '请选择文件', trigger: 'change' }],
  标题: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  分类ID: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

onMounted(async () => {
  await 加载分类数据()
})

async function 加载分类数据() {
  try {
    const { data: 树数据 } = await 获取分类树()
    分类树.value = 树数据.data || []
    const { data: 列表数据 } = await 获取所有分类()
    所有分类列表.value = 列表数据.data || []
  } catch {
    ElMessage.error('加载分类失败')
  }
}

function 文件变更(file) {
  选中文件.value = file.raw
  表单.文件 = file.raw
}

function 文件移除() {
  选中文件.value = null
  表单.文件 = null
}

async function 提交上传() {
  if (!表单引用.value) return
  try { await 表单引用.value.validate() } catch { return }

  if (!选中文件.value) {
    ElMessage.warning('请先选择文件')
    return
  }

  const 允许的类型 = ['pdf','doc','docx','ppt','pptx','xls','xlsx','txt','zip','rar','jpg','jpeg','png','gif']
  const 扩展名 = 选中文件.value.name.split('.').pop().toLowerCase()
  if (!允许的类型.includes(扩展名)) {
    ElMessage.error('不支持的文件类型')
    return
  }

  if (选中文件.value.size > 50 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过 50MB')
    return
  }

  上传中.value = true
  try {
    const { data: 结果 } = await 上传资源(选中文件.value, 表单.标题, 表单.分类ID, 表单.描述 || undefined)
    ElMessage.success('上传成功')
    router.push(`/资源/${结果.data.资源ID}`)
  } catch {
    ElMessage.error('上传失败')
  } finally {
    上传中.value = false
  }
}

// ========== 分类管理 ==========

function 打开分类管理() {
  // 先刷数据
  加载分类数据()
  分类对话框可见.value = true
}

function 打开新建对话框() {
  编辑模式.value = '新建'
  编辑目标ID.value = null
  编辑表单.名称 = ''
  编辑表单.父级ID = null
  编辑表单.排序序号 = 0
  编辑对话框可见.value = true
}

function 新建子分类(父行) {
  编辑模式.value = '新建'
  编辑目标ID.value = null
  编辑表单.名称 = ''
  编辑表单.父级ID = 父行.id
  编辑表单.排序序号 = 0
  编辑对话框可见.value = true
}

function 打开编辑对话框(行) {
  编辑模式.value = '编辑'
  编辑目标ID.value = 行.id
  编辑表单.名称 = 行.名称
  编辑表单.父级ID = 行.父级ID
  编辑表单.排序序号 = 行.排序序号
  编辑对话框可见.value = true
}

async function 提交分类() {
  if (!编辑表单.名称.trim()) {
    ElMessage.warning('请输入分类名称')
    return
  }
  try {
    if (编辑模式.value === '新建') {
      await 创建分类({
        名称: 编辑表单.名称.trim(),
        父级ID: 编辑表单.父级ID,
        排序序号: 编辑表单.排序序号
      })
      ElMessage.success('分类已创建')
    } else {
      await 更新分类(编辑目标ID.value, {
        名称: 编辑表单.名称.trim(),
        父级ID: 编辑表单.父级ID,
        排序序号: 编辑表单.排序序号
      })
      ElMessage.success('分类已更新')
    }
    编辑对话框可见.value = false
    await 加载分类数据()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

async function 处理删除(行) {
  try {
    await ElMessageBox.confirm(`确定删除分类「${行.名称}」吗？`, '删除确认', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    await 删除分类(行.id)
    ElMessage.success('已删除')
    await 加载分类数据()
  } catch {
    // 取消或失败
  }
}
</script>

<style scoped>
.资源上传页 {
  max-width: 720px;
  margin: 0 auto;
}
.卡片头部 {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.卡片头部 h2 {
  margin: 0;
}
.上传提示 {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}
</style>
