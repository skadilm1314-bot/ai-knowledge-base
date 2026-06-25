<template>
  <section class="page">
    <div class="page-header">
      <h1 class="page-title">状态审批</h1>
      <el-button @click="load">刷新</el-button>
    </div>

    <div class="content-panel">
      <el-table v-loading="loading" :data="documents" style="width: 100%">
        <el-table-column prop="title" label="标题" min-width="180" />
        <el-table-column prop="ownerId" label="所有者 ID" width="120" />
        <el-table-column label="当前状态" width="120">
          <template #default="{ row }">
            <el-tag>{{ statusText[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="审批流转" min-width="220">
          <template #default="{ row }">
            <el-button
              v-if="row.status < 3"
              type="primary"
              size="small"
              :loading="pendingId === row.id"
              @click="advance(row)"
            >
              流转到{{ statusText[row.status + 1] }}
            </el-button>
            <el-tag v-else type="info">已完成</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchDocuments, statusText, updateDocumentStatus, type DocumentItem } from '@/api/documents'

const loading = ref(false)
const pendingId = ref<number | null>(null)
const documents = ref<DocumentItem[]>([])

async function load() {
  loading.value = true
  try {
    documents.value = await fetchDocuments()
  } finally {
    loading.value = false
  }
}

async function advance(document: DocumentItem) {
  pendingId.value = document.id
  try {
    await updateDocumentStatus(document.id, document.status + 1)
    ElMessage.success('状态已更新')
    await load()
  } finally {
    pendingId.value = null
  }
}

onMounted(load)
</script>
