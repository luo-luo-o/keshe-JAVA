<template>
  <div>
    <h1>风险查询</h1>
    <el-card shadow="never" style="margin-bottom: 16px">
      <el-form class="filters" label-position="top" :model="query" @submit.prevent="handleSearch">
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="风险名称 / 危害 / 缓解措施"
            clearable
          />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="query.categoryId" placeholder="全部分类" clearable>
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="风险等级">
          <el-select v-model="query.riskLevel" placeholder="全部等级" clearable>
            <el-option label="极高危 CRITICAL" value="CRITICAL" />
            <el-option label="高危 HIGH" value="HIGH" />
            <el-option label="中危 MEDIUM" value="MEDIUM" />
            <el-option label="低危 LOW" value="LOW" />
          </el-select>
        </el-form-item>
        <el-form-item label="威胁类型">
          <el-input v-model="query.threatType" placeholder="如 提示词注入 / 后门" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" native-type="submit">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <p aria-live="polite">{{ loading ? '正在查询…' : '共 ' + total + ' 项风险' }}</p>
    <div v-loading="loading">
      <el-empty v-if="!loading && list.length === 0" description="暂无匹配的风险卡片" />
      <el-row :gutter="16">
        <el-col v-for="item in list" :key="item.id" :xs="24" :md="12">
          <RiskCard :risk="item" />
        </el-col>
      </el-row>
    </div>

    <div v-if="total > query.pageSize" class="pager">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="changePage"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import request from '@/utils/request'
import RiskCard from '@/components/RiskCard.vue'

const loading = ref(false)
const categories = ref([])
const list = ref([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 6,
  keyword: '',
  categoryId: null,
  riskLevel: '',
  threatType: ''
})

async function loadRisks() {
  loading.value = true
  try {
    const data = await request.get('/v1/risks', {
      params: {
        pageNum: query.pageNum,
        pageSize: query.pageSize,
        keyword: query.keyword || undefined,
        categoryId: query.categoryId || undefined,
        riskLevel: query.riskLevel || undefined,
        threatType: query.threatType || undefined
      }
    })
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function changePage() {
  window.scrollTo(0, 0)
  loadRisks()
}

function handleSearch() {
  query.pageNum = 1
  loadRisks()
}

function handleReset() {
  query.keyword = ''
  query.categoryId = null
  query.riskLevel = ''
  query.threatType = ''
  query.pageNum = 1
  loadRisks()
}

onMounted(async () => {
  categories.value = (await request.get('/v1/categories')) || []
  await loadRisks()
})
</script>

<style scoped>
h1 { font-size: 24px; margin: 0 0 16px; }
p { font-size: 14px; color: #526684; }
.filters { display: grid; grid-template-columns: 1.4fr 1fr 1fr 1fr auto; gap: 14px; align-items: end; }
.filters .el-form-item { margin: 0; min-width: 0; }
@media (max-width: 960px) {
  .filters { grid-template-columns: 1fr 1fr; }
}
@media (max-width: 560px) {
  .filters { grid-template-columns: 1fr; }
}
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
}
</style>
