<template>
  <el-container class="app-shell">
    <el-aside v-if="auth.isLoggedIn" width="220px" class="sidebar">
      <div class="brand">Knowledge Base</div>
      <el-menu :router="true" :default-active="$route.path">
        <el-menu-item index="/documents">文档列表</el-menu-item>
        <el-menu-item index="/upload">上传文档</el-menu-item>
        <el-menu-item v-if="auth.isAdmin" index="/approval">状态审批</el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header v-if="auth.isLoggedIn" class="topbar">
        <span>{{ auth.user?.username }} · {{ auth.user?.role === 'ADMIN' ? '管理员' : '普通用户' }}</span>
        <el-button type="primary" plain @click="handleLogout">退出</el-button>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const router = useRouter()

async function handleLogout() {
  await auth.signOut()
  router.push({ name: 'login' })
}
</script>
