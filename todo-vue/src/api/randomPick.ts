import { request } from './http'

export interface RandomPickItem {
  id: number
  userId: number
  code: string
  picked: boolean
  createdAt: string
  updatedAt: string
}

export interface RandomPickPool {
  items: RandomPickItem[]
  total: number
  remaining: number
}

export interface RandomPickResult {
  item: RandomPickItem
  remaining: number
}

export const randomPickApi = {
  list: () => request<RandomPickPool>('/random-picks'),

  save: (input: string) =>
    request<RandomPickPool>('/random-picks', {
      method: 'POST',
      body: JSON.stringify({ input }),
    }),

  pick: () =>
    request<RandomPickResult>('/random-picks/pick', { method: 'POST' }),

  refresh: () =>
    request<RandomPickPool>('/random-picks/refresh', { method: 'POST' }),
}
