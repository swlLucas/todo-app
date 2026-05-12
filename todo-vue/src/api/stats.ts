import { request } from './http'
import type { DashboardStats, StatsRange } from '@/types'

export const statsApi = {
  dashboard: (range: StatsRange = '30d') =>
    request<DashboardStats>(`/stats/dashboard?range=${range}`)
}
