<template>
  <div v-loading="loading">
    <el-page-header content="知识文章详情" @back="$router.back()" style="margin-bottom: 16px" />

    <el-card v-if="article" shadow="never" class="detail-card">
      <h1 class="detail-title">{{ article.title }}</h1>
      <div class="detail-meta">
        <el-tag size="small" type="primary">{{ article.categoryName }}</el-tag>
        <span>作者：{{ article.authorName }}</span>
        <span>浏览量：{{ article.viewCount }}</span>
        <span>发布时间：{{ article.createTime }}</span>
      </div>

      <div v-if="article.tags?.length" class="tag-row">
        <el-tag v-for="t in article.tags" :key="t.id" size="small" type="info" effect="plain">
          # {{ t.name }}
        </el-tag>
      </div>

      <el-alert v-if="article.summary" :title="article.summary" type="info" :closable="false" style="margin: 14px 0" />

      <div class="article-content">{{ article.content }}</div>
    </el-card>

    <!-- 关联风险卡片 -->
    <el-card v-if="article?.riskCards?.length" shadow="never" class="section-card">
      <template #header><b>关联安全风险卡片（{{ article.riskCards.length }}）</b></template>
      <RiskCard v-for="r in article.riskCards" :key="r.id" :risk="r" :show-article-link="false" />
    </el-card>

    <!-- 关联附件 -->
    <el-card v-if="article?.attachments?.length" shadow="never" class="section-card">
      <template #header><b>关联安全文档与附件（{{ article.attachments.length }}）</b></template>
      <AttachmentList :files="article.attachments" />
    </el-card>

    <!-- 评论区 -->
    <el-card shadow="never" class="section-card">
      <template #header><b>读者交流与评论（{{ comments.length }}）</b></template>

      <div v-if="authState.token" class="comment-editor">
        <el-input
          v-model="commentContent"
          type="textarea"
          :rows="3"
          maxlength="800"
          show-word-limit
          placeholder="请输入您的技术交流或防护经验（提交后经管理员审核通过即展示）"
        />
        <div style="margin-top: 10px; text-align: right">
          <el-button type="primary" :loading="submitting" @click="submitComment">提交评论</el-button>
        </div>
      </div>
      <el-alert v-else title="请登录后发表评论" type="warning" :closable="false" style="margin-bottom: 14px">
        <template #default>
          <el-link type="primary" @click="$router.push('/login')">去登录</el-link>
        </template>
      </el-alert>

      <el-empty v-if="comments.length === 0" description="暂无审核通过的评论" />
      <div v-for="c in comments" :key="c.id" class="comment-item">
        <div class="comment-head">
          <b>{{ c.userNickname }}</b>
          <span class="comment-time">{{ c.createTime }}</span>
        </div>
        <div class="comment-body">{{ c.content }}</div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { authState } from '@/utils/auth'
import RiskCard from '@/components/RiskCard.vue'
import AttachmentList from '@/components/AttachmentList.vue'

const route = useRoute()
const loading = ref(false)
const submitting = ref(false)
const article = ref(null)
const comments = ref([])
const commentContent = ref('')

async function loadData() {
  loading.value = true
  try {
    const id = route.params.id
    const [detail, commentList] = await Promise.all([
      request.get(`/v1/articles/${id}`),
      request.get(`/v1/articles/${id}/comments`)
    ])
    article.value = detail
    comments.value = commentList || []
  } finally {
    loading.value = false
  }
}

async function submitComment() {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  submitting.value = true
  try {
    await request.post('/v1/comments', {
      articleId: Number(route.params.id),
      content: commentContent.value.trim()
    })
    ElMessage.success('评论已提交，等待管理员审核后展示')
    commentContent.value = ''
  } finally {
    submitting.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.detail-card,
.section-card {
  margin-bottom: 18px;
}
.detail-title {
  margin: 0 0 12px;
  font-size: 24px;
  color: #1f2d3d;
}
.detail-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: 13px;
  color: #909399;
  flex-wrap: wrap;
}
.tag-row {
  margin-top: 10px;
  display: flex;
  gap: 8px;
}
.article-content {
  margin-top: 18px;
  line-height: 1.85;
  font-size: 15px;
  color: #303133;
  white-space: pre-wrap;
  word-break: break-word;
}
.comment-editor {
  margin-bottom: 18px;
}
.comment-item {
  padding: 12px 0;
  border-bottom: 1px solid #ebeef5;
}
.comment-head {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
  font-size: 14px;
}
.comment-time {
  color: #909399;
  font-size: 12px;
}
.comment-body {
  font-size: 14px;
  line-height: 1.6;
  color: #303133;
}
</style>
