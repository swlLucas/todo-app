<template>
  <nav class="masthead glass-strong">
    <div class="mh-brand">
      <div class="mh-logo-mark">
        <div class="mh-logo-dot"></div>
        <div class="mh-logo-ring"></div>
      </div>
      <span class="mh-logo-text font-head">TASKS</span>
    </div>

    <div class="mh-divider"></div>

    <div class="mh-date">
      <svg width="16" height="16" fill="currentColor" viewBox="0 0 16 16" style="opacity:.4;flex-shrink:0;margin-right:6px;"><path d="M14 0H2a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V2a2 2 0 0 0-2-2zM1 3.857C1 3.384 1.384 3 1.857 3h12.286c.473 0 .857.384.857.857v.857H1v-.857zM15 14a1 1 0 0 1-1 1H2a1 1 0 0 1-1-1V6h14v8z"/></svg>
      <span class="mh-date-text">{{ dateStr }}</span>
    </div>

    <div class="mh-spacer"></div>

    <div class="mh-actions">
      <span class="mh-user-chip" :title="'当前用户: ' + username">
        <span class="mh-user-avatar">{{ username.charAt(0).toUpperCase() }}</span>
        <span class="mh-user-name d-none d-sm-inline">{{ username }}</span>
      </span>

      <RouterLink to="/notifications" class="mh-btn mh-btn-notif">
        <svg width="16" height="16" fill="currentColor" viewBox="0 0 16 16"><path d="M8 16a2 2 0 0 0 2-2H6a2 2 0 0 0 2 2zm.995-14.901a1 1 0 1 0-1.99 0A5.002 5.002 0 0 0 3 6c0 1.098-.5 6-2 7h14c-1.5-1-2-5.902-2-7 0-2.42-1.72-4.44-4.005-4.901z"/></svg>
        <span class="d-none d-md-inline ms-1">通知</span>
        <span v-if="notifStore.unread > 0" class="notif-badge">{{ notifStore.unread > 99 ? '99+' : notifStore.unread }}</span>
      </RouterLink>

      <RouterLink to="/calendar" class="mh-btn">
        <svg width="16" height="16" fill="currentColor" viewBox="0 0 16 16"><path d="M14 0H2a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V2a2 2 0 0 0-2-2zM1 3.857C1 3.384 1.384 3 1.857 3h12.286c.473 0 .857.384.857.857v.857H1v-.857zM15 14a1 1 0 0 1-1 1H2a1 1 0 0 1-1-1V6h14v8z"/></svg>
        <span class="d-none d-md-inline ms-1">日历</span>
      </RouterLink>

      <RouterLink to="/stats" class="mh-btn">
        <svg width="16" height="16" fill="currentColor" viewBox="0 0 16 16"><path fill-rule="evenodd" d="M11 2a1 1 0 0 1 1-1h2a1 1 0 0 1 1 1v12h.5a.5.5 0 0 1 0 1H.5a.5.5 0 0 1 0-1H1v-3a1 1 0 0 1 1-1h2a1 1 0 0 1 1 1v3h1V7a1 1 0 0 1 1-1h2a1 1 0 0 1 1 1v7h1V2zm1 12h2V2h-2v12zm-3 0V7H7v7h2zm-5 0v-3H2v3h2z"/></svg>
        <span class="d-none d-md-inline ms-1">统计</span>
      </RouterLink>

      <RouterLink to="/docs" class="mh-btn" title="API 文档">
        <svg width="16" height="16" fill="currentColor" viewBox="0 0 16 16"><path d="M10.478 1.647a.5.5 0 1 0-.956-.294l-4 13a.5.5 0 0 0 .956.294l4-13zM4.854 4.146a.5.5 0 0 1 0 .708L1.707 8l3.147 3.146a.5.5 0 0 1-.708.708l-3.5-3.5a.5.5 0 0 1 0-.708l3.5-3.5a.5.5 0 0 1 .708 0zm6.292 0a.5.5 0 0 0 0 .708L14.293 8l-3.147 3.146a.5.5 0 0 0 .708.708l3.5-3.5a.5.5 0 0 0 0-.708l-3.5-3.5a.5.5 0 0 0-.708 0z"/></svg>
        <span class="d-none d-lg-inline ms-1">API</span>
      </RouterLink>

      <RouterLink v-if="isAdmin" to="/admin" class="mh-btn mh-btn-admin">
        <svg width="16" height="16" fill="currentColor" viewBox="0 0 16 16"><path fill-rule="evenodd" d="M8 0c-.69 0-1.843.265-2.928.56-1.11.3-2.229.655-2.887.87a1.54 1.54 0 0 0-1.044 1.262c-.596 4.477.787 7.795 2.465 9.99a11.777 11.777 0 0 0 2.517 2.453c.386.273.744.482 1.048.625.28.132.581.24.829.24s.548-.108.829-.24a7.159 7.159 0 0 0 1.048-.625 11.777 11.777 0 0 0 2.517-2.453c1.678-2.195 3.061-5.513 2.465-9.99a1.541 1.541 0 0 0-1.044-1.263 62.467 62.467 0 0 0-2.887-.87C9.843.266 8.69 0 8 0zm2.146 5.146a.5.5 0 0 1 .708.708l-3 3a.5.5 0 0 1-.708 0l-1.5-1.5a.5.5 0 1 1 .708-.708L7.5 7.793l2.646-2.647z"/></svg>
        <span class="d-none d-md-inline ms-1">管理</span>
      </RouterLink>

      <button class="mh-btn" @click="themeStore.toggle()" :title="themeStore.theme === 'dark' ? '切换到亮色模式' : '切换到暗色模式'">
        <svg v-if="themeStore.theme === 'dark'" width="16" height="16" fill="currentColor" viewBox="0 0 16 16"><path d="M8 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8zM8 0a.5.5 0 0 1 .5.5v2a.5.5 0 0 1-1 0v-2A.5.5 0 0 1 8 0zm0 13a.5.5 0 0 1 .5.5v2a.5.5 0 0 1-1 0v-2A.5.5 0 0 1 8 13zm8-5a.5.5 0 0 1-.5.5h-2a.5.5 0 0 1 0-1h2a.5.5 0 0 1 .5.5zM3 8a.5.5 0 0 1-.5.5h-2a.5.5 0 0 1 0-1h2A.5.5 0 0 1 3 8zm10.657-5.657a.5.5 0 0 1 0 .707l-1.414 1.415a.5.5 0 1 1-.708-.708l1.414-1.414a.5.5 0 0 1 .708 0zm-9.193 9.193a.5.5 0 0 1 0 .707L3.05 13.657a.5.5 0 0 1-.708-.707l1.414-1.414a.5.5 0 0 1 .707 0zm9.193 2.121a.5.5 0 0 1-.707 0l-1.414-1.414a.5.5 0 0 1 .707-.707l1.414 1.414a.5.5 0 0 1 0 .707zM4.464 4.465a.5.5 0 0 1-.707 0L2.343 3.05a.5.5 0 1 1 .708-.707l1.414 1.414a.5.5 0 0 1 0 .708z"/></svg>
        <svg v-else width="16" height="16" fill="currentColor" viewBox="0 0 16 16"><path d="M6 .278a.768.768 0 0 1 .08.858 7.208 7.208 0 0 0-.878 3.46c0 4.021 3.278 7.277 7.318 7.277.527 0 1.04-.055 1.533-.16a.787.787 0 0 1 .81.316.733.733 0 0 1-.031.893A8.349 8.349 0 0 1 8.344 16C3.734 16 0 12.286 0 7.71 0 4.266 2.114 1.312 5.124.06A.752.752 0 0 1 6 .278z"/></svg>
      </button>

      <button class="mh-btn mh-btn-logout" @click="$emit('logout')" title="退出登录">
        <svg width="16" height="16" fill="currentColor" viewBox="0 0 16 16"><path fill-rule="evenodd" d="M10 12.5a.5.5 0 0 1-.5.5h-8a.5.5 0 0 1-.5-.5v-9a.5.5 0 0 1 .5-.5h8a.5.5 0 0 1 .5.5v2a.5.5 0 0 0 1 0v-2A1.5 1.5 0 0 0 9.5 2h-8A1.5 1.5 0 0 0 0 3.5v9A1.5 1.5 0 0 0 1.5 14h8a1.5 1.5 0 0 0 1.5-1.5v-2a.5.5 0 0 0-1 0v2z"/><path fill-rule="evenodd" d="M15.854 8.354a.5.5 0 0 0 0-.708l-3-3a.5.5 0 0 0-.708.708L14.293 7.5H5.5a.5.5 0 0 0 0 1h8.793l-2.147 2.146a.5.5 0 0 0 .708.708l3-3z"/></svg>
      </button>
    </div>
  </nav>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import { useThemeStore } from '@/stores/theme'
import { useNotificationStore } from '@/stores/notification'

defineProps<{ username: string; isAdmin?: boolean }>()
defineEmits<{ logout: [] }>()

const themeStore = useThemeStore()
const notifStore = useNotificationStore()

onMounted(() => {
  notifStore.fetchUnreadCount()
})

const dateStr = computed(() =>
  new Date().toLocaleDateString('zh-CN', {
    year: 'numeric', month: 'long', day: 'numeric', weekday: 'long'
  })
)
</script>

<style scoped>
.masthead {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 18px;
  margin-bottom: 28px;
  border-radius: var(--radius-lg, 16px);
  position: relative;
  overflow: hidden;
}

/* Subtle top edge glow */
.masthead::after {
  content: '';
  position: absolute;
  top: 0; left: 15%; right: 15%;
  height: 1px;
  background: linear-gradient(90deg, transparent, var(--accent), transparent);
  opacity: 0.3;
  pointer-events: none;
}

/* ── Brand ──────────────────────────────────── */
.mh-brand {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.mh-logo-mark {
  position: relative;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.mh-logo-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--accent);
  z-index: 1;
  animation: mh-pulse 2.8s ease-in-out infinite;
}

.mh-logo-ring {
  position: absolute;
  inset: 0;
  border-radius: 50%;
  border: 1.5px solid var(--accent);
  opacity: 0.25;
  animation: mh-ring 2.8s ease-in-out infinite;
}

@keyframes mh-pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50%      { opacity: 0.6; transform: scale(0.85); }
}

@keyframes mh-ring {
  0%, 100% { transform: scale(1); opacity: 0.25; }
  50%      { transform: scale(1.25); opacity: 0.1; }
}

.mh-logo-text {
  font-weight: 800;
  font-size: 15px;
  letter-spacing: 0.2em;
  color: var(--ink);
}

/* ── Divider ───────────────────────────────── */
.mh-divider {
  width: 1px;
  height: 20px;
  background: var(--border-h);
  flex-shrink: 0;
}

/* ── Date ────────────────────────────────────── */
.mh-date {
  flex-shrink: 0;
}

.mh-date-text {
  font-size: 12px;
  color: var(--ink-2);
  font-family: var(--font-mono);
  letter-spacing: 0.03em;
}

/* ── Spacer ──────────────────────────────────── */
.mh-spacer {
  flex: 1;
}

/* ── Actions ─────────────────────────────────── */
.mh-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

/* User chip */
.mh-user-chip {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 3px 10px 3px 3px;
  border-radius: 99px;
  background: var(--accent-soft);
  border: 1px solid var(--border);
  font-size: 12px;
  color: var(--ink-2);
  cursor: default;
}

.mh-user-avatar {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  background: var(--accent);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: var(--font-mono);
  font-size: 10px;
  font-weight: 600;
  flex-shrink: 0;
}

.mh-user-name {
  font-family: var(--font-mono);
  font-size: 11px;
  letter-spacing: 0.02em;
  color: var(--ink-2);
}

/* Buttons */
.mh-btn {
  display: flex;
  align-items: center;
  padding: 6px 12px;
  border-radius: var(--radius-sm, 6px);
  font-size: 12px;
  color: var(--ink-2);
  border: 1px solid transparent;
  background: transparent;
  text-decoration: none;
  cursor: pointer;
  font-family: var(--font-ui);
  transition: all 0.2s ease;
}

.mh-btn:hover {
  background: var(--accent-soft);
  color: var(--accent);
  border-color: var(--border);
}

.mh-btn-admin {
  color: var(--accent);
}

.mh-btn-logout {
  padding: 6px 8px;
  color: var(--ink-3);
}

.mh-btn-logout:hover {
  color: var(--red) !important;
  background: rgba(220,38,38,0.06) !important;
  border-color: rgba(220,38,38,0.15) !important;
}

/* Notification badge */
.mh-btn-notif {
  position: relative;
}
.notif-badge {
  position: absolute;
  top: 1px;
  right: 2px;
  min-width: 16px;
  height: 16px;
  padding: 0 4px;
  border-radius: 99px;
  background: var(--red, #dc3545);
  color: #fff;
  font-size: 10px;
  font-weight: 600;
  line-height: 16px;
  text-align: center;
  font-family: var(--font-mono);
}

/* ── Responsive ────────────────────────────── */
@media (max-width: 640px) {
  .masthead { gap: 6px; padding: 6px 8px; overflow-x: auto; -webkit-overflow-scrolling: touch; }
  .masthead::-webkit-scrollbar { display: none; }
  .mh-divider { display: none; }
  .mh-date-text { display: none; }
  .mh-actions { gap: 4px; }
  .mh-btn { padding: 6px 8px; font-size: 11px; }
  .mh-user-name { display: none; }
  .mh-spacer { flex: 0 0 8px; }
  .mh-logo-text { font-size: 13px; }
}
</style>
