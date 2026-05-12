import { request } from './http'
import type { AuditLogPage } from '@/types'

export const auditApi = {
  list: (params?: { action?: string; userId?: number; page?: number; size?: number }) => {
    const q = new URLSearchParams()
    if (params?.action) q.set('action', params.action)
    if (params?.userId != null) q.set('userId', String(params.userId))
    if (params?.page != null) q.set('page', String(params.page))
    if (params?.size != null) q.set('size', String(params.size))
    const qs = q.toString()
    return request<AuditLogPage>(`/admin/audit-logs${qs ? '?' + qs : ''}`)
  },
}
