import { onUnmounted } from 'vue'
import { getTokens, request } from '@/api/http'
import { useTaskStore } from '@/stores/task'
import { useAnimeStore } from '@/stores/anime'
import { useNotificationStore } from '@/stores/notification'

const BASE = '/api'
const RECONNECT_DELAY = 5000

let globalEs: EventSource | null = null
let reconnectTimer: ReturnType<typeof setTimeout> | null = null
let active = false
let connecting = false

function clearReconnect() {
  if (reconnectTimer) { clearTimeout(reconnectTimer); reconnectTimer = null }
}

function disconnect() {
  clearReconnect()
  if (globalEs) { globalEs.close(); globalEs = null }
  active = false
}

async function connect() {
  const tokens = getTokens()
  if (!tokens?.accessToken) return
  if (globalEs && globalEs.readyState !== EventSource.CLOSED) return
  if (connecting) return

  active = true
  connecting = true
  let ticket: string
  try {
    ticket = (await request<{ ticket: string }>('/sse/ticket')).ticket
  } catch {
    connecting = false
    return
  }
  connecting = false
  if (!active) return

  const url = `${BASE}/sse/stream?ticket=${encodeURIComponent(ticket)}`
  const es = new EventSource(url)
  globalEs = es

  es.addEventListener('connected', () => {
    clearReconnect()
  })

  es.addEventListener('task:created', () => {
    const taskStore = useTaskStore()
    taskStore.fetchTasks()
    taskStore.fetchDates()
  })

  es.addEventListener('task:updated', () => {
    useTaskStore().fetchTasks()
  })

  es.addEventListener('task:deleted', () => {
    const taskStore = useTaskStore()
    taskStore.fetchTasks()
    taskStore.fetchDates()
  })

  es.addEventListener('task:bulk', () => {
    const taskStore = useTaskStore()
    taskStore.fetchTasks()
    taskStore.fetchDates()
  })

  es.addEventListener('anime:updated', () => {
    useAnimeStore().fetchAll()
  })

  es.addEventListener('notification', () => {
    useNotificationStore().fetchUnreadCount()
  })

  es.onerror = () => {
    es.close()
    if (globalEs === es) globalEs = null
    if (active) {
      clearReconnect()
      reconnectTimer = setTimeout(connect, RECONNECT_DELAY)
    }
  }
}

export function useSync() {
  onUnmounted(() => {
    // 仅在最后一个 consumer 卸载时才断开（App.vue 全局使用时实际上不会触发）
  })

  return { connect, disconnect }
}

export { connect as startSync, disconnect as stopSync }
