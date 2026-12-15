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
    <el-table-column prop="downloadCount" label="下载次数" width="100" />
    <el-table-column prop="createTime" label="上传时间" width="170" />
    <el-table-column label="操作" width="170" fixed="right">
      <template #default="{ row }">
        <el-button
          v-if="row.fileExt === '.pdf' || row.fileExt === '.md'"
          type="primary"
          link
          @click="openFile(row.id, true)"
        >
          在线预览
        </el-button>
        <el-button type="success" link @click="openFile(row.id, false)">
          下载
        </el-button>
      </template>
    </el-table-column>
  </el-table>
</template>

<script setup>
defineProps({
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

function openFile(id, inline) {
  window.open(`/api/v1/files/${id}/download?inline=${inline}`, '_blank')
}
</script>
