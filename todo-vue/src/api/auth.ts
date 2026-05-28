import { request, AUTH_SERVER, adaptAuthToken, getTokens } from './http'
import type { TokenStore, TokenResponse, LoginRequest, RegisterRequest, User, ForgotPasswordResponse, WechatBindingStatus } from '@/types'

async function authServerPost(path: string, body: unknown, token?: string): Promise<Response> {
  const headers: Record<string, string> = { 'Content-Type': 'application/json' }
  if (token) headers['Authorization'] = `Bearer ${token}`
  return fetch(`${AUTH_SERVER}${path}`, { method: 'POST', headers, body: JSON.stringify(body) })
}

async function requireOk(res: Response): Promise<unknown> {
  const text = await res.text()
  const data = text ? JSON.parse(text) : null
  if (!res.ok) throw new Error((data as { message?: string })?.message ?? `HTTP ${res.status}`)
  return data
}

export const authApi = {
  login: async (data: LoginRequest): Promise<TokenStore> => {
    const res = await authServerPost('/auth/login', { ...data, appCode: 'todo' })
    return adaptAuthToken(await requireOk(res) as Parameters<typeof adaptAuthToken>[0])
  },

  register: async (data: RegisterRequest): Promise<TokenStore> => {
    const res = await authServerPost('/auth/register', { ...data, appCode: 'todo' })
    return adaptAuthToken(await requireOk(res) as Parameters<typeof adaptAuthToken>[0])
  },

  logout: async (): Promise<null> => {
    const token = getTokens()?.accessToken
    if (token) {
      await authServerPost('/auth/logout', {}, token).catch(() => null)
    }
    return null
  },

  updateAvatar: (avatarUrl: string) =>
    request<User>('/auth/avatar', { method: 'PATCH', body: JSON.stringify({ avatarUrl }) }),

  forgotPassword: (email: string) =>
    request<ForgotPasswordResponse>('/auth/forgot-password', { method: 'POST', body: JSON.stringify({ email }) }),

  resetPassword: (token: string, password: string) =>
    request<null>('/auth/reset-password', { method: 'POST', body: JSON.stringify({ token, password }) }),

  changePassword: (oldPassword: string, newPassword: string) =>
    request<null>('/auth/change-password', { method: 'POST', body: JSON.stringify({ oldPassword, newPassword }) }),

  /** 公众号网页授权登录 */
  loginByWechatMp: (code: string) =>
    request<{ token: TokenResponse; newUser: boolean }>('/auth/wechat-mp-login', { method: 'POST', body: JSON.stringify({ code }) }),

  wechatBindingStatus: () =>
    request<WechatBindingStatus>('/auth/wechat/binding-status'),

  bindWechat: (code: string) =>
    request<null>('/auth/wechat-bind', { method: 'POST', body: JSON.stringify({ code }) }),

  unbindWechat: () =>
    request<null>('/auth/wechat-unbind', { method: 'POST' }),
}
