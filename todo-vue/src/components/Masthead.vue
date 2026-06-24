<template>
  <nav class="masthead">
    <RouterLink to="/" class="brand" :title="versionTooltip">
      <span class="brand-mark"><i class="bi bi-check2-square"></i></span>
      <span class="brand-text">Todo</span>
      <span class="brand-version">v{{ appVersion }}</span>
    </RouterLink>

    <div class="nav-links">
      <RouterLink to="/random-pick" class="nav-btn" title="随机"><i class="bi bi-shuffle"></i><span>随机</span></RouterLink>
      <RouterLink to="/" class="nav-btn" title="任务"><i class="bi bi-list-check"></i><span>任务</span></RouterLink>
      <RouterLink to="/calendar" class="nav-btn" title="日历"><i class="bi bi-calendar3"></i><span>日历</span></RouterLink>
      <RouterLink to="/stats" class="nav-btn" title="统计"><i class="bi bi-bar-chart"></i><span>统计</span></RouterLink>
      <RouterLink to="/anime" class="nav-btn" title="番剧"><i class="bi bi-collection-play"></i><span>番剧</span></RouterLink>
      <RouterLink to="/notifications" class="nav-btn notif-link" title="通知">
        <i class="bi bi-bell"></i><span>通知</span>
        <span v-if="notifStore.unread > 0" class="notif-badge">{{ notifStore.unread > 99 ? '99+' : notifStore.unread }}</span>
      </RouterLink>
      <RouterLink to="/docs" class="nav-btn hide-sm" title="API"><i class="bi bi-code-slash"></i><span>API</span></RouterLink>
      <RouterLink v-if="isAdmin" to="/admin" class="nav-btn hide-sm" title="管理"><i class="bi bi-shield-check"></i><span>管理</span></RouterLink>
    </div>

    <div class="actions">
      <span class="date-text">{{ dateStr }}</span>
      <RouterLink to="/settings" class="user-chip" :title="'设置: ' + username">{{ username.charAt(0).toUpperCase() }}</RouterLink>
      <button class="icon-btn" @click="themeStore.toggle()" :title="themeStore.theme === 'dark' ? '切换到浅色' : '切换到深色'">
        <i :class="themeStore.theme === 'dark' ? 'bi bi-sun' : 'bi bi-moon'"></i>
      </button>
      <button class="icon-btn danger" @click="$emit('logout')" title="退出登录">
        <i class="bi bi-box-arrow-right"></i>
      </button>
    </div>
  </nav>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { useThemeStore } from '@/stores/theme'
import { useNotificationStore } from '@/stores/notification'
import { request } from '@/api/http'

defineProps<{ username: string; isAdmin?: boolean }>()
defineEmits<{ logout: [] }>()

const themeStore = useThemeStore()
const notifStore = useNotificationStore()

const appVersion = __APP_VERSION__
const backendVersion = ref<string>('')
const versionTooltip = computed(() =>
  backendVersion.value && backendVersion.value !== appVersion
    ? `前端 v${appVersion} / 后端 v${backendVersion.value}`
    : `Todo v${appVersion}`
)

onMounted(async () => {
  notifStore.fetchUnreadCount()
  // 顺便取后端版本，不阻塞页面（request 已解包 ApiResponse.data）
  try {
    const res = await request<{ version?: string; status?: string }>('/health')
    backendVersion.value = res?.version ?? ''
  } catch {
    /* 忽略；健康检查失败不影响导航栏 */
  }
})

const dateStr = computed(() =>
  new Date().toLocaleDateString('zh-CN', {
    month: 'short',
    day: 'numeric',
    weekday: 'short'
  })
)
</script>

<style scoped>
.masthead {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 10px 12px;
  margin-bottom: 18px;
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: var(--ink);
  text-decoration: none;
  font-weight: 700;
  flex-shrink: 0;
}

.brand-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  color: #fff;
  background: var(--accent);
  border-radius: var(--radius-md);
}

.brand-text {
  font-size: 15px;
}

.brand-version {
  color: var(--ink-3);
  font-family: var(--font-mono);
  font-size: 11px;
  font-weight: 500;
  padding: 1px 6px;
  border-radius: 999px;
  background: var(--accent-soft);
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 4px;
  min-width: 0;
  flex: 1;
}

.nav-btn,
.icon-btn {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  min-height: 34px;
  padding: 6px 10px;
  color: var(--ink-2);
  background: transparent;
  border: 1px solid transparent;
  border-radius: var(--radius-sm);
  text-decoration: none;
  font-size: 13px;
  white-space: nowrap;
}

.nav-btn:hover,
.icon-btn:hover,
.router-link-active {
  color: var(--accent);
  background: var(--accent-soft);
  border-color: var(--border);
}

.actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.date-text {
  color: var(--ink-3);
  font-family: var(--font-mono);
  font-size: 12px;
}

.user-chip {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  color: #fff;
  background: var(--ink-2);
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
  text-decoration: none;
}

.icon-btn {
  width: 34px;
  padding: 0;
  cursor: pointer;
}

.icon-btn.danger:hover {
  color: var(--red);
  background: rgba(220, 38, 38, .08);
}

.notif-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  min-width: 17px;
  height: 17px;
  padding: 0 5px;
  border-radius: 999px;
  color: #fff;
  background: var(--red);
  font-family: var(--font-mono);
  font-size: 10px;
  line-height: 17px;
  text-align: center;
}

@media (max-width: 820px) {
  .masthead {
    gap: 8px;
    flex-wrap: wrap;
    margin-bottom: 12px;
    padding: 8px;
  }

  .date-text,
  .brand-text,
  .hide-sm span {
    display: none;
  }

  .brand-version {
    font-size: 10px;
    padding: 1px 5px;
  }

  .actions {
    margin-left: auto;
    gap: 6px;
  }

  .nav-links {
    order: 3;
    display: grid;
    grid-template-columns: repeat(6, minmax(0, 1fr));
    width: 100%;
    flex: 0 0 100%;
    gap: 4px;
  }

  .nav-btn,
  .icon-btn {
    min-height: 38px;
  }

  .nav-btn {
    width: 34px;
    width: 100%;
    padding: 0;
    gap: 3px;
    flex-direction: column;
    font-size: 10px;
  }

  .nav-btn i {
    font-size: 15px;
    line-height: 1;
  }

  .nav-btn span {
    display: inline;
    line-height: 1;
  }

  .hide-sm {
    display: none;
  }
}

@media (max-width: 390px) {
  .brand-version {
    display: none;
  }

  .user-chip {
    width: 28px;
    height: 28px;
  }

  .icon-btn {
    width: 32px;
    min-height: 32px;
  }
}
</style>
