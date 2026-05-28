import type { ApiResponse, TokenStore, User } from '@/types'

const BASE      = '/api'
const TOKEN_KEY = 'todo_tokens'
const ACTIVE_KEY = 'todo_last_active'
const IDLE_LIMIT = 2 * 60 * 60 * 1000  // 2小时（毫秒）

export const AUTH_SERVER: string =
  (import.meta.env.VITE_AUTH_SERVER_URL as string | undefined) ?? 'http://localhost:9000'

/** auth-server 原始 TokenResponse 结构（roles 为数组） */
interface AuthServerTokenResponse {
  accessToken: string
  refreshToken: string
  expiresIn: number
  user: { id: number; username: string; email: string | null; avatarUrl: string | null; roles: string[] }
}

/** 将 auth-server 的 token 响应适配为 toDo 内部的 TokenStore 格式 */
export function adaptAuthToken(r: AuthServerTokenResponse): TokenStore {
  const roles = r.user.roles ?? []
  const role: User['role'] = roles.includes('admin') ? 'admin'
    : roles.includes('user') ? 'user'
    : 'guest'
  return {
    accessToken: r.accessToken,
    refreshToken: r.refreshToken,
    user: {
      id: r.user.id,
      username: r.user.username,
      email: r.user.email ?? '',
      avatarUrl: r.user.avatarUrl ?? undefined,
      role,
    },
  }
}

// -------- Token 持久化（localStorage）--------

export function getTokens(): TokenStore | null {
  // 检查是否超过 2 小时未活跃
  const lastActive = localStorage.getItem(ACTIVE_KEY)
  if (lastActive) {
    const elapsed = Date.now() - parseInt(lastActive, 10)
    if (elapsed > IDLE_LIMIT) {
      // 超时，清除登录状态
      clearTokens()
      return null
    }
  }
  const raw = localStorage.getItem(TOKEN_KEY)
  return raw ? JSON.parse(raw) : null
}

export function setTokens(tokens: TokenStore): void {
  localStorage.setItem(TOKEN_KEY, JSON.stringify(tokens))
  touchActive()
}

export function clearTokens(): void {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(ACTIVE_KEY)
}

/** 更新最后活跃时间（每次有效请求时调用） */
export function touchActive(): void {
  localStorage.setItem(ACTIVE_KEY, String(Date.now()))
}

// -------- Token 刷新 --------

async function tryRefresh(refreshToken: string): Promise<boolean> {
  try {
    const res = await fetch(`${AUTH_SERVER}/auth/refresh`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'Cache-Control': 'no-cache' },
      body: JSON.stringify({ refreshToken }),
    })
    if (!res.ok) return false
    const data = await res.json()
    setTokens(adaptAuthToken(data))
    return true
  } catch {}
  return false
}

// -------- 统一请求 --------

export async function request<T>(
  path: string,
  options: RequestInit = {},
  isRetry = false
): Promise<T> {
  const isPublic = path.startsWith('/auth/login') || path.startsWith('/auth/register')
    || path.startsWith('/auth/forgot-password') || path.startsWith('/auth/reset-password')
    || path.startsWith('/auth/wechat-mp-login')
  const tokens   = isPublic ? null : getTokens()

  if (!isPublic && !tokens) {
    window.location.href = '/login'
    throw new Error('未登录')
  }

  const isFormData = options.body instanceof FormData
  const headers: Record<string, string> = {
    'Cache-Control': 'no-cache',
    'Pragma': 'no-cache',
    ...(tokens ? { Authorization: `Bearer ${tokens.accessToken}` } : {}),
    ...(options.headers as Record<string, string>)
  }
  if (!isFormData && options.body && !headers['Content-Type']) {
    headers['Content-Type'] = 'application/json'
  }

  const res = await fetch(`${BASE}${path}`, { ...options, headers })

  // 每次成功请求都更新活跃时间
  if (res.ok || res.status === 401) touchActive()

  // 401 自动续期
  if (res.status === 401 && !isRetry && tokens?.refreshToken) {
    const ok = await tryRefresh(tokens.refreshToken)
    if (ok) return request<T>(path, options, true)
    clearTokens()
    window.location.href = '/login'
    throw new Error('登录已过期')
  }

  if (res.status === 204) return null as T

  let data: ApiResponse<T>
  try {
    data = await res.json()
  } catch {
    if (res.ok || res.status === 304) return null as T
    throw new Error(`请求失败 (${res.status})`)
  }

  if (data.code !== 200) throw new Error(data.message || `请求失败 (${res.status})`)

  // 请求成功，刷新活跃时间
  touchActive()
  return data.data
}
