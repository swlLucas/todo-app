import { request } from './http'
import type { ApiResponse } from '@/types'

export interface NotificationItem {
  id: number
  userId: number
  type: string
  title: string
  content: string
  taskId?: number
  isRead: boolean
  createdAt: string
}

export const notificationApi = {
  list: () => request<NotificationItem[]>('/notifications'),

  unreadCount: () => request<{ count: number }>('/notifications/unread-count'),

  markRead: (id: number) => request<void>(`/notifications/${id}/read`, { method: 'PUT' }),

  markAllRead: () => request<void>('/notifications/read-all', { method: 'PUT' }),
}
