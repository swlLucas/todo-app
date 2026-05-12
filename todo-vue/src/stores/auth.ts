import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'
import { fileApi } from '@/api/file'
import { getTokens, setTokens, clearTokens } from '@/api/http'
import type { User, LoginRequest, RegisterRequest } from '@/types'

export const useAuthStore = defineStore('auth', () => {
  const tokens = ref(getTokens())

  const isLoggedIn = computed(() => !!tokens.value)
  const currentUser = computed<User | null>(() => tokens.value?.user ?? null)
  const isAdmin = computed(() => currentUser.value?.role === 'admin')
  const isGuest = computed(() => currentUser.value?.role === 'guest')

  async function login(data: LoginRequest) {
    const res = await authApi.login(data)
    const t = { accessToken: res.accessToken, refreshToken: res.refreshToken, user: res.user }
    setTokens(t)
    tokens.value = t
  }

  async function register(data: RegisterRequest) {
    const res = await authApi.register(data)
    const t = { accessToken: res.accessToken, refreshToken: res.refreshToken, user: res.user }
    setTokens(t)
    tokens.value = t
  }

  async function loginByWechatMp(code: string) {
    const res = await authApi.loginByWechatMp(code)
    const t = { accessToken: res.token.accessToken, refreshToken: res.token.refreshToken, user: res.token.user }
    setTokens(t)
    tokens.value = t
  }

  async function logout() {
    await authApi.logout()
    clearTokens()
    tokens.value = null
  }

  function updateAvatarUrl(avatarUrl: string) {
    if (tokens.value) {
      tokens.value = { ...tokens.value, user: { ...tokens.value.user, avatarUrl } }
      setTokens(tokens.value)
    }
  }

  async function uploadAvatar(file: File) {
    const stored = await fileApi.upload(file)
    await authApi.updateAvatar(stored.url)
    updateAvatarUrl(stored.url)
  }

  return { isLoggedIn, currentUser, isAdmin, isGuest, login, register, logout, uploadAvatar, loginByWechatMp }
})
