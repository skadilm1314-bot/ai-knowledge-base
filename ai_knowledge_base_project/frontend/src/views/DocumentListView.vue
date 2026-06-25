<template>
  <section class="page">
    <div class="page-header">
      <h1 class="page-title">文档列表</h1>
      <el-button type="primary" @click="router.push({ name: 'upload' })">上传文档</el-button>
    </div>

    <div class="content-panel">
      <el-table v-loading="loading" :data="documents" style="width: 100%">
        <el-table-column prop="title" label="标题" min-width="180" />
        <el-table-column prop="ownerId" label="所有者 ID" width="120" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="tagType(row.status)">{{ statusText[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="updatedAt" label="更新时间" min-width="180" />
      </el-table>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { fetchDocuments, statusText, type DocumentItem } from '@/api/documents'

const router = useRouter()
const loading = ref(false)
const documents = ref<DocumentItem[]>([])

function tagType(status: number) {
  return status === 2 ? 'success' : status === 3 ? 'info' : status === 1 ? 'warning' : ''
}

onMounted(async () => {
  loading.value = true
  try {
    documents.value = await fetchDocuments()
  } finally {
    loading.value = false
  }
})
</script>
