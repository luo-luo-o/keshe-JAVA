import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { isAdmin, isLoggedIn } from '@/utils/auth'

import PortalLayout from '@/layouts/PortalLayout.vue'
import AdminLayout from '@/layouts/AdminLayout.vue'
import LoginView from '@/views/LoginView.vue'

import HomeView from '@/views/portal/HomeView.vue'
import ArticleDetail from '@/views/portal/ArticleDetail.vue'
import RiskQueryView from '@/views/portal/RiskQueryView.vue'
import DocumentLibraryView from '@/views/portal/DocumentLibraryView.vue'
import MyCommentsView from '@/views/portal/MyCommentsView.vue'

import DashboardView from '@/views/admin/DashboardView.vue'
import ArticleManage from '@/views/admin/ArticleManage.vue'
import ArticleEdit from '@/views/admin/ArticleEdit.vue'
import RiskManage from '@/views/admin/RiskManage.vue'
import CommentAudit from '@/views/admin/CommentAudit.vue'
import FileManage from '@/views/admin/FileManage.vue'
import AuditLogView from '@/views/admin/AuditLogView.vue'

const routes = [
  {
    path: '/',
    component: PortalLayout,
    children: [
      { path: '', name: 'Home', component: HomeView },
      { path: 'articles/:id', name: 'ArticleDetail', component: ArticleDetail },
      { path: 'risks', name: 'RiskQuery', component: RiskQueryView },
      { path: 'documents', name: 'DocumentLibrary', component: DocumentLibraryView },
      { path: 'my-comments', name: 'MyComments', component: MyCommentsView, meta: { requireLogin: true } }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: LoginView
  },
  {
    path: '/admin',
    component: AdminLayout,
    meta: { requireAdmin: true },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', name: 'AdminDashboard', component: DashboardView },
      { path: 'articles', name: 'AdminArticles', component: ArticleManage },
      { path: 'articles/edit/:id?', name: 'AdminArticleEdit', component: ArticleEdit },
      { path: 'risks', name: 'AdminRisks', component: RiskManage },
      { path: 'comments', name: 'AdminComments', component: CommentAudit },
      { path: 'files', name: 'AdminFiles', component: FileManage },
      { path: 'audit-logs', name: 'AdminAuditLogs', component: AuditLogView }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由前置守卫：校验普通登录态与管理员角色
router.beforeEach((to) => {
  if (to.matched.some((r) => r.meta.requireAdmin)) {
    if (!isLoggedIn()) {
      ElMessage.warning('请先登录管理员账号')
      return '/login'
    }
    if (!isAdmin()) {
      ElMessage.error('仅管理员可访问后台管理系统')
      return '/'
    }
  }
  if (to.matched.some((r) => r.meta.requireLogin) && !isLoggedIn()) {
    ElMessage.warning('请先登录后查看')
    return '/login'
  }
  return true
})

export default router
