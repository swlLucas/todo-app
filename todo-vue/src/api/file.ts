import { request } from './http'

export interface StoredFile {
  url: string
  filename: string
  size: number
}

export const fileApi = {
  upload: (file: File) => {
    const form = new FormData()
    form.append('file', file)
    return request<StoredFile>('/files/upload', { method: 'POST', body: form })
  },

  presign: (url: string) =>
    request<{ url: string }>('/files/presign', {
      method: 'POST',
      body: JSON.stringify({ url }),
    })
}
