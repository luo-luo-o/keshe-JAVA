<template>
  <div class="login-page">
    <el-card class="login-card" shadow="always">
      <div class="title"><img src="/icon.png" width="52" alt="" /><br />人工智能安全知识库与风险查询平台</div>

      <el-tabs v-model="activeTab" stretch>
        <el-tab-pane label="账号登录" name="login">
          <el-form :model="loginForm" label-position="top" @submit.prevent="handleLogin">
            <el-form-item label="用户名">
              <el-input v-model="loginForm.username" placeholder="请输入用户名（如 admin 或 user）" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="loginForm.password" type="password" show-password placeholder="请输入密码" />
            </el-form-item>
            <el-button type="primary" style="width: 100%" :loading="loading" native-type="submit">
              登 录
            </el-button>
          </el-form>
          <div class="demo-tips">
            演示账号：管理员 <b>admin / admin123</b>，普通用户 <b>user / user123</b>
          </div>
        </el-tab-pane>

        <el-tab-pane label="普通用户注册" name="register">
          <el-form :model="registerForm" label-position="top" @submit.prevent="handleRegister">
            <el-form-item label="用户名">
              <el-input v-model="registerForm.username" placeholder="3~30位字符" />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="registerForm.nickname" placeholder="请输入显示昵称" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="registerForm.password" type="password" show-password placeholder="至少6位密码" />
            </el-form-item>
            <el-button type="success" style="width: 100%" :loading="loading" native-type="submit">
              注 册
            </el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>

      <div class="back-home">
        <el-link type="info" @click="$router.push('/')">返回知识库首页</el-link>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { setAuth } from '@/utils/auth'

const router = useRouter()
const route = useRoute()
const activeTab = ref('login')
const loading = ref(false)

const loginForm = reactive({ username: '', password: '' })
const registerForm = reactive({ username: '', nickname: '', password: '' })

async function handleLogin() {
  if (!loginForm.username || !loginForm.password) {
    ElMessage.warning('请填写用户名和密码')
    return
  }
  loading.value = true
  try {
    const data = await request.post('/v1/auth/login', loginForm)
    setAuth(data.token, data.user)
    ElMessage.success('登录成功')
    const article = route.query.article
    if (typeof article === 'string' && /^\d+$/.test(article)) {
      const path = '/articles/' + article
      if (window.history.state?.back === path) router.back()
      else router.replace(path)
    } else {
      router.replace(data.user.role === 'ADMIN' ? '/admin/dashboard' : '/')
    }
  } finally {
    loading.value = false
  }
}

async function handleRegister() {
  if (!registerForm.username || !registerForm.nickname || !registerForm.password) {
    ElMessage.warning('请完整填写注册信息')
    return
  }
  loading.value = true
  try {
    await request.post('/v1/auth/register', registerForm)
    ElMessage.success('注册成功，请登录')
    loginForm.username = registerForm.username
    loginForm.password = ''
    activeTab.value = 'login'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #1f2d3d 0%, #324a67 100%);
  padding: 20px;
}
.login-card {
  width: min(420px, 94vw);
}
.title {
  text-align: center;
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 18px;
  color: #1f2d3d;
}
.demo-tips {
  margin-top: 14px;
  font-size: 12px;
  color: #606266;
  background: #f4f4f5;
  padding: 8px 10px;
  border-radius: 4px;
  line-height: 1.6;
}
.back-home {
  text-align: center;
  margin-top: 16px;
}
</style>
