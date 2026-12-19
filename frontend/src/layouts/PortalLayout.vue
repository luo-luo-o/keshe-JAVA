<template>
  <div class="portal-layout">
    <el-header class="portal-header">
      <div class="header-inner">
        <router-link class="brand" to="/">
          <img width="34" height="34" src="/icon.png" alt="" />
          <span>AI 安全知识库</span>
        </router-link>

        <el-menu
          mode="horizontal"
          :default-active="activeMenu"
          :ellipsis="false"
          router
          class="nav-menu"
        >
          <el-menu-item index="/">知识文章</el-menu-item>
          <el-menu-item index="/risks">风险查询</el-menu-item>
          <el-menu-item v-if="authState.token" index="/submit">投稿</el-menu-item>
        </el-menu>

        <form class="search" role="search" @submit.prevent="search">
          <el-input v-model="keyword" clearable placeholder="搜索标题或摘要" aria-label="搜索文章" @clear="search" />
          <el-button type="primary" native-type="submit" aria-label="搜索"><el-icon><Search /></el-icon></el-button>
        </form>
        <div class="user-actions">
          <template v-if="authState.token">
            <router-link class="profile" :to="'/users/' + authState.userInfo.id">
              <el-icon><User /></el-icon> 个人主页
            </router-link>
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
      <router-view v-slot="{ Component }">
        <keep-alive include="HomeView,RiskQueryView">
          <component :is="Component" :key="route.path" />
        </keep-alive>
      </router-view>
      <el-backtop :right="20" :bottom="24" />
    </main>

    <footer class="portal-footer">
      人工智能安全知识库与风险查询平台 · 课程设计演示系统
    </footer>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authState, clearAuth, isAdmin } from '@/utils/auth'

const route = useRoute()
const router = useRouter()

const keyword = ref('')
watch(() => route.fullPath, () => {
  if (route.name === 'Home') keyword.value = route.query.q || ''
}, { immediate: true })

function search() {
  router.push({ path: '/', query: { q: keyword.value.trim() || undefined } })
  window.scrollTo(0, 0)
}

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
  flex: none;
  border-bottom: none;
}
.user-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  white-space: nowrap;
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
.brand { text-decoration: none; }
.user-actions .el-button { margin: 0; height: 34px; font-size: 14px; }
.nav-menu { min-width: 0; }
@media (max-width: 860px) {
  .portal-header { height: auto; }
  .header-inner { flex-wrap: wrap; gap: 4px; padding: 10px 12px 0; }
  .nav-menu { order: 3; flex: 1 0 100%; height: 44px; justify-content: space-around; }
  .nav-menu .el-menu-item { padding: 0 4px; font-size: 14px; }
  .portal-main { padding: 0 12px; margin: 12px auto; }
  .brand { font-size: 15px; gap: 5px; }
  .user-actions { gap: 4px; }
}
.search { display: flex; flex: 1; max-width: 340px; gap: 5px; }
.search .el-button { padding: 0 12px; }
.profile { display: inline-flex; align-items: center; gap: 4px; color: #245edb; text-decoration: none; font-size: 14px; }
@media (max-width: 960px) {
  .portal-header { height: auto; }
  .header-inner { flex-wrap: wrap; gap: 6px; padding: 8px 12px; }
  .nav-menu { order: 3; flex: 0 0 auto; height: 40px; }
  .nav-menu .el-menu-item { padding: 0 6px; }
  .search { order: 4; max-width: none; min-width: 160px; }
  .profile .el-icon { display: none; }
}
@media (max-width: 540px) {
  .search { flex-basis: 100%; }
  .nav-menu { flex: 1 0 100%; }
  .user-actions .el-button { font-size: 12px; padding: 0 6px; }
}
</style>
