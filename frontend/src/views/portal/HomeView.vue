<template>
  <div>
    <section v-if="alerts.length" class="alerts" aria-label="近一个月紧急风险">
      <div class="alertTitle"><el-icon><BellFilled /></el-icon> 紧急风险 <small>近一个月</small></div>
      <template v-for="item in alerts" :key="item.id">
        <component :is="item.articleId ? 'router-link' : 'button'"
          :to="item.articleId ? '/articles/' + item.articleId : undefined"
          @click="!item.articleId && (selected = item)">
          <strong>{{ item.level === 'CRITICAL' ? '极高危' : '高危' }}</strong>
          <span>{{ item.name }}</span>
          <time>{{ item.eventTime?.slice(5, 10) }}</time>
          <el-icon><ArrowRight /></el-icon>
        </component>
      </template>
      <el-dialog :model-value="!!selected" :title="selected?.name" @close="selected = null">
        <b>潜在危害</b><p>{{ selected?.harm }}</p>
        <b>防护建议</b><p>{{ selected?.mitigation }}</p>
      </el-dialog>
    </section>

    <div v-if="applied" class="query-label">搜索结果 · {{ applied }}</div>
    <div class="categories" aria-label="安全分类" role="group">
      <button v-for="c in [{ id: null, name: '全部' }, ...categories]" :key="c.id ?? 'all'"
        :aria-pressed="categoryId === c.id" @click="categoryId = c.id; search()">{{ c.name }}</button>
    </div>
    <div class="toolbar">
      <h2>知识文章</h2>
      <span aria-live="polite">{{ loading ? '检索中…' : failed ? '加载失败' : '共 ' + total + ' 篇' }}</span>
      <el-button v-if="applied || categoryId || tagIds.length" link type="primary" @click="reset">重置</el-button>
      <el-select v-model="tagIds" aria-label="筛选标签" multiple collapse-tags collapse-tags-tooltip
        placeholder="筛选标签" clearable @change="search">
        <el-option v-for="t in tags" :key="t.id" :label="t.name" :value="t.id" />
      </el-select>
    </div>

    <section v-loading="loading" class="results">
      <el-empty v-if="failed" description="暂时无法加载文章">
        <el-button @click="loadArticles">重新加载</el-button>
      </el-empty>
      <el-empty v-else-if="!loading && !articles.length" description="没有匹配的文章，试试其他关键词或分类">
        <el-button @click="reset">查看全部文章</el-button>
      </el-empty>
      <router-link v-for="item in articles" :key="item.id" class="article" :to="'/articles/' + item.id">
        <div class="title">
          <el-tag effect="light" round>{{ item.categoryName }}</el-tag>
          <h3>{{ item.title }}</h3>
          <el-icon><ArrowRight /></el-icon>
        </div>
        <p v-if="item.summary">{{ item.summary }}</p>
        <div class="meta">
          <span v-for="t in item.tags" :key="t.id" class="tag"># {{ t.name }}</span>
          <span class="author"><el-icon><User /></el-icon>{{ item.authorName }}</span>
          <span><el-icon><Calendar /></el-icon>{{ item.createTime?.slice(0, 10) }}</span>
          <span><el-icon><View /></el-icon>{{ item.viewCount }} 次浏览</span>
        </div>
      </router-link>
    </section>
    <el-pagination v-if="total > pageSize" v-model:current-page="page" :page-size="pageSize"
      :total="total" layout="prev, pager, next" @current-change="changePage" />
  </div>
</template>

<script setup>
import { onMounted, onActivated, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '@/utils/request'

const categories = ref([])
const tags = ref([])
const articles = ref([])
const total = ref(0)
const loading = ref(true)
const failed = ref(false)
const route = useRoute()
const router = useRouter()
const alerts = ref([])
const selected = ref(null)
const applied = ref(route.query.q || '')
const categoryId = ref(null)
const tagIds = ref([])
const page = ref(1)
const pageSize = 8
let latest = 0

async function loadArticles() {
  // 快速切换分类时，只采用最后一次查询的结果
  const id = ++latest
  loading.value = true
  failed.value = false
  try {
    const data = await request.get('/v1/articles', { params: {
      pageNum: page.value,
      pageSize,
      keyword: applied.value || undefined,
      categoryId: categoryId.value || undefined,
      tagIds: tagIds.value.join(',') || undefined
    } })
    if (id !== latest) return
    articles.value = data.list || []
    total.value = data.total || 0
  } catch {
    if (id !== latest) return
    articles.value = []
    total.value = 0
    failed.value = true
  } finally {
    if (id === latest) loading.value = false
  }
}

function changePage(value) {
  page.value = value
  window.scrollTo(0, 0)
  loadArticles()
}

function search() {
  page.value = 1
  loadArticles()
}

function reset() {
  categoryId.value = null
  tagIds.value = []
  if (applied.value) router.replace('/')
  else search()
}

watch(() => route.fullPath, () => {
  if (route.name === 'Home' && applied.value !== (route.query.q || '')) {
    applied.value = route.query.q || ''
    search()
  }
})

onActivated(async () => {
  alerts.value = await request.get('/v1/alerts')
})

onMounted(() => {
  loadArticles()
  request.get('/v1/categories').then(data => categories.value = data || [])
  request.get('/v1/tags').then(data => tags.value = data || [])
})
</script>

<style scoped>
.query-label { margin-top: 20px; overflow-wrap: anywhere; color: #425370; }
.alerts { padding: 18px 24px; border-radius: 16px; background: linear-gradient(115deg,#10264d,#174b9c); color: white; }
.alertTitle, .alerts > a, .alerts > button { display: flex; align-items: center; gap: 12px; }
.alertTitle { font-weight: 700; font-size: 18px; margin-bottom: 10px; }
.alertTitle small, time { color: #c9ddff; font-size: 13px; font-weight: normal; white-space: nowrap; }
.alerts > a, .alerts > button { text-align: left; cursor: pointer; background: none; border: 0; border-top: 1px solid #ffffff30; width: 100%; text-decoration: none; color: white; padding: 12px 0; font-size: 15px; }
.alerts strong { font-size: 12px; background: #ffdfcd; color: #9b3100; border-radius: 5px; padding: 3px 6px; white-space: nowrap; }
.alerts time { margin-left: auto; }
.alerts span:hover { text-decoration: underline; }
h2, h3 { margin: 0; }
.categories, .toolbar, .title, .meta, .meta span { display: flex; align-items: center; gap: 12px; }
.categories { flex-wrap: wrap; gap: 6px; margin: 20px 0; }
.categories button {
  font: inherit;
  font-size: 14px;
  color: #425370;
  background: white;
  border: 1px solid #dfe6f1;
  border-radius: 24px;
  padding: 8px 15px;
  cursor: pointer;
}
.categories button:hover { border-color: var(--el-color-primary); }
.categories button[aria-pressed=true] { background: var(--el-color-primary); color: white; border-color: transparent; }
.toolbar { margin-bottom: 12px; color: #63738e; font-size: 13px; }
h2 { font-size: 19px; color: #172b49; }
.toolbar .el-select { margin-left: auto; width: 185px; }
.results { min-height: 160px; }
.article {
  display: block;
  background: white;
  color: #152948;
  text-decoration: none;
  border: 1px solid #e1e7f1;
  border-radius: 14px;
  margin-bottom: 12px;
  padding: 20px 24px;
}
.article:hover, .article:focus-visible { border-color: #9dbbfa; box-shadow: 0 4px 16px #1437690d; }
.article:hover h3 { color: var(--el-color-primary); }
.title > .el-icon { margin-left: auto; color: #8293ab; }
h3 { font-size: 17px; line-height: 1.55; overflow-wrap: anywhere; }
.article p { font-size: 14px; line-height: 1.8; color: #50617b; margin: 9px 0 14px; }
.meta { font-size: 13px; flex-wrap: wrap; color: #61718a; }
.meta span { gap: 5px; }
.author { margin-left: auto; }
.tag { color: #446498; }
@media (max-width: 800px) {
  .article { padding: 16px; }
  .title { flex-direction: column; align-items: start; gap: 8px; }
  .title > .el-icon, .author { display: none; }
  .toolbar { gap: 6px; flex-wrap: wrap; }
  .toolbar .el-select { width: 126px; }
  .categories button { padding: 7px 10px; }
  .meta { font-size: 12px; gap: 8px; }
}
</style>
