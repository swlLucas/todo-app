import { defineStore } from 'pinia'
import { ref } from 'vue'
import { notificationApi, type NotificationItem } from '@/api/notification'

export const useNotificationStore = defineStore('notification', () => {
  const items = ref<NotificationItem[]>([])
  const unread = ref(0)
  const loading = ref(false)

  async function fetchAll() {
    loading.value = true
    try {
      items.value = await notificationApi.list()
      unread.value = items.value.filter(n => !n.isRead).length
    } finally {
      loading.value = false
    }
  }

  async function fetchUnreadCount() {
    try {
      const data = await notificationApi.unreadCount()
      unread.value = data.count
    } catch { /* ignore */ }
  }

  async function markRead(id: number) {
    await notificationApi.markRead(id)
    const n = items.value.find(x => x.id === id)
    if (n && !n.isRead) {
      n.isRead = true
      unread.value = Math.max(0, unread.value - 1)
    }
  }

  async function markAllRead() {
    await notificationApi.markAllRead()
    items.value.forEach(n => { n.isRead = true })
    unread.value = 0
  }

  function prepend(n: NotificationItem) {
    items.value.unshift(n)
    unread.value++
  }

  return { items, unread, loading, fetchAll, fetchUnreadCount, markRead, markAllRead, prepend }
})
