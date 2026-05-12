import { request } from './http'
import type { Task, TaskListResponse, TaskStats, CreateTaskRequest, UpdateTaskRequest, DayStats, FilterType } from '../types'

export const taskApi = {
  list(params: { date?: string; page?: number; size?: number; filter?: FilterType; keyword?: string; tagId?: number }) {
    const search = new URLSearchParams()
    if (params.date) search.set('date', params.date)
    if (params.page) search.set('page', String(params.page))
    if (params.size) search.set('size', String(params.size || 20))
    if (params.filter && params.filter !== 'all') search.set('filter', params.filter)
    if (params.keyword) search.set('keyword', params.keyword)
    if (params.tagId) search.set('tagId', String(params.tagId))
    return request<TaskListResponse>(`/tasks?${search.toString()}`)
  },
  get(id: number) {
    return request<Task>(`/tasks/${id}`)
  },
  create(data: CreateTaskRequest) {
    return request<Task>('/tasks', { method: 'POST', body: JSON.stringify(data) })
  },
  update(id: number, data: UpdateTaskRequest) {
    return request<Task>(`/tasks/${id}`, { method: 'PUT', body: JSON.stringify(data) })
  },
  toggle(id: number) {
    return request<Task>(`/tasks/${id}/toggle`, { method: 'PATCH' })
  },
  remove(id: number) {
    return request<void>(`/tasks/${id}`, { method: 'DELETE' })
  },
  stats() {
    return request<TaskStats>('/tasks/stats')
  },
  dayStats(date: string) {
    return request<DayStats>(`/tasks/day-stats?date=${date}`)
  },
  dates() {
    return request<string[]>('/tasks/dates')
  }
}
