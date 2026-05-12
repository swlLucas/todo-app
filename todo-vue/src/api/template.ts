import { request } from './http'
import type { TaskTemplate, TemplateSaveRequest, GenerateResult } from '@/types'

export const templateApi = {
  list: () =>
    request<TaskTemplate[]>('/templates'),

  create: (data: TemplateSaveRequest) =>
    request<TaskTemplate>('/templates', { method: 'POST', body: JSON.stringify(data) }),

  update: (id: number, data: TemplateSaveRequest) =>
    request<TaskTemplate>(`/templates/${id}`, { method: 'PUT', body: JSON.stringify(data) }),

  delete: (id: number) =>
    request<null>(`/templates/${id}`, { method: 'DELETE' }),

  generate: (id: number, taskDate?: string) => {
    const params = taskDate ? `?taskDate=${taskDate}` : ''
    return request<GenerateResult>(`/templates/${id}/generate${params}`, { method: 'POST' })
  },

  generateToday: () =>
    request<GenerateResult>('/templates/generate-today', { method: 'POST' }),
}
