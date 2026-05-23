<template>
  <div class="登录页面">
    <div class="登录卡片">
      <div class="标题区域">
        <h1>校内资源分享平台</h1>
        <p>请使用校内统一身份认证登录</p>
      </div>
      <el-form
        ref="登录表单"
        :model="登录数据"
        :rules="验证规则"
        label-width="0"
        size="large"
        @keyup.enter="处理登录"
      >
        <el-form-item prop="账号">
          <el-input
            v-model="登录数据.账号"
            placeholder="请输入学号或工号"
            :prefix-icon="User"
            clearable
          />
        </el-form-item>
        <el-form-item prop="密码">
          <el-input
            v-model="登录数据.密码"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            show-password
            clearable
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            :loading="登录中"
            class="登录按钮"
            @click="处理登录"
          >
            {{ 登录中 ? '登录中...' : '登 录' }}
          </el-button>
        </el-form-item>
      </el-form>
      <div class="底部提示">
        <span>测试账号：2023001 ~ 2023020（学生）/ T001 ~ T005（教师）/ admin（管理员）</span>
        <br />
        <span>初始密码：123456</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { 登录 } from '../api/user'
import { 使用用户仓库 } from '../store/user'

const router = useRouter()
const 用户仓库 = 使用用户仓库()
const 登录表单 = ref(null)
const 登录中 = ref(false)

const 登录数据 = reactive({
  账号: '',
  密码: ''
})

const 验证规则 = {
  账号: [{ required: true, message: '请输入学号或工号', trigger: 'blur' }],
  密码: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function 处理登录() {
  const 有效 = await 登录表单.value.validate().catch(() => false)
  if (!有效) return

  登录中.value = true
  try {
    const 响应 = await 登录(登录数据.账号, 登录数据.密码)
    用户仓库.设置用户信息({
      用户ID: 响应.data.用户ID,
      用户姓名: 响应.data.用户姓名,
      角色: 响应.data.角色,
      访问令牌: 响应.data.访问令牌,
      刷新令牌: 响应.data.刷新令牌
    })
    router.push('/首页')
  } catch {
    // 错误提示已在拦截器中处理
  } finally {
    登录中.value = false
  }
}
</script>

<style scoped>
.登录页面 {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1a73e8 0%, #6c63ff 100%);
}
.登录卡片 {
  width: 420px;
  padding: 40px 36px;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 8px 40px rgba(0, 0, 0, 0.15);
}
.标题区域 {
  text-align: center;
  margin-bottom: 32px;
}
.标题区域 h1 {
  margin: 0 0 8px;
  font-size: 24px;
  color: #303133;
  letter-spacing: 2px;
}
.标题区域 p {
  margin: 0;
  font-size: 14px;
  color: #909399;
}
.登录按钮 {
  width: 100%;
}
.底部提示 {
  text-align: center;
  margin-top: 16px;
  font-size: 12px;
  color: #c0c4cc;
  line-height: 1.8;
}
</style>
