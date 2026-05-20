<template>
  <div style="min-height:100vh;background:var(--bg);">
    <div class="container-fluid py-4 px-4" style="max-width:800px;">

      <!-- Navbar -->
      <nav class="navbar navbar-expand mb-4 px-4 py-3 rounded-3 glass-strong"
           style="border-radius:var(--radius-lg) !important;">
        <div class="d-flex align-items-center gap-2">
          <i class="bi bi-bell-fill fs-5" style="color:var(--accent);"></i>
          <span class="fw-semibold font-head" style="color:var(--ink);letter-spacing:.02em;">消息通知</span>
          <span v-if="store.unread > 0" class="badge rounded-pill ms-1" style="background:var(--accent);font-size:11px;">
            {{ store.unread }}
          </span>
        </div>
        <div class="ms-auto d-flex align-items-center gap-2">
          <button v-if="store.unread > 0" class="btn btn-outline-secondary btn-sm" @click="handleMarkAll">
            <i class="bi bi-check2-all me-1"></i>全部已读
          </button>
          <RouterLink to="/" class="btn btn-outline-secondary btn-sm">
            <i class="bi bi-list-check me-1"></i>任务
          </RouterLink>
        </div>
      </nav>

      <!-- Loading -->
      <div v-if="store.loading" class="text-center py-5" style="color:var(--ink-2);">
        <div class="spinner-border" role="status" style="color:var(--accent);"></div>
      </div>

      <!-- Empty -->
      <div v-else-if="store.items.length === 0" class="text-center py-5">
        <i class="bi bi-bell-slash" style="font-size:2.5rem;color:var(--ink-3);"></i>
        <p class="mt-3" style="color:var(--ink-2);">暂无通知消息</p>
      </div>

      <!-- Notification list -->
      <div v-else class="d-flex flex-column gap-2">
        <div v-for="n in store.items" :key="n.id"
             class="card glass-strong px-3 py-3 position-relative"
             :class="{ 'notif-unread': !n.isRead }"
             :style="!n.isRead ? 'border-left: 3px solid var(--accent);' : ''"
             style="border-radius:var(--radius);cursor:pointer;transition:all 0.15s ease;"
             @click="handleClick(n)">
          <div class="d-flex align-items-start gap-3">
            <!-- Icon by type -->
            <div class="notif-icon flex-shrink-0 d-flex align-items-center justify-content-center"
                 :style="{ background: iconBg(n.type), color: iconColor(n.type) }">
              <i :class="iconClass(n.type)"></i>
            </div>
            <div class="flex-grow-1 min-w-0">
              <div class="d-flex align-items-center gap-2 mb-1">
                <span class="fw-semibold" style="font-size:14px;color:var(--ink);">{{ n.title }}</span>
                <span v-if="!n.isRead" class="unread-dot"></span>
              </div>
              <p v-if="n.content" class="mb-1" style="font-size:13px;color:var(--ink-2);line-height:1.4;">{{ n.content }}</p>
              <span style="font-size:11px;color:var(--ink-3);font-family:var(--font-mono);">
                {{ fmtTime(n.createdAt) }}
              </span>
            </div>
            <!-- Mark read button -->
            <button v-if="!n.isRead" class="btn btn-sm flex-shrink-0"
                    style="color:var(--accent);padding:2px 6px;font-size:11px;"
                    @click.stop="handleMarkOne(n.id)">
              已读
            </button>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { useNotificationStore } from '@/stores/notification'
import type { NotificationItem } from '@/api/notification'

const store = useNotificationStore()
const router = useRouter()

onMounted(() => {
  store.fetchAll()
})

function fmtTime(ts: string) {
  const d = new Date(ts)
  const now = new Date()
  const diff = now.getTime() - d.getTime()
  const mins = Math.floor(diff / 60000)
  const hrs = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)
  if (mins < 1) return '刚刚'
  if (mins < 60) return `${mins} 分钟前`
  if (hrs < 24) return `${hrs} 小时前`
  if (days < 7) return `${days} 天前`
  return d.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
}

function iconBg(type: string) {
  const key = type.toUpperCase()
  const map: Record<string, string> = {
    TASK_REMINDER: 'rgba(37,99,235,0.1)',
    TASK_COMPLETED: 'rgba(16,185,129,0.1)',
    SYSTEM: 'rgba(124,58,237,0.1)',
    BULK_ACTION: 'rgba(245,158,11,0.1)',
  }
  return map[key] || 'rgba(107,114,128,0.1)'
}

function iconColor(type: string) {
  const key = type.toUpperCase()
  const map: Record<string, string> = {
    TASK_REMINDER: '#2563eb',
    TASK_COMPLETED: '#10b981',
    SYSTEM: '#7c3aed',
    BULK_ACTION: '#f59e0b',
  }
  return map[key] || '#6b7280'
}

function iconClass(type: string) {
  const key = type.toUpperCase()
  const map: Record<string, string> = {
    TASK_REMINDER: 'bi bi-alarm',
    TASK_COMPLETED: 'bi bi-check-circle',
    SYSTEM: 'bi bi-info-circle',
    BULK_ACTION: 'bi bi-list-task',
  }
  return map[key] || 'bi bi-bell'
}

async function handleClick(n: NotificationItem) {
  if (!n.isRead) await store.markRead(n.id)
  if (n.taskId) router.push('/')
}

async function handleMarkOne(id: number) {
  await store.markRead(id)
}

async function handleMarkAll() {
  await store.markAllRead()
}
</script>

<style scoped>
.notif-unread {
  position: relative;
}
.notif-unread:hover {
  border-color: var(--accent) !important;
  transform: translateX(2px);
}
.notif-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  font-size: 16px;
}
.unread-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--accent);
  flex-shrink: 0;
}

@media (max-width: 640px) {
  .notif-icon {
    width: 32px;
    height: 32px;
    border-radius: 8px;
    font-size: 14px;
  }

  .card.glass-strong {
    padding: 12px !important;
  }
}
</style>
