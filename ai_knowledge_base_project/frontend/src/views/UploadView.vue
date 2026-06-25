<template>
  <section class="page">
    <div class="page-header">
      <h1 class="page-title">上传文档</h1>
    </div>

    <div class="content-panel">
      <el-form :model="form" label-position="top" @submit.prevent="submit">
        <el-form-item label="标题">
          <el-input v-model="form.title" maxlength="160" show-word-limit />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="10" />
        </el-form-item>
        <el-button type="primary" native-type="submit" :loading="loading">提交</el-button>
      </el-form>
    </div>
  </section>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createDocument } from '@/api/documents'

const router = useRouter()
const loading = ref(false)
const form = reactive({
  title: '',
  content: '',
})

async function submit() {
  loading.value = true
  try {
    await createDocument(form)
    ElMessage.success('文档已创建')
    router.push({ name: 'documents' })
  } finally {
    loading.value = false
  }
}
</script>
