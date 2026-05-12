import { defineStore } from 'pinia'
import { ref } from 'vue'
import { notificationApi } from '../api/notification'
import type { Notification } from '../types'

export const useNotificationStore = defineStore('notification', () => {
  const items = ref<Notification[]>([])
  const unreadCount = ref(0)
  const loading = ref(false)

  async function fetchList() {
    loading.value = true
    try {
      const res = await notificationApi.list()
      items.value = res.items
      unreadCount.value = res.unreadCount
    } finally { loading.value = false }
  }

  async function fetchUnreadCount() {
    try {
      const res = await notificationApi.unreadCount()
      unreadCount.value = res.count
    } catch {}
  }

  async function markRead(id: number) {
    await notificationApi.markRead(id)
    const item = items.value.find(n => n.id === id)
    if (item) { item.isRead = true; unreadCount.value-- }
  }

  async function markAllRead() {
    await notificationApi.markAllRead()
    items.value.forEach(n => n.isRead = true)
    unreadCount.value = 0
  }

  return { items, unreadCount, loading, fetchList, fetchUnreadCount, markRead, markAllRead }
})
