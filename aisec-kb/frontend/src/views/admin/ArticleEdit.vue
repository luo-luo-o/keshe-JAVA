<template>
  <el-card shadow="never" v-loading="loading">
    <template #header>
      <div class="toolbar">
        <b>{{ isEdit ? '编辑安全知识文章' : '新增安全知识文章' }}</b>
        <el-button @click="$router.back()">返回列表</el-button>
      </div>
    </template>

    <el-form :model="form" label-width="100px" style="max-width: 900px">
      <el-form-item label="文章标题" required>
        <el-input v-model="form.title" maxlength="200" show-word-limit placeholder="请输入文章标题" />
      </el-form-item>

      <el-form-item label="所属分类" required>
        <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 280px">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
      </el-form-item>

      <el-form-item label="安全标签">
        <el-select v-model="form.tagIds" multiple placeholder="可多选标签" style="width: 100%">
          <el-option v-for="t in tags" :key="t.id" :label="t.name" :value="t.id" />
        </el-select>
      </el-form-item>

      <el-form-item label="关联附件">
        <el-select v-model="form.attachmentIds" multiple placeholder="可选绑定已上传的安全报告/标准文档" style="width: 100%">
          <el-option v-for="f in allFiles" :key="f.id" :label="`${f.originalName} (#${f.id})`" :value="f.id" />
        </el-select>
      </el-form-item>

      <el-form-item label="文章摘要">
        <el-input v-model="form.summary" type="textarea" :rows="3" maxlength="500" show-word-limit placeholder="简要概述本文威胁场景与防护重点" />
      </el-form-item>

      <el-form-item label="正文内容" required>
        <el-input
          v-model="form.content"
          type="textarea"
          :rows="14"
          placeholder="请输入正文内容（支持 Markdown 纯文本排版）"
        />
      </el-form-item>

      <el-form-item label="发布状态">
        <el-radio-group v-model="form.status">
          <el-radio :value="1">立即发布</el-radio>
          <el-radio :value="0">保存为草稿</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" :loading="saving" @click="handleSave">保 存</el-button>
        <el-button @click="$router.back()">取 消</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => Boolean(route.params.id))

const loading = ref(false)
const saving = ref(false)
const categories = ref([])
const tags = ref([])
const allFiles = ref([])

const form = reactive({
  title: '',
  categoryId: null,
  summary: '',
  content: '',
  status: 1,
  tagIds: [],
  attachmentIds: []
})

async function handleSave() {
  if (!form.title.trim() || !form.categoryId || !form.content.trim()) {
    ElMessage.warning('请填写标题、分类和正文内容')
    return
  }
  saving.value = true
  try {
    if (isEdit.value) {
      await request.put(`/v1/admin/articles/${route.params.id}`, form)
      ElMessage.success('文章更新成功')
    } else {
      await request.post('/v1/admin/articles', form)
      ElMessage.success('文章创建成功')
    }
    router.push('/admin/articles')
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  loading.value = true
  try {
    const [catList, tagList, filePage] = await Promise.all([
      request.get('/v1/categories'),
      request.get('/v1/tags'),
      request.get('/v1/admin/files', { params: { pageNum: 1, pageSize: 100 } })
    ])
    categories.value = catList || []
    tags.value = tagList || []
    allFiles.value = filePage?.list || []

    if (isEdit.value) {
      const detail = await request.get(`/v1/admin/articles/${route.params.id}`)
      form.title = detail.title
      form.categoryId = detail.categoryId
      form.summary = detail.summary || ''
      form.content = detail.content || ''
      form.status = detail.status
      form.tagIds = (detail.tags || []).map((t) => t.id)
      form.attachmentIds = (detail.attachments || []).map((f) => f.id)
    }
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
