<template>
  <div v-loading="loading">
    <!-- 顶部核心指标卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :xs="12" :sm="8" :md="4">
        <el-card shadow="hover">
          <div class="stat-label">知识文章数</div>
          <div class="stat-value">{{ stats.articleCount }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4">
        <el-card shadow="hover">
          <div class="stat-label">风险卡片数</div>
          <div class="stat-value text-danger">{{ stats.riskCardCount }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4">
        <el-card shadow="hover">
          <div class="stat-label"><router-link to="/admin/articles?pending=1">待审核文章</router-link></div>
          <div class="stat-value text-warning">{{ stats.pendingArticleCount }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4">
        <el-card shadow="hover">
          <div class="stat-label">文章附件</div>
          <div class="stat-value">{{ stats.attachmentCount }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4">
        <el-card shadow="hover">
          <div class="stat-label">注册用户数</div>
          <div class="stat-value">{{ stats.userCount }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4">
        <el-card shadow="hover">
          <div class="stat-label">累计浏览量</div>
          <div class="stat-value text-primary">{{ stats.totalViews }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 分布统计表格 -->
    <el-row :gutter="16">
      <el-col :xs="24" :md="12">
        <el-card shadow="never">
          <template #header><b>各安全分类文章分布</b></template>
          <el-table :data="stats.categoryStats || []" border stripe>
            <el-table-column prop="name" label="安全分类" />
            <el-table-column prop="count" label="文章数量" width="120" />
          </el-table>
        </el-card>
      </el-col>

      <el-col :xs="24" :md="12">
        <el-card shadow="never">
          <template #header><b>各风险等级卡片分布</b></template>
          <el-table :data="stats.riskLevelStats || []" border stripe>
            <el-table-column label="风险等级">
              <template #default="{ row }">
                <el-tag :type="levelTagType(row.riskLevel)" size="small">{{ row.riskLevel }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="count" label="风险卡片数" width="120" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import request from '@/utils/request'

const loading = ref(false)
const stats = ref({
  articleCount: 0,
  riskCardCount: 0,
  pendingArticleCount: 0,
  attachmentCount: 0,
  userCount: 0,
  totalViews: 0,
  categoryStats: [],
  riskLevelStats: []
})

function levelTagType(level) {
  if (level === 'CRITICAL') return 'danger'
  if (level === 'HIGH') return 'warning'
  if (level === 'MEDIUM') return 'primary'
  return 'success'
}

onMounted(async () => {
  loading.value = true
  try {
    stats.value = (await request.get('/v1/admin/dashboard/stats')) || stats.value
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.stat-row {
  margin-bottom: 18px;
}
.stat-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}
.stat-value {
  font-size: 26px;
  font-weight: 700;
  color: #303133;
}
.text-danger {
  color: #f56c6c;
}
.text-warning {
  color: #e6a23c;
}
.text-primary {
  color: #409eff;
}
</style>
