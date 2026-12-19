<template>
  <el-card shadow="hover" class="risk-card">
    <template #header>
      <div class="card-header">
        <span class="risk-title">{{ risk.riskName }}</span>
        <el-tag :type="levelMeta.type" effect="dark" size="small">
          {{ levelMeta.label }}
        </el-tag>
      </div>
    </template>

    <div class="meta-row">
      <el-tag size="small" type="info">{{ risk.categoryName || '未分类' }}</el-tag>
      <el-tag size="small" plain>{{ risk.threatType }}</el-tag>
    </div>

    <div class="section">
      <div class="section-label">潜在危害</div>
      <p class="section-text">{{ risk.harmDesc }}</p>
    </div>

    <div class="section">
      <div class="section-label">防护与缓解建议</div>
      <p class="section-text">{{ risk.mitigationDesc }}</p>
    </div>

    <div v-if="risk.articleId && risk.articleTitle && showArticleLink" class="card-footer">
      <el-link type="primary" :href="$route.params.id === String(risk.articleId) ? '#article-title' : '/articles/' + risk.articleId">
        查看关联知识文章：{{ risk.articleTitle || `#${risk.articleId}` }}
      </el-link>
    </div>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  risk: {
    type: Object,
    required: true
  },
  showArticleLink: {
    type: Boolean,
    default: true
  }
})

const levelMap = {
  CRITICAL: { label: '极高危 CRITICAL', type: 'danger' },
  HIGH: { label: '高危 HIGH', type: 'warning' },
  MEDIUM: { label: '中危 MEDIUM', type: 'primary' },
  LOW: { label: '低危 LOW', type: 'success' }
}

const levelMeta = computed(() => levelMap[props.risk.riskLevel] || { label: props.risk.riskLevel, type: 'info' })
</script>

<style scoped>
.risk-card {
  margin-bottom: 16px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}
.risk-title {
  font-weight: 600;
  font-size: 16px;
}
.meta-row {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}
.section {
  margin-bottom: 10px;
}
.section-label {
  font-size: 13px;
  font-weight: 600;
  color: #606266;
  margin-bottom: 4px;
}
.section-text {
  margin: 0;
  font-size: 14px;
  line-height: 1.6;
  color: #303133;
  white-space: pre-wrap;
}
.card-footer {
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px solid #ebeef5;
}
</style>
