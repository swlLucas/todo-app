import { request } from './http'
import type { DashboardStats } from '../types'

export const statsApi = {
  dashboard(range: string = '7d') {
    return request<DashboardStats>(`/stats/dashboard?range=${range}`)
  }
}
