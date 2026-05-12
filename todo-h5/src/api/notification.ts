import { request } from './http'
import type { Notification, NotificationListResponse } from '../types'

export const notificationApi = {
  list() {
    return request<NotificationListResponse>('/notifications')
  },
  unreadCount() {
    return request<{ count: number }>('/notifications/unread-count')
  },
  markRead(id: number) {
    return request<void>(`/notifications/${id}/read`, { method: 'PUT' })
  },
  markAllRead() {
    return request<void>('/notifications/read-all', { method: 'PUT' })
  }
}
