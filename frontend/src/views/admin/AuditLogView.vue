<template>
  <el-card shadow="never">
    <template #header><b>后台操作审计日志（AOP 自动记录）</b></template>

    <el-form :inline="true" :model="query" style="margin-bottom: 12px" @submit.prevent="handleSearch">
      <el-form-item label="业务模块">
        <el-input v-model="query.module" placeholder="如：文章管理 / 风险管理" clearable style="width: 180px" />
      </el-form-item>
      <el-form-item label="操作人">
        <el-input v-model="query.operatorName" placeholder="用户名" clearable style="width: 150px" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="id" label="ID" width="65" />
      <el-table-column prop="operatorName" label="操作人" width="110">
        <template #default="{ row }">
          <router-link v-if="row.operatorId" :to="'/users/' + row.operatorId">{{ row.operatorName }}</router-link>
          <span v-else>{{ row.operatorName }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="module" label="业务模块" width="120" />
      <el-table-column prop="action" label="动作" width="120" />
      <el-table-column prop="requestMethod" label="方法" width="85" />
      <el-table-column prop="requestUri" label="请求路径" min-width="200" show-overflow-tooltip />
      <el-table-column prop="ip" label="IP" width="125" />
      <el-table-column label="状态" width="85">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
            {{ row.status === 1 ? '成功' : '失败' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="耗时" width="85">
        <template #default="{ row }">{{ row.costMs }} ms</template>
      </el-table-column>
      <el-table-column prop="createTime" label="操作时间" width="170" />
    </el-table>

    <div class="pager">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadList"
      />
    </div>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import request from '@/utils/request'

const loading = ref(false)
const list = ref([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 12,
  module: '',
  operatorName: ''
})

async function loadList() {
  loading.value = true
  try {
    const data = await request.get('/v1/admin/audit-logs', {
      params: {
        pageNum: query.pageNum,
        pageSize: query.pageSize,
        module: query.module || undefined,
        operatorName: query.operatorName || undefined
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
  loadList()
}

onMounted(loadList)
</script>

<style scoped>
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
