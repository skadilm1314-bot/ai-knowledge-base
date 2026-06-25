import { defineStore } from 'pinia'
import { fetchCurrentUser, login, logout, type User } from '@/api/auth'

interface AuthState {
  user: User | null
  hydrated: boolean
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    user: null,
    hydrated: false,
  }),
  getters: {
    isLoggedIn: (state) => Boolean(state.user),
    isAdmin: (state) => state.user?.role === 'ADMIN',
  },
  actions: {
    async signIn(username: string, password: string) {
      this.user = await login(username, password)
      this.hydrated = true
    },
    async hydrate() {
      if (this.hydrated) {
        return
      }
      try {
        this.user = await fetchCurrentUser()
      } catch {
        this.user = null
      } finally {
        this.hydrated = true
      }
    },
    async signOut() {
      await logout()
      this.user = null
      this.hydrated = true
    },
  },
})
