<template>
  <el-card shadow="never">
    <template #header>
      <b>安全报告与标准规范附件管理</b>
    </template>

    <!-- 上传表单 -->
    <el-form :inline="true" class="upload-bar">
      <el-form-item label="文档类型">
        <el-select v-model="uploadDocType" style="width: 140px">
          <el-option label="安全报告" value="SECURITY_REPORT" />
          <el-option label="标准规范" value="STANDARD_DOC" />
        </el-select>
      </el-form-item>
      <el-form-item label="关联文章">
        <el-select v-model="uploadArticleId" placeholder="不选则为公共文档" clearable style="width: 240px">
          <el-option v-for="a in articles" :key="a.id" :label="a.title" :value="a.id" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-upload
          :show-file-list="false"
          :http-request="handleUpload"
          accept=".pdf,.doc,.docx,.md"
        >
          <el-button type="primary" :loading="uploading">选择并上传文档</el-button>
        </el-upload>
      </el-form-item>
      <el-form-item>
        <span class="tip-text">白名单：.pdf / .doc / .docx / .md，单个不超过 20MB</span>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="id" label="ID" width="65" />
      <el-table-column prop="originalName" label="原始文件名" min-width="220" show-overflow-tooltip />
      <el-table-column label="文档类型" width="120">
        <template #default="{ row }">
          <el-tag :type="row.docType === 'STANDARD_DOC' ? 'success' : 'primary'" size="small">
            {{ row.docType === 'STANDARD_DOC' ? '标准规范' : '安全报告' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="articleId" label="关联文章ID" width="110" />
      <el-table-column label="大小" width="110">
        <template #default="{ row }">{{ formatSize(row.fileSize) }}</template>
      </el-table-column>
      <el-table-column prop="downloadCount" label="下载次数" width="100" />
      <el-table-column prop="createTime" label="上传时间" width="170" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="download(row.id)">下载</el-button>
          <el-popconfirm title="确认删除该附件及磁盘文件吗？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button type="danger" link>删除</el-button>
            </template>
          </el-popconfirm>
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
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const uploading = ref(false)
const list = ref([])
const articles = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const uploadDocType = ref('SECURITY_REPORT')
const uploadArticleId = ref(null)

async function loadList() {
  loading.value = true
  try {
    const data = await request.get('/v1/admin/files', {
      params: { pageNum: pageNum.value, pageSize: pageSize.value }
    })
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

async function handleUpload({ file }) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('docType', uploadDocType.value)
  if (uploadArticleId.value) {
    formData.append('articleId', uploadArticleId.value)
  }
  uploading.value = true
  try {
    await request.post('/v1/admin/files', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    ElMessage.success('上传成功')
    loadList()
  } finally {
    uploading.value = false
  }
}

async function handleDelete(id) {
  await request.delete(`/v1/admin/files/${id}`)
  ElMessage.success('删除成功')
  loadList()
}

function download(id) {
  window.open(`/api/v1/files/${id}/download?inline=false`, '_blank')
}

function formatSize(bytes) {
  if (!bytes) return '0 B'
  if (bytes < 1024) return `${bytes} B`
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`
  return `${(bytes / (1024 * 1024)).toFixed(2)} MB`
}

onMounted(async () => {
  const articlePage = await request.get('/v1/admin/articles', { params: { pageNum: 1, pageSize: 100 } })
  articles.value = articlePage?.list || []
  await loadList()
})
</script>

<style scoped>
.upload-bar {
  margin-bottom: 14px;
  padding: 12px 14px 0;
  background: #f8fafc;
  border-radius: 6px;
}
.tip-text {
  font-size: 12px;
  color: #909399;
}
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
