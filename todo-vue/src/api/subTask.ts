import { request } from './http'
import type { SubTask } from '@/types'

export const subTaskApi = {
  listByTask: (taskId: number) =>
    request<SubTask[]>(`/sub-tasks/task/${taskId}`),

  create: (taskId: number, text: string) =>
    request<SubTask>(`/sub-tasks/task/${taskId}`, {
      method: 'POST',
      body: JSON.stringify({ text })
    }),

  toggle: (id: number) =>
    request<SubTask>(`/sub-tasks/${id}/toggle`, { method: 'PATCH' }),

  update: (id: number, text: string) =>
    request<SubTask>(`/sub-tasks/${id}`, {
      method: 'PUT',
      body: JSON.stringify({ text })
    }),

  delete: (id: number) =>
    request<null>(`/sub-tasks/${id}`, { method: 'DELETE' })
}
