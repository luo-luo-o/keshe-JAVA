<template>
  <el-card shadow="never">
    <template #header>
      <div class="toolbar">
        <b>评论管理</b>
        <el-select v-model="auditStatus" placeholder="全部状态" clearable style="width: 150px" @change="handleSearch">
          <el-option label="未展示" :value="0" />
          <el-option label="已展示" :value="1" />
          <el-option label="已隐藏" :value="2" />
        </el-select>
      </div>
    </template>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="id" label="ID" width="65" />
      <el-table-column prop="articleTitle" label="所属文章" min-width="180" show-overflow-tooltip>
        <template #default="{ row }">
          <router-link v-if="row.articleId && row.articleTitle" :to="'/articles/' + row.articleId">{{ row.articleTitle }}</router-link>
          <span v-else>暂无关联文章</span>
        </template>
      </el-table-column>
      <el-table-column prop="userNickname" label="评论人" width="120">
        <template #default="{ row }">
          <router-link :to="'/articles/' + row.articleId">{{ row.userNickname }}</router-link>
          <router-link :to="'/users/' + row.userId" title="评论人主页" aria-label="评论人主页"><el-icon><User /></el-icon></router-link>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="评论内容" min-width="240" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag v-if="row.auditStatus === 0" type="warning" size="small">未展示</el-tag>
          <el-tag v-else-if="row.auditStatus === 1" type="success" size="small">已展示</el-tag>
          <el-tag v-else type="danger" size="small">已隐藏</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="auditRemark" label="管理备注" min-width="150" show-overflow-tooltip />
      <el-table-column prop="createTime" label="提交时间" width="165" />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.auditStatus !== 1" type="success" link @click="openAudit(row, 1)">恢复</el-button>
          <el-button v-else type="danger" link @click="openAudit(row, 2)">隐藏</el-button>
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
  const actionText = targetStatus === 1 ? '恢复' : '隐藏'
  try {
    const { value } = await ElMessageBox.prompt(`请输入${actionText}备注（可选）`, `确认${actionText}该评论`, {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      inputValue: targetStatus === 1 ? '内容合规，恢复展示' : '内容不符合规范，予以隐藏'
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
