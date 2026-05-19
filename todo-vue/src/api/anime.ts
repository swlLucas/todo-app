import { request } from './http'
import type {
  Anime, AnimeGroupedResponse, AnimeSaveRequest, WatchOneResponse
} from '@/types'

export const animeApi = {
  list: () => request<AnimeGroupedResponse>('/animes'),

  search: (keyword: string) =>
    request<import('@/types').Anime[]>(`/animes/search?keyword=${encodeURIComponent(keyword)}`),

  today: () =>
    request<import('@/types').Anime | null>('/animes/today').catch(() => null),

  listCompleted: () => request<import('@/types').Anime[]>('/animes/completed'),

  listByWeekday: (weekday: number) =>
    request<Anime[]>(`/animes/weekday/${weekday}`),

  create: (data: AnimeSaveRequest) =>
    request<Anime>('/animes', { method: 'POST', body: JSON.stringify(data) }),

  update: (id: number, data: AnimeSaveRequest) =>
    request<Anime>(`/animes/${id}`, { method: 'PUT', body: JSON.stringify(data) }),

  updateProgress: (id: number, currentEp: number) =>
    request<Anime>(`/animes/${id}/progress`, {
      method: 'PATCH',
      body: JSON.stringify({ currentEp })
    }),

  /** B2 一键看完一话：+1 + 自动建任务 + 可能触发归档 */
  watchOne: (id: number) =>
    request<WatchOneResponse>(`/animes/${id}/watch-one`, { method: 'POST' }),

  delete: (id: number) =>
    request<null>(`/animes/${id}`, { method: 'DELETE' }),

  addAsTask: (id: number, taskDate?: string) => {
    const params = taskDate ? `?taskDate=${taskDate}` : ''
    return request<import('@/types').Task>(`/animes/${id}/add-task${params}`, { method: 'POST' })
  },
}
