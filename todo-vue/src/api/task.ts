import { request } from './http'
import type {
  Task, TaskListResponse, TaskStats,
  CreateTaskRequest, UpdateTaskRequest, FilterType,
  BulkActionRequest
} from '@/types'

export const taskApi = {
  list: (filter: FilterType = 'all', page = 0, size = 100,
         startDate?: string, endDate?: string,
         keyword?: string, tagId?: number) => {
    const params = new URLSearchParams({
      filter, page: String(page), size: String(size)
    })
    if (startDate) params.append('startDate', startDate)
    if (endDate)   params.append('endDate', endDate)
    if (keyword)   params.append('keyword', keyword)
    if (tagId != null) params.append('tagId', String(tagId))
    return request<TaskListResponse>(`/tasks?${params}`)
  },

  dates: () => request<string[]>('/tasks/dates'),

  stats: () => request<TaskStats>('/tasks/stats'),

  get: (id: number) => request<Task>(`/tasks/${id}`),

  create: (data: CreateTaskRequest) =>
    request<Task>('/tasks', { method: 'POST', body: JSON.stringify(data) }),

  update: (id: number, data: UpdateTaskRequest) =>
    request<Task>(`/tasks/${id}`, { method: 'PUT', body: JSON.stringify(data) }),

  toggle: (id: number) =>
    request<Task>(`/tasks/${id}/toggle`, { method: 'PATCH' }),

  delete: (id: number) =>
    request<null>(`/tasks/${id}`, { method: 'DELETE' }),

  /** 撤销删除 */
  restore: (id: number) =>
    request<Task>(`/tasks/${id}/restore`, { method: 'POST' }),

  /** 复制到指定日期 */
  copy: (id: number, taskDate: string) =>
    request<Task>(`/tasks/${id}/copy`, {
      method: 'POST',
      body: JSON.stringify({ taskDate })
    }),

  /** 批量操作 */
  bulk: (req: BulkActionRequest) =>
    request<{ affected: number }>(`/tasks/bulk`, {
      method: 'POST',
      body: JSON.stringify(req)
    }),

  clearCompleted: () =>
    request<{ deleted: number }>('/tasks/completed', { method: 'DELETE' }),

  trash: () => request<Task[]>('/tasks/trash'),

  purgeTrash: () =>
    request<{ deleted: number }>('/tasks/trash/purge', { method: 'DELETE' }),

  reorder: (taskIds: number[]) =>
    request<null>('/tasks/reorder', {
      method: 'PATCH',
      body: JSON.stringify({ taskIds })
    }),

  dayStats: (date?: string) => {
    const params = date ? `?date=${date}` : ''
    return request<import('@/types').DayStats>(`/tasks/day-stats${params}`)
  },

  sportsStats: () =>
    request<import('@/types').DayStats>('/tasks/sports-stats'),

  /** 全文搜索（v3.8）*/
  search: (q: string, page = 0, size = 20) => {
    const params = new URLSearchParams({ q, page: String(page), size: String(size) })
    return request<import('@/types').SearchResult>(`/tasks/search?${params}`)
  },

  updateLinkedAnime: (taskId: number, data: { currentEp?: number; siteUrl?: string }) =>
    request<import('@/types').Task>(`/tasks/${taskId}/linked-anime`, {
      method: 'PATCH',
      body: JSON.stringify(data)
    })
}
