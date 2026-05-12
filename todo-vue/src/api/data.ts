import { request } from './http'
import type { JsonExport, ImportResult } from '@/types'

export const dataApi = {
  exportJson: () =>
    request<JsonExport>('/data/export/json'),

  importJson: (data: JsonExport) =>
    request<ImportResult>('/data/import/json', { method: 'POST', body: JSON.stringify(data) }),
}
