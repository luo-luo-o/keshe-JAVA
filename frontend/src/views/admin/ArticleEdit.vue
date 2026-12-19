<template>
  <el-card shadow="never" v-loading="loading">
    <template #header>
      <div class="toolbar">
        <b>{{ submitting ? '文章投稿' : isEdit ? '编辑安全知识文章' : '新增安全知识文章' }}</b>
        <el-button @click="$router.back()">返回</el-button>
      </div>
    </template>

    <el-form :model="form" label-width="100px" style="max-width: 900px">
      <el-form-item label="文章标题" required>
        <el-input v-model="form.title" maxlength="200" show-word-limit placeholder="请输入文章标题" />
      </el-form-item>

      <el-form-item label="所属分类" required>
        <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
      </el-form-item>

      <el-form-item label="安全标签">
        <el-select v-model="form.tagIds" multiple placeholder="可多选标签" style="width: 100%">
          <el-option v-for="t in tags" :key="t.id" :label="t.name" :value="t.id" />
        </el-select>
      </el-form-item>

      <el-form-item label="文章摘要">
        <el-input v-model="form.summary" type="textarea" :rows="3" maxlength="500" show-word-limit placeholder="简要概述本文威胁场景与防护重点" />
      </el-form-item>

      <el-form-item v-if="submitting" label="导入正文">
        <input type="file" accept=".txt,.md" @change="importText" />
        <small>可选，支持 UTF-8 编码的 TXT 和 Markdown 文件（最多 1 MB）</small>
      </el-form-item>
      <el-form-item label="正文内容" required>
        <el-input
          v-model="form.content"
          type="textarea"
          :rows="14"
          placeholder="请输入正文内容（支持 Markdown 纯文本排版）"
        />
      </el-form-item>

      <el-form-item label="文章附件">
        <div class="attachments">
          <AttachmentList v-if="keptFiles.length" :files="keptFiles" editable @remove="removeFile" />
          <div v-for="file in removed" :key="file.id" class="file-row">
            <span>保存后删除 · {{ file.originalName }}</span>
            <el-button link type="primary" @click="undoRemove(file)">撤销</el-button>
          </div>
          <div v-for="(item, index) in pending" :key="item.key" class="file-row">
            <span>{{ item.file.name }} · {{ Math.ceil(item.file.size / 1024) }} KB</span>
            <el-select v-model="item.type" aria-label="附件类型" style="width: 120px">
              <el-option label="安全报告" value="SECURITY_REPORT" />
              <el-option label="标准规范" value="STANDARD_DOC" />
            </el-select>
            <el-button link type="danger" @click="pending.splice(index, 1)">移除</el-button>
          </div>
          <input ref="picker" type="file" hidden multiple accept=".pdf,.doc,.docx,.md" @change="pickFiles" />
          <el-button plain type="primary" :disabled="saving" @click="picker.click()">
            <el-icon><Paperclip /></el-icon> 添加附件
          </el-button>
          <p>可选，支持 PDF、Word 和 Markdown。单个不超过 20 MB，整次提交不超过 25 MB。{{ submitting ? '附件随文章一起审核。' : '保存后附件变更才会生效。' }}</p>
        </div>
      </el-form-item>

      <el-form-item v-if="!submitting" label="发布状态">
        <el-radio-group v-model="form.status">
          <el-radio :value="1">立即发布</el-radio>
          <el-radio :value="0">保存为草稿</el-radio>
          <el-radio v-if="isEdit" :value="2">待审核</el-radio>
          <el-radio v-if="isEdit" :value="3">已驳回</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" :loading="saving" @click="handleSave">{{ submitting ? '提交审核' : '保存' }}</el-button>
        <el-button @click="$router.back()">取 消</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { authState } from '@/utils/auth'
import AttachmentList from '@/components/AttachmentList.vue'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const submitting = route.name === 'Submit'

async function importText(event) {
  const file = event.target.files[0]
  if (!file) return
  event.target.value = ''
  if (!/\.(txt|md)$/i.test(file.name) || file.size > 1048576) return ElMessage.warning('请选择 1 MB 以内的 TXT 或 MD 文件')
  if (form.content && !window.confirm('用文件内容替换当前正文？')) return
  try {
    form.content = new TextDecoder('utf-8', { fatal: true }).decode(await file.arrayBuffer())
    if (!form.title) form.title = file.name.replace(/\.[^.]+$/, '').slice(0, 200)
  } catch {
    ElMessage.error('文件读取失败，请检查 UTF-8 编码')
  }
}

const isEdit = computed(() => Boolean(route.params.id))

const loading = ref(false)
const saving = ref(false)
const categories = ref([])
const tags = ref([])
const picker = ref(null)
const keptFiles = ref([])
const removed = ref([])
const pending = ref([])
let nextKey = 0

function pickFiles(event) {
  for (const file of event.target.files) {
    if (!/\.(pdf|docx?|md)$/i.test(file.name) || !file.size || file.size > 20 * 1024 ** 2) {
      ElMessage.warning(file.name + ' 格式不支持、内容为空或超过 20 MB')
      continue
    }
    pending.value.push({ key: nextKey++, file, type: 'SECURITY_REPORT' })
  }
  event.target.value = ''
}

function removeFile(file) {
  keptFiles.value = keptFiles.value.filter(f => f.id !== file.id)
  removed.value.push(file)
}

function undoRemove(file) {
  removed.value = removed.value.filter(f => f.id !== file.id)
  keptFiles.value.push(file)
}

const form = reactive({
  title: '',
  categoryId: null,
  summary: '',
  content: '',
  status: 1,
  tagIds: []
})

async function handleSave() {
  if (!form.title.trim() || !form.categoryId || !form.content.trim()) {
    ElMessage.warning('请填写标题、分类和正文内容')
    return
  }
  if (saving.value) return
  if (removed.value.length) {
    const ok = await ElMessageBox.confirm('保存后将永久删除已移除的 ' + removed.value.length + ' 个附件，确认继续？', '确认保存').catch(() => false)
    if (!ok) return
  }
  const article = {
    ...form,
    removedAttachmentIds: removed.value.map(file => file.id),
    docTypes: pending.value.map(item => item.type)
  }
  let payload = article
  if (pending.value.length) {
    const json = new Blob([JSON.stringify(article)], { type: 'application/json' })
    const size = pending.value.reduce((sum, item) => sum + item.file.size, json.size)
    if (size >= 25 * 1024 ** 2) return ElMessage.warning('正文和新增附件合计过大，请减少附件')
    payload = new FormData()
    payload.append('article', json)
    pending.value.forEach(item => payload.append('files', item.file))
  }
  saving.value = true
  try {
    if (submitting) {
      await request.post('/v1/me/articles', payload, { timeout: 120000 })
      ElMessage.success('已提交，管理员审核通过后公开展示')
      router.replace('/users/' + authState.userInfo.id)
      return
    }
    if (isEdit.value) {
      await request.put(`/v1/admin/articles/${route.params.id}`, payload, { timeout: 120000 })
      ElMessage.success('文章更新成功')
    } else {
      await request.post('/v1/admin/articles', payload, { timeout: 120000 })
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
    const [catList, tagList] = await Promise.all([
      request.get('/v1/categories'),
      request.get('/v1/tags')
    ])
    categories.value = catList || []
    tags.value = tagList || []

    if (isEdit.value) {
      const detail = await request.get(`/v1/admin/articles/${route.params.id}`)
      form.title = detail.title
      form.categoryId = detail.categoryId
      form.summary = detail.summary || ''
      form.content = detail.content || ''
      form.status = detail.status
      form.tagIds = (detail.tags || []).map((t) => t.id)
      keptFiles.value = detail.attachments || []
    }
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.attachments { width: 100%; min-width: 0; }
.attachments p { color: #61718a; font-size: 13px; line-height: 1.6; margin: 6px 0; }
.attachments :deep(.el-table) { margin-bottom: 12px; }
.file-row { display: flex; align-items: center; flex-wrap: wrap; gap: 8px; margin-bottom: 10px; }
.file-row span { flex: 1; min-width: 120px; overflow-wrap: anywhere; }
@media (max-width: 650px) {
  :deep(.el-form-item) { display: block; }
  :deep(.el-form-item__label) { justify-content: flex-start; }
}
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
