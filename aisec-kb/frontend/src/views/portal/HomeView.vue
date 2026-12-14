<template>
  <div>
    <!-- 搜索与筛选区 -->
    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" :model="query" @submit.prevent="handleSearch">
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="搜索标题或摘要，如 提示注入 / 对抗补丁 / 国密"
            clearable
            style="width: 300px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="安全分类">
          <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 180px">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="安全标签">
          <el-select
            v-model="query.tagIds"
            multiple
            collapse-tags
            placeholder="可多选标签"
            clearable
            style="width: 240px"
          >
            <el-option v-for="t in tags" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">检索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 分类快捷卡片 -->
    <div class="category-bar">
      <el-check-tag :checked="!query.categoryId" @change="selectCategory(null)">全部</el-check-tag>
      <el-check-tag
        v-for="c in categories"
        :key="c.id"
        :checked="query.categoryId === c.id"
        @change="selectCategory(c.id)"
      >
        {{ c.name }}
      </el-check-tag>
    </div>

    <!-- 文章列表 -->
    <div v-loading="loading">
      <el-empty v-if="!loading && articles.length === 0" description="暂无匹配的安全知识文章" />

      <el-card
        v-for="item in articles"
        :key="item.id"
        shadow="hover"
        class="article-card"
        @click="$router.push(`/articles/${item.id}`)"
      >
        <div class="article-header">
          <span class="article-title">{{ item.title }}</span>
          <el-tag size="small" type="primary">{{ item.categoryName }}</el-tag>
        </div>
        <p class="article-summary">{{ item.summary || '暂无摘要' }}</p>
        <div class="article-footer">
          <div class="tag-list">
            <el-tag v-for="t in item.tags || []" :key="t.id" size="small" type="info" effect="plain">
              # {{ t.name }}
            </el-tag>
          </div>
          <div class="meta-info">
            <span>作者：{{ item.authorName }}</span>
            <span>浏览：{{ item.viewCount }}</span>
            <span>发布于：{{ item.createTime }}</span>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 分页 -->
    <div class="pager">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadArticles"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import request from '@/utils/request'

const loading = ref(false)
const categories = ref([])
const tags = ref([])
const articles = ref([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 8,
  keyword: '',
  categoryId: null,
  tagIds: []
})

async function loadMeta() {
  const [catList, tagList] = await Promise.all([
    request.get('/v1/categories'),
    request.get('/v1/tags')
  ])
  categories.value = catList || []
  tags.value = tagList || []
}

async function loadArticles() {
  loading.value = true
  try {
    const params = {
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      keyword: query.keyword || undefined,
      categoryId: query.categoryId || undefined,
      tagIds: query.tagIds.length ? query.tagIds.join(',') : undefined
    }
    const data = await request.get('/v1/articles', { params })
    articles.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.pageNum = 1
  loadArticles()
}

function handleReset() {
  query.keyword = ''
  query.categoryId = null
  query.tagIds = []
  query.pageNum = 1
  loadArticles()
}

function selectCategory(id) {
  query.categoryId = id
  query.pageNum = 1
  loadArticles()
}

onMounted(async () => {
  await loadMeta()
  await loadArticles()
})
</script>

<style scoped>
.filter-card {
  margin-bottom: 14px;
}
.category-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
}
.article-card {
  margin-bottom: 14px;
  cursor: pointer;
}
.article-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}
.article-title {
  font-size: 17px;
  font-weight: 600;
  color: #1f2d3d;
}
.article-summary {
  margin: 0 0 12px;
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
}
.article-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}
.tag-list {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}
.meta-info {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #909399;
}
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
