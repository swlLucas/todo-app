import { request } from './http'
import type { Tag, TagSaveRequest } from '@/types'

export const tagApi = {
  list: () => request<Tag[]>('/tags'),

  create: (data: TagSaveRequest) =>
    request<Tag>('/tags', { method: 'POST', body: JSON.stringify(data) }),

  update: (id: number, data: TagSaveRequest) =>
    request<Tag>(`/tags/${id}`, { method: 'PUT', body: JSON.stringify(data) }),

  delete: (id: number) =>
    request<null>(`/tags/${id}`, { method: 'DELETE' })
}
