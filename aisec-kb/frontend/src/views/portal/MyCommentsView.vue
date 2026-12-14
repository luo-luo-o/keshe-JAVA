<template>
  <el-card shadow="never">
    <template #header><b>我的评论与审核进度</b></template>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="articleTitle" label="所属文章" min-width="200">
        <template #default="{ row }">
          <el-link type="primary" @click="$router.push(`/articles/${row.articleId}`)">
            {{ row.articleTitle || `文章 #${row.articleId}` }}
          </el-link>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="评论内容" min-width="260" show-overflow-tooltip />
      <el-table-column label="审核状态" width="110">
        <template #default="{ row }">
          <el-tag v-if="row.auditStatus === 0" type="warning" size="small">待审核</el-tag>
          <el-tag v-else-if="row.auditStatus === 1" type="success" size="small">已通过</el-tag>
          <el-tag v-else type="danger" size="small">已驳回</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="auditRemark" label="审核备注" min-width="180" />
      <el-table-column prop="createTime" label="提交时间" width="170" />
    </el-table>

    <div class="pager">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadMine"
      />
    </div>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import request from '@/utils/request'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

async function loadMine() {
  loading.value = true
  try {
    const data = await request.get('/v1/comments/mine', {
      params: { pageNum: pageNum.value, pageSize: pageSize.value }
    })
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

onMounted(loadMine)
</script>

<style scoped>
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
