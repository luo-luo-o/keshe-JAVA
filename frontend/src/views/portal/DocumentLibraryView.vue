<template>
  <el-card shadow="never">
    <template #header>
      <div class="header-bar">
        <b>安全报告与标准规范文档库</b>
        <el-form :inline="true" :model="query" @submit.prevent="handleSearch">
          <el-form-item style="margin-bottom: 0">
            <el-select v-model="query.docType" @change="handleSearch" placeholder="全部文档类型" clearable style="width: 150px">
              <el-option label="安全报告" value="SECURITY_REPORT" />
              <el-option label="标准规范" value="STANDARD_DOC" />
            </el-select>
          </el-form-item>
          <el-form-item style="margin-bottom: 0">
            <el-input v-model="query.keyword" @clear="handleSearch" placeholder="搜索文件名" clearable style="width: 200px" />
          </el-form-item>
          <el-form-item style="margin-bottom: 0">
            <el-button type="primary" native-type="submit">查询</el-button>
          </el-form-item>
        </el-form>
      </div>
    </template>

    <div v-loading="loading">
      <AttachmentList :files="list" />
    </div>

    <div v-if="total > query.pageSize" class="pager">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadFiles"
      />
    </div>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import request from '@/utils/request'
import AttachmentList from '@/components/AttachmentList.vue'

const loading = ref(false)
const list = ref([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  docType: '',
  keyword: ''
})

async function loadFiles() {
  loading.value = true
  try {
    const data = await request.get('/v1/files', {
      params: {
        pageNum: query.pageNum,
        pageSize: query.pageSize,
        docType: query.docType || undefined,
        keyword: query.keyword || undefined
      }
    })
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.pageNum = 1
  loadFiles()
}

onMounted(loadFiles)
</script>

<style scoped>
.header-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}
.header-bar form { display: flex; flex-wrap: wrap; gap: 10px; }
.header-bar .el-form-item { margin: 0; }
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
