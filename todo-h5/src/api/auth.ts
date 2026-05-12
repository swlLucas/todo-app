import { request } from './http'
import type { TokenResponse, WxMpLoginRequest, WxMpLoginResponse } from '../types'

export const authApi = {
  login(username: string, password: string) {
    return request<TokenResponse>('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password })
    })
  },
  loginByWechatMp(code: string, state?: string) {
    return request<WxMpLoginResponse>('/auth/wechat-mp-login', {
      method: 'POST',
      body: JSON.stringify({ code, state } as WxMpLoginRequest)
    })
  },
  me() {
    return request<{ id: number; username: string; email: string; avatarUrl?: string; role: string }>('/auth/me')
  },
  logout() {
    return request<void>('/auth/logout', { method: 'POST' })
  }
}
