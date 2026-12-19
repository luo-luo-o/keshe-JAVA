<template>
  <el-card shadow="never">
    <template #header>
      <div class="toolbar">
        <b>安全风险卡片管理</b>
        <el-button type="primary" @click="openDialog()">新增风险卡片</el-button>
      </div>
    </template>

    <el-form :inline="true" :model="query" style="margin-bottom: 12px" @submit.prevent="handleSearch">
      <el-form-item label="关键词">
        <el-input v-model="query.keyword" placeholder="风险名称 / 威胁类型" clearable style="width: 200px" />
      </el-form-item>
      <el-form-item label="分类">
        <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 160px">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="风险等级">
        <el-select v-model="query.riskLevel" placeholder="全部等级" clearable style="width: 140px">
          <el-option label="CRITICAL" value="CRITICAL" />
          <el-option label="HIGH" value="HIGH" />
          <el-option label="MEDIUM" value="MEDIUM" />
          <el-option label="LOW" value="LOW" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="id" label="ID" width="65" />
      <el-table-column prop="riskName" label="风险名称" min-width="200" show-overflow-tooltip />
      <el-table-column prop="categoryName" label="分类" width="140" />
      <el-table-column prop="threatType" label="威胁类型" width="160" show-overflow-tooltip />
      <el-table-column label="等级" width="110">
        <template #default="{ row }">
          <el-tag :type="levelType(row.riskLevel)" size="small" effect="dark">{{ row.riskLevel }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="articleTitle" label="关联文章" min-width="180" show-overflow-tooltip>
        <template #default="{ row }">
          <router-link v-if="row.articleId && row.articleTitle" :to="'/articles/' + row.articleId">{{ row.articleTitle }}</router-link>
          <span v-else>暂无关联文章</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="openDialog(row)">编辑</el-button>
          <el-popconfirm title="确认删除该风险卡片吗？" @confirm="handleDelete(row.id)">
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editId ? '编辑风险卡片' : '新增风险卡片'" width="620px">
      <el-form :model="form" label-width="95px">
        <el-form-item label="风险名称" required>
          <el-input v-model="form.riskName" placeholder="请输入风险名称" />
        </el-form-item>
        <el-form-item label="所属分类" required>
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联文章">
          <el-select v-model="form.articleId" placeholder="可选关联知识文章" clearable style="width: 100%">
            <el-option v-for="a in articles" :key="a.id" :label="a.title" :value="a.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="威胁类型" required>
          <el-input v-model="form.threatType" placeholder="如：提示词注入 / 供应链投毒" />
        </el-form-item>
        <el-form-item label="风险等级" required>
          <el-select v-model="form.riskLevel" style="width: 100%">
            <el-option label="极高危 CRITICAL" value="CRITICAL" />
            <el-option label="高危 HIGH" value="HIGH" />
            <el-option label="中危 MEDIUM" value="MEDIUM" />
            <el-option label="低危 LOW" value="LOW" />
          </el-select>
        </el-form-item>
        <el-form-item label="潜在危害" required>
          <el-input v-model="form.harmDesc" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="防护建议" required>
          <el-input v-model="form.mitigationDesc" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editId = ref(null)

const categories = ref([])
const articles = ref([])
const list = ref([])
const total = ref(0)

const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', categoryId: null, riskLevel: '' })
const form = reactive({
  articleId: null,
  categoryId: null,
  riskName: '',
  threatType: '',
  riskLevel: 'HIGH',
  harmDesc: '',
  mitigationDesc: ''
})

function levelType(level) {
  if (level === 'CRITICAL') return 'danger'
  if (level === 'HIGH') return 'warning'
  if (level === 'MEDIUM') return 'primary'
  return 'success'
}

async function loadList() {
  loading.value = true
  try {
    const data = await request.get('/v1/admin/risks', {
      params: {
        pageNum: query.pageNum,
        pageSize: query.pageSize,
        keyword: query.keyword || undefined,
        categoryId: query.categoryId || undefined,
        riskLevel: query.riskLevel || undefined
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

function openDialog(row) {
  if (row) {
    editId.value = row.id
    Object.assign(form, {
      articleId: row.articleId,
      categoryId: row.categoryId,
      riskName: row.riskName,
      threatType: row.threatType,
      riskLevel: row.riskLevel,
      harmDesc: row.harmDesc,
      mitigationDesc: row.mitigationDesc
    })
  } else {
    editId.value = null
    Object.assign(form, {
      articleId: null,
      categoryId: null,
      riskName: '',
      threatType: '',
      riskLevel: 'HIGH',
      harmDesc: '',
      mitigationDesc: ''
    })
  }
  dialogVisible.value = true
}

async function handleSave() {
  if (!form.riskName || !form.categoryId || !form.threatType || !form.harmDesc || !form.mitigationDesc) {
    ElMessage.warning('请完整填写必填项')
    return
  }
  saving.value = true
  try {
    if (editId.value) {
      await request.put(`/v1/admin/risks/${editId.value}`, form)
      ElMessage.success('更新成功')
    } else {
      await request.post('/v1/admin/risks', form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadList()
  } finally {
    saving.value = false
  }
}

async function handleDelete(id) {
  await request.delete(`/v1/admin/risks/${id}`)
  ElMessage.success('删除成功')
  loadList()
}

onMounted(async () => {
  const [catList, articlePage] = await Promise.all([
    request.get('/v1/categories'),
    request.get('/v1/admin/articles', { params: { pageNum: 1, pageSize: 100, status: 1 } })
  ])
  categories.value = catList || []
  articles.value = articlePage?.list || []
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
