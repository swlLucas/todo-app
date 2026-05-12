const STORAGE_KEY = 'todo_h5_tokens'
const API_BASE = '/api'

function getTokens(): TokenStore | null {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (!raw) return null
    const tokens = JSON.parse(raw) as TokenStore
    const lastActive = localStorage.getItem('todo_h5_last_active')
    if (lastActive) {
      const elapsed = Date.now() - Number(lastActive)
      if (elapsed > 7200000) { // 2h idle
        localStorage.removeItem(STORAGE_KEY)
        return null
      }
    }
    return tokens
  } catch { return null }
}

function saveTokens(t: TokenStore) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(t))
  localStorage.setItem('todo_h5_last_active', String(Date.now()))
}

function clearTokens() {
  localStorage.removeItem(STORAGE_KEY)
  localStorage.removeItem('todo_h5_last_active')
}

const PUBLIC_PATHS = ['/auth/login', '/auth/register', '/auth/forgot-password', '/auth/reset-password', '/auth/wechat-mp-login', '/auth/wechat-login']

export async function request<T>(path: string, options: RequestInit = {}, isRetry = false): Promise<T> {
  const tokens = getTokens()
  const headers: Record<string, string> = { 'Cache-Control': 'no-cache' }

  if (options.body && typeof options.body === 'string') {
    headers['Content-Type'] = 'application/json'
  }

  const isPublic = PUBLIC_PATHS.some(p => path.startsWith(p))
  if (!isPublic && tokens) {
    headers['Authorization'] = `Bearer ${tokens.accessToken}`
  }

  const resp = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers: { ...headers, ...(options.headers as Record<string, string> || {}) }
  })

  if (resp.status === 401 && !isRetry && tokens) {
    const refreshed = await tryRefresh(tokens.refreshToken)
    if (refreshed) {
      return request<T>(path, options, true)
    }
    clearTokens()
    window.location.hash = '#/auth'
    throw new Error('登录已过期')
  }

  // 解析响应体，处理非 JSON 的情况
  let json: ApiResponse<T>
  try {
    json = await resp.json()
  } catch {
    if (!resp.ok) {
      throw new Error(`服务器错误 (${resp.status})，请确认后端服务已启动`)
    }
    throw new Error('服务器返回无效数据，请稍后重试')
  }

  if (json.code !== 200) {
    throw new Error(json.message || '请求失败')
  }
  localStorage.setItem('todo_h5_last_active', String(Date.now()))
  return json.data
}

async function tryRefresh(refreshToken: string): Promise<boolean> {
  try {
    const resp = await fetch(`${API_BASE}/auth/refresh`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ refreshToken })
    })
    if (!resp.ok) return false
    const json = await resp.json()
    if (json.code === 200 && json.data) {
      saveTokens(json.data)
      return true
    }
    return false
  } catch { return false }
}

export { getTokens, saveTokens, clearTokens, API_BASE }

import type { TokenStore, ApiResponse } from '../types'
