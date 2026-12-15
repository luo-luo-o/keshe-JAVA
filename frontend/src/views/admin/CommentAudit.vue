<template>
  <el-card shadow="never">
    <template #header>
      <div class="toolbar">
        <b>评论内容审核</b>
        <el-select v-model="auditStatus" placeholder="全部状态" clearable style="width: 150px" @change="handleSearch">
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已驳回" :value="2" />
        </el-select>
      </div>
    </template>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="id" label="ID" width="65" />
      <el-table-column prop="articleTitle" label="所属文章" min-width="180" show-overflow-tooltip />
      <el-table-column prop="userNickname" label="评论人" width="120" />
      <el-table-column prop="content" label="评论内容" min-width="240" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag v-if="row.auditStatus === 0" type="warning" size="small">待审核</el-tag>
          <el-tag v-else-if="row.auditStatus === 1" type="success" size="small">已通过</el-tag>
          <el-tag v-else type="danger" size="small">已驳回</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="auditRemark" label="审核备注" min-width="150" show-overflow-tooltip />
      <el-table-column prop="createTime" label="提交时间" width="165" />
      <el-table-column label="审核操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button type="success" link @click="openAudit(row, 1)">通过</el-button>
          <el-button type="danger" link @click="openAudit(row, 2)">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadList"
      />
    </div>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const auditStatus = ref(null)

async function loadList() {
  loading.value = true
  try {
    const data = await request.get('/v1/admin/comments', {
      params: {
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        auditStatus: auditStatus.value ?? undefined
      }
    })
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadList()
}

async function openAudit(row, targetStatus) {
  const actionText = targetStatus === 1 ? '通过' : '驳回'
  try {
    const { value } = await ElMessageBox.prompt(`请输入${actionText}备注（可选）`, `确认${actionText}该评论`, {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      inputValue: targetStatus === 1 ? '内容合规，审核通过' : '内容不符合规范，予以驳回'
    })
    await request.patch(`/v1/admin/comments/${row.id}/audit`, {
      auditStatus: targetStatus,
      auditRemark: value || ''
    })
    ElMessage.success(`已${actionText}`)
    loadList()
  } catch {
    // 用户取消
  }
}

onMounted(loadList)
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
