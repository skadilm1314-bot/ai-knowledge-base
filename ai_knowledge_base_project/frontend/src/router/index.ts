import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import LoginView from '@/views/LoginView.vue'
import DocumentListView from '@/views/DocumentListView.vue'
import UploadView from '@/views/UploadView.vue'
import ApprovalView from '@/views/ApprovalView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', name: 'login', component: LoginView, meta: { public: true } },
    { path: '/', redirect: '/documents' },
    { path: '/documents', name: 'documents', component: DocumentListView },
    { path: '/upload', name: 'upload', component: UploadView },
    { path: '/approval', name: 'approval', component: ApprovalView, meta: { admin: true } },
  ],
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  await auth.hydrate()

  if (!to.meta.public && !auth.isLoggedIn) {
    return { name: 'login' }
  }
  if (to.meta.admin && !auth.isAdmin) {
    return { name: 'documents' }
  }
  if (to.name === 'login' && auth.isLoggedIn) {
    return { name: 'documents' }
  }
  return true
})

export default router
