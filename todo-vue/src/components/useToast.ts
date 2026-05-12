import { ref } from 'vue'

export type ToastType = 'info' | 'error'

export interface ToastAction {
  label: string
  onClick: () => void
}

export interface Toast {
  id: number
  message: string
  type: ToastType
  action?: ToastAction
}

const toasts = ref<Toast[]>([])
let counter = 0

export function useToast() {
  function show(message: string, type: ToastType = 'info', duration = 3000) {
    const id = ++counter
    toasts.value.push({ id, message, type })
    setTimeout(() => {
      toasts.value = toasts.value.filter(t => t.id !== id)
    }, duration)
    return id
  }

  /** 带操作按钮的 toast（如撤销）。默认 6 秒便于用户点击。 */
  function showWithAction(message: string, action: ToastAction, durationMs = 6000) {
    const id = ++counter
    toasts.value.push({ id, message, type: 'info', action })
    setTimeout(() => {
      toasts.value = toasts.value.filter(t => t.id !== id)
    }, durationMs)
    return id
  }

  function dismiss(id: number) {
    toasts.value = toasts.value.filter(t => t.id !== id)
  }

  return { toasts, show, showWithAction, dismiss }
}
