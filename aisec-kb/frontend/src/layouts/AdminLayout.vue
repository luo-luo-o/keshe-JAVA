<template>
  <el-container class="admin-layout">
    <el-aside width="220px" class="admin-aside">
      <div class="aside-logo" @click="$router.push('/admin/dashboard')">
        AI 安全知识库后台
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#1f2d3d"
        text-color="#bfcbd9"
        active-text-color="#409eff"
        class="aside-menu"
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据概览</span>
        </el-menu-item>
        <el-menu-item index="/admin/articles">
          <el-icon><Document /></el-icon>
          <span>文章管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/risks">
          <el-icon><Warning /></el-icon>
          <span>风险卡片管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/comments">
          <el-icon><ChatDotRound /></el-icon>
          <span>评论审核</span>
        </el-menu-item>
        <el-menu-item index="/admin/files">
          <el-icon><FolderOpened /></el-icon>
          <span>附件管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/audit-logs">
          <el-icon><List /></el-icon>
          <span>操作审计日志</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="admin-header">
        <div class="header-left">管理员控制台</div>
        <div class="header-right">
          <span>当前管理员：{{ authState.userInfo?.nickname }}</span>
          <el-button size="small" @click="$router.push('/')">返回前台</el-button>
          <el-button size="small" type="danger" plain @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>

      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authState, clearAuth } from '@/utils/auth'

const route = useRoute()
const router = useRouter()

const activeMenu = computed(() => {
  if (route.path.startsWith('/admin/articles')) return '/admin/articles'
  return route.path
})

function handleLogout() {
  clearAuth()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.admin-layout {
  min-height: 100vh;
}
.admin-aside {
  background-color: #1f2d3d;
  color: #fff;
}
.aside-logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  font-size: 16px;
  font-weight: 700;
  border-bottom: 1px solid #2d3d4f;
  cursor: pointer;
}
.aside-menu {
  border-right: none;
}
.admin-header {
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.header-left {
  font-weight: 600;
  font-size: 15px;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
}
.admin-main {
  background: #f5f7fa;
  padding: 20px;
}
</style>
