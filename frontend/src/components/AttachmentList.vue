<template>
  <el-table :data="files" border stripe style="width: 100%" empty-text="暂无附件文档">
    <el-table-column prop="originalName" label="文档名称" min-width="240" />
    <el-table-column label="文档类型" width="130">
      <template #default="{ row }">
        <el-tag :type="row.docType === 'STANDARD_DOC' ? 'success' : 'primary'" size="small">
          {{ row.docType === 'STANDARD_DOC' ? '标准规范' : '安全报告' }}
        </el-tag>
      </template>
    </el-table-column>
    <el-table-column label="大小" width="110">
      <template #default="{ row }">
        {{ formatSize(row.fileSize) }}
      </template>
    </el-table-column>
    <el-table-column prop="downloadCount" label="查看次数" width="100" />
    <el-table-column prop="createTime" label="上传时间" width="170" />
    <el-table-column label="操作" :width="editable ? 190 : 150" fixed="right">
      <template #default="{ row }">
        <el-button
          v-if="row.fileExt === '.pdf' || row.fileExt === '.md'"
          type="primary"
          link
          @click="openFile(row, true)"
        >
          在线预览
        </el-button>
        <el-button type="success" link @click="openFile(row, false)">
          下载
        </el-button>
        <el-button v-if="editable" link type="danger" @click="$emit('remove', row)">移除</el-button>
      </template>
    </el-table-column>
  </el-table>
</template>

<script setup>
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { authState } from '@/utils/auth'

defineEmits(['remove'])
defineProps({
  editable: Boolean,
  files: {
    type: Array,
    default: () => []
  }
})

function formatSize(bytes) {
  if (!bytes) return '0 B'
  if (bytes < 1024) return `${bytes} B`
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`
  return `${(bytes / (1024 * 1024)).toFixed(2)} MB`
}

async function openFile(file, inline) {
  // 在点击事件中先打开预览窗口，再携带登录凭证请求未公开的附件。
  const preview = inline ? window.open('about:blank', '_blank') : null
  if (inline && !preview) return ElMessage.warning('请允许浏览器打开预览窗口')
  if (preview) preview.opener = null
  try {
    const { data } = await axios.get('/api/v1/files/' + file.id + '/download', {
      params: { inline },
      responseType: 'blob',
      headers: authState.token ? { Authorization: 'Bearer ' + authState.token } : {}
    })
    if (data.type.includes('application/json')) {
      preview?.close()
      return ElMessage.error(JSON.parse(await data.text()).message)
    }
    const url = URL.createObjectURL(data)
    if (preview) {
      preview.location.replace(url)
    } else {
      const link = document.createElement('a')
      link.href = url
      link.download = file.originalName
      link.click()
    }
    setTimeout(() => URL.revokeObjectURL(url), 60000)
    file.downloadCount++
  } catch {
    preview?.close()
    ElMessage.error('无法读取附件，请稍后重试')
  }
}
</script>
