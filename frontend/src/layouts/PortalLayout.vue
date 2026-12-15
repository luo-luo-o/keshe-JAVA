<template>
  <div class="portal-layout">
    <el-header class="portal-header">
      <div class="header-inner">
        <div class="brand" @click="$router.push('/')">
          <el-icon size="22"><Lock /></el-icon>
          <span>AI 安全知识库与风险查询平台</span>
        </div>

        <el-menu
          mode="horizontal"
          :default-active="activeMenu"
          :ellipsis="false"
          router
          class="nav-menu"
        >
          <el-menu-item index="/">知识库首页</el-menu-item>
          <el-menu-item index="/risks">风险查询</el-menu-item>
          <el-menu-item index="/documents">安全文档</el-menu-item>
          <el-menu-item v-if="authState.token" index="/my-comments">我的评论</el-menu-item>
        </el-menu>

        <div class="user-actions">
          <template v-if="authState.token">
            <span class="welcome-text">
              {{ authState.userInfo?.nickname }}
              <el-tag v-if="isAdmin()" size="small" type="danger" style="margin-left: 4px">管理员</el-tag>
            </span>
            <el-button v-if="isAdmin()" type="primary" size="small" @click="$router.push('/admin/dashboard')">
              进入后台
            </el-button>
            <el-button size="small" @click="handleLogout">退出</el-button>
          </template>
          <template v-else>
            <el-button type="primary" size="small" @click="$router.push('/login')">登录 / 注册</el-button>
          </template>
        </div>
      </div>
    </el-header>

    <main class="portal-main">
      <router-view />
    </main>

    <footer class="portal-footer">
      人工智能安全知识库与风险查询平台 · 课程设计演示系统
    </footer>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authState, clearAuth, isAdmin } from '@/utils/auth'

const route = useRoute()
const router = useRouter()

const activeMenu = computed(() => {
  if (route.path.startsWith('/articles')) return '/'
  return route.path
})

function handleLogout() {
  clearAuth()
  ElMessage.success('已退出登录')
  router.push('/')
}
</script>

<style scoped>
.portal-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}
.portal-header {
  background: #ffffff;
  border-bottom: 1px solid #e4e7ed;
  height: 60px;
  padding: 0;
  position: sticky;
  top: 0;
  z-index: 100;
}
.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}
.brand {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 17px;
  font-weight: 700;
  color: #1f2d3d;
  cursor: pointer;
  white-space: nowrap;
}
.nav-menu {
  flex: 1;
  border-bottom: none;
}
.user-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  white-space: nowrap;
}
.welcome-text {
  font-size: 14px;
  color: #606266;
}
.portal-main {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 20px auto;
  padding: 0 20px;
}
.portal-footer {
  text-align: center;
  padding: 18px 0;
  font-size: 13px;
  color: #909399;
  border-top: 1px solid #ebeef5;
  background: #fff;
}
</style>
