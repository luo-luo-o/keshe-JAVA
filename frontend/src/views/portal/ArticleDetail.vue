<template>
  <div class="reading" v-loading="loading">
    <el-page-header content="知识文章详情" @back="goBack" style="margin-bottom: 16px" />

    <el-card v-if="article" shadow="never" class="detail-card">
      <el-alert v-if="preview" :closable="false" :title="'文章预览 · ' + ['草稿','已发布','待审核','已驳回'][article.status]" />
      <div v-if="route.name === 'Review' && article.status === 2" style="margin:16px 0">
        <el-button type="primary" @click="review(true)">通过并发布</el-button>
        <el-button @click="review(false)">驳回投稿</el-button>
      </div>
      <h1 id="article-title" class="detail-title">{{ article.title }}</h1>
      <div class="detail-meta">
        <el-tag size="small" type="primary">{{ article.categoryName }}</el-tag>
        <router-link :to="'/users/' + article.authorId">{{ article.authorName }}</router-link>
        <span>浏览量：{{ article.viewCount }}</span>
        <span>创建时间：{{ article.createTime?.replace('T', ' ').slice(0, 16) }}</span>
      </div>

      <div v-if="article.tags?.length" class="tag-row">
        <el-tag v-for="t in article.tags" :key="t.id" size="small" type="info" effect="plain">
          # {{ t.name }}
        </el-tag>
      </div>

      <el-alert v-if="article.summary" :title="article.summary" type="info" :closable="false" style="margin: 14px 0" />

      <div class="article-content">{{ article.content }}</div>
      <div v-if="!preview" style="text-align:center;margin-top:24px">
        <el-button round :type="likes.mine ? 'primary' : 'default'" :loading="savingLike" @click="toggleLike">
          {{ likes.mine ? '已点赞' : '点赞' }} · {{ likes.total }}
        </el-button>
      </div>
    </el-card>

    <el-empty v-if="!loading && !article" description="文章不存在或暂不可见" />
    <!-- 关联风险卡片 -->
    <el-card v-if="article?.riskCards?.length" shadow="never" class="section-card">
      <template #header><b>关联安全风险卡片（{{ article.riskCards.length }}）</b></template>
      <RiskCard v-for="r in article.riskCards" :key="r.id" :risk="r" />
    </el-card>

    <!-- 关联附件 -->
    <el-card v-if="article?.attachments?.length" shadow="never" class="section-card">
      <template #header><b>关联安全文档与附件（{{ article.attachments.length }}）</b></template>
      <AttachmentList :files="article.attachments" />
    </el-card>

    <!-- 评论区 -->
    <el-card v-if="!preview && article" shadow="never" class="section-card">
      <template #header><b>读者交流与评论（{{ comments.length }}）</b></template>

      <div v-if="authState.token" class="comment-editor">
        <el-input
          v-model="commentContent"
          type="textarea"
          :rows="3"
          maxlength="800"
          show-word-limit
          placeholder="请输入您的技术交流或防护经验"
        />
        <div style="margin-top: 10px; text-align: right">
          <el-button type="primary" :loading="submitting" @click="submitComment">提交评论</el-button>
        </div>
      </div>
      <el-alert v-else title="请登录后发表评论" type="warning" :closable="false" style="margin-bottom: 14px">
        <template #default>
          <el-link type="primary" @click="$router.push({ path: '/login', query: { article: route.params.id } })">去登录</el-link>
        </template>
      </el-alert>

      <el-empty v-if="comments.length === 0" description="暂无评论" />
      <div v-for="c in comments" :key="c.id" class="comment-item">
        <div class="comment-head">
          <router-link :to="'/users/' + c.userId">{{ c.userNickname }}</router-link>
          <span class="comment-time">{{ c.createTime?.replace('T', ' ').slice(0, 16) }}</span>
        </div>
        <div class="comment-body">{{ c.content }}</div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { authState } from '@/utils/auth'
import RiskCard from '@/components/RiskCard.vue'
import AttachmentList from '@/components/AttachmentList.vue'

const route = useRoute()
const router = useRouter()

function goBack() {
  if (window.history.state?.back) router.back()
  else router.replace('/')
}
const preview = route.name !== 'ArticleDetail'
const likes = ref({ mine: 0, total: 0 })
const savingLike = ref(false)

async function review(approve) {
  const action = approve ? '通过并发布' : '驳回'
  const ok = await ElMessageBox.confirm('确认' + action + '这篇投稿？', '审核投稿').catch(() => false)
  if (!ok) return
  await request.put('/v1/admin/articles/' + route.params.id + '/review', null, { params: { approve } })
  ElMessage.success('已' + action)
  goBack()
}

async function toggleLike() {
  if (!authState.token) return router.push({ path: '/login', query: { article: route.params.id } })
  savingLike.value = true
  try {
    likes.value = await request.put('/v1/me/likes/' + route.params.id, null, { params: { liked: !likes.value.mine } })
  } finally {
    savingLike.value = false
  }
}

const loading = ref(false)
const submitting = ref(false)
const article = ref(null)
const comments = ref([])
const commentContent = ref('')

async function loadData() {
  loading.value = true
  try {
    const id = route.params.id
    if (preview) {
      const base = route.name === 'Review' ? 'admin' : 'me'
      article.value = await request.get('/v1/' + base + '/articles/' + id)
      return
    }
    const [detail, commentList, counts] = await Promise.all([
      request.get(`/v1/articles/${id}`),
      request.get(`/v1/articles/${id}/comments`),
      request.get(`/v1/articles/${id}/likes`)
    ])
    article.value = detail
    likes.value = counts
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
    ElMessage.success('评论已发布')
    commentContent.value = ''
    comments.value = await request.get('/v1/articles/' + route.params.id + '/comments')
  } finally {
    submitting.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.reading { max-width: 900px; margin: auto; overflow-wrap: anywhere; }
.detail-card { --el-card-padding: clamp(16px, 4vw, 44px); }
.tag-row { flex-wrap: wrap; }
.detail-card,
.section-card {
  margin-bottom: 18px;
}
a { text-decoration: none; color: #245edb; }
.detail-title { scroll-margin-top: 165px;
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
  line-height: 2;
  font-size: 16px;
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
