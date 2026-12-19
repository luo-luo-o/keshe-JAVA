<template>
  <el-card shadow="never">
    <template #header>
      <div class="toolbar">
        <b>知识文章管理</b>
        <el-button type="primary" @click="$router.push('/admin/articles/edit')">新增文章</el-button>
      </div>
    </template>

    <el-form :inline="true" :model="query" style="margin-bottom: 12px" @submit.prevent="handleSearch">
      <el-form-item label="关键词">
        <el-input v-model="query.keyword" placeholder="标题 / 摘要" clearable style="width: 220px" />
      </el-form-item>
      <el-form-item label="分类">
        <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 170px">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 120px">
          <el-option label="已发布" :value="1" />
          <el-option label="待审核" :value="2" />
          <el-option label="已驳回" :value="3" />
          <el-option label="草稿" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="title" label="标题" min-width="240">
        <template #default="{ row }"><router-link :to="articlePath(row)">{{ row.title }}</router-link></template>
      </el-table-column>
      <el-table-column label="作者" width="120">
        <template #default="{ row }">
          <router-link :to="articlePath(row)">{{ row.authorName }}</router-link>
          <router-link :to="'/users/' + row.authorId" title="作者主页" aria-label="作者主页"><el-icon><User /></el-icon></router-link>
        </template>
      </el-table-column>
      <el-table-column prop="categoryName" label="分类" width="140" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="['info','success','warning','danger'][row.status]" size="small">
            {{ ['草稿','已发布','待审核','已驳回'][row.status] }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="viewCount" label="浏览量" width="90" />
      <el-table-column prop="createTime" label="创建时间" width="170" />
      <el-table-column label="操作" width="230" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === 2">
            <el-button type="success" link @click="review(row, true)">通过</el-button>
            <el-button type="danger" link @click="review(row, false)">驳回</el-button>
          </template>
          <el-button type="primary" link @click="$router.push(`/admin/articles/edit/${row.id}`)">编辑</el-button>
          <el-button v-if="row.status !== 2" type="info" link @click="$router.push(articlePath(row))">预览</el-button>
          <el-popconfirm title="删除文章将永久删除全部附件，确认继续吗？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button type="danger" link>删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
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
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const categories = ref([])
const list = ref([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  categoryId: null,
  status: useRoute().query.pending ? 2 : null
})

async function loadList() {
  loading.value = true
  try {
    const data = await request.get('/v1/admin/articles', {
      params: {
        pageNum: query.pageNum,
        pageSize: query.pageSize,
        keyword: query.keyword || undefined,
        categoryId: query.categoryId || undefined,
        status: query.status ?? undefined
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

function articlePath(row) {
  return (row.status === 1 ? '/articles/' : '/review/') + row.id
}

async function review(row, approve) {
  const action = approve ? '通过并发布' : '驳回'
  const ok = await ElMessageBox.confirm('确认' + action + '《' + row.title + '》？', '审核投稿').catch(() => false)
  if (!ok) return
  await request.put('/v1/admin/articles/' + row.id + '/review', null, { params: { approve } })
  ElMessage.success('已' + action)
  if (query.status === 2 && list.value.length === 1 && query.pageNum > 1) query.pageNum--
  loadList()
}

async function handleDelete(id) {
  await request.delete(`/v1/admin/articles/${id}`)
  ElMessage.success('删除成功')
  loadList()
}

onMounted(async () => {
  categories.value = (await request.get('/v1/categories')) || []
  await loadList()
})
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
