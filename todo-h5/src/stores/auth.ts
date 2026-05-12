import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getTokens, saveTokens, clearTokens } from '../api/http'
import { authApi } from '../api/auth'
import type { TokenStore, User } from '../types'

export const useAuthStore = defineStore('auth', () => {
  const tokens = ref<TokenStore | null>(getTokens())
  const isLoggedIn = computed(() => !!tokens.value)
  const currentUser = computed<User | null>(() => tokens.value?.user || null)

  async function login(username: string, password: string) {
    const resp = await authApi.login(username, password)
    saveTokens(resp)
    tokens.value = resp
    return resp
  }

  async function loginByWechatMp(code: string) {
    const resp = await authApi.loginByWechatMp(code)
    saveTokens(resp.token)
    tokens.value = resp.token
    return resp
  }

  async function logout() {
    try { await authApi.logout() } catch {}
    clearTokens()
    tokens.value = null
  }

  async function fetchMe() {
    try {
      const user = await authApi.me()
      if (tokens.value) {
        tokens.value = { ...tokens.value, user: user as any }
        saveTokens(tokens.value)
      }
    } catch {}
  }

  return { tokens, isLoggedIn, currentUser, login, loginByWechatMp, logout, fetchMe }
})
