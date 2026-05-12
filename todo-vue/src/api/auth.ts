import { request } from './http'
import type { TokenResponse, LoginRequest, RegisterRequest, User, ForgotPasswordResponse } from '@/types'

export const authApi = {
  login: (data: LoginRequest) =>
    request<TokenResponse>('/auth/login', { method: 'POST', body: JSON.stringify(data) }),

  register: (data: RegisterRequest) =>
    request<TokenResponse>('/auth/register', { method: 'POST', body: JSON.stringify(data) }),

  logout: () =>
    request<null>('/auth/logout', { method: 'POST' }).catch(() => null),

  updateAvatar: (avatarUrl: string) =>
    request<User>('/auth/avatar', { method: 'PATCH', body: JSON.stringify({ avatarUrl }) }),

  forgotPassword: (email: string) =>
    request<ForgotPasswordResponse>('/auth/forgot-password', { method: 'POST', body: JSON.stringify({ email }) }),

  resetPassword: (token: string, password: string) =>
    request<null>('/auth/reset-password', { method: 'POST', body: JSON.stringify({ token, password }) }),

  /** 公众号网页授权登录 */
  loginByWechatMp: (code: string) =>
    request<{ token: TokenResponse; newUser: boolean }>('/auth/wechat-mp-login', { method: 'POST', body: JSON.stringify({ code }) }),
}
