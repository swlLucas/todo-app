import { onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useToast } from '@/components/useToast'

const IDLE_TIMEOUT = 2 * 60 * 60 * 1000  // 2小时
const WARN_BEFORE  = 5 * 60 * 1000        // 提前5分钟提示

export function useIdleLogout() {
  const router    = useRouter()
  const authStore = useAuthStore()
  const { show: showToast } = useToast()

  let idleTimer: ReturnType<typeof setTimeout> | null = null
  let warnTimer: ReturnType<typeof setTimeout> | null = null

  function reset() {
    if (idleTimer) clearTimeout(idleTimer)
    if (warnTimer) clearTimeout(warnTimer)

    warnTimer = setTimeout(() => {
      showToast('即将因长时间未操作自动登出，请保存工作', 'error')
    }, IDLE_TIMEOUT - WARN_BEFORE)

    idleTimer = setTimeout(() => {
      showToast('长时间未操作，已自动登出', 'error')
      authStore.logout().then(() => router.push('/login'))
    }, IDLE_TIMEOUT)
  }

  const EVENTS = ['mousemove', 'keydown', 'click', 'scroll', 'touchstart']

  onMounted(() => {
    reset()
    EVENTS.forEach(e => window.addEventListener(e, reset, { passive: true }))
  })

  onUnmounted(() => {
    if (idleTimer) clearTimeout(idleTimer)
    if (warnTimer) clearTimeout(warnTimer)
    EVENTS.forEach(e => window.removeEventListener(e, reset))
  })
}
