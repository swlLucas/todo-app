import { request } from './http'
import type { AdminBroadcastResult, AdminDashboardSummary, AdminUser } from '@/types'

export const adminApi = {
  listUsers: () =>
    request<AdminUser[]>('/admin/users'),

  dashboard: () =>
    request<AdminDashboardSummary>('/admin/dashboard'),

  updateRole: (userId: number, role: 'admin' | 'user' | 'guest') =>
    request<void>(`/admin/users/${userId}/role`, {
      method: 'PATCH',
      body: JSON.stringify({ role }),
    }),

  disableUser: (userId: number) =>
    request<void>(`/admin/users/${userId}/disable`, { method: 'PATCH' }),

  enableUser: (userId: number) =>
    request<void>(`/admin/users/${userId}/enable`, { method: 'PATCH' }),

  getRegistrationStatus: () =>
    request<{ open: boolean; inviteRequired: boolean }>('/admin/settings/registration'),

  setRegistrationStatus: (patch: { open?: boolean; inviteRequired?: boolean }) =>
    request<void>('/admin/settings/registration', {
      method: 'PATCH',
      body: JSON.stringify(patch),
    }),

  broadcast: (title: string, content: string) =>
    request<AdminBroadcastResult>('/admin/notifications/broadcast', {
      method: 'POST',
      body: JSON.stringify({ title, content }),
    }),
}
