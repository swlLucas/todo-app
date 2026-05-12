import { request } from './http'
import type { InviteCode, GenerateInviteRequest } from '@/types'

export const inviteCodeApi = {
  list: () =>
    request<InviteCode[]>('/admin/invite-codes'),

  generate: (req: GenerateInviteRequest) =>
    request<InviteCode[]>('/admin/invite-codes/generate', {
      method: 'POST',
      body: JSON.stringify(req),
    }),

  revoke: (id: number) =>
    request<void>(`/admin/invite-codes/${id}`, { method: 'DELETE' }),
}
