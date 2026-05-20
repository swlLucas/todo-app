import { onMounted, onUnmounted } from 'vue'

type HotkeyHandler = (event: KeyboardEvent) => void

interface HotkeyBinding {
  key: string
  ctrl?: boolean
  meta?: boolean
  shift?: boolean
  alt?: boolean
  allowInInput?: boolean
  handler: HotkeyHandler
}

function isTypingTarget(target: EventTarget | null) {
  const el = target as HTMLElement | null
  if (!el) return false
  const tag = el.tagName?.toLowerCase()
  return tag === 'input' || tag === 'textarea' || tag === 'select' || el.isContentEditable
}

function matches(event: KeyboardEvent, binding: HotkeyBinding) {
  const key = event.key.toLowerCase()
  const expectsCtrl = !!binding.ctrl
  const expectsMeta = !!binding.meta
  return key === binding.key.toLowerCase()
    && event.ctrlKey === expectsCtrl
    && event.metaKey === expectsMeta
    && event.shiftKey === !!binding.shift
    && event.altKey === !!binding.alt
}

export function useHotkeys(bindings: HotkeyBinding[]) {
  const onKeydown = (event: KeyboardEvent) => {
    for (const binding of bindings) {
      if (!binding.allowInInput && isTypingTarget(event.target)) continue
      if (!matches(event, binding)) continue
      event.preventDefault()
      binding.handler(event)
      break
    }
  }

  onMounted(() => window.addEventListener('keydown', onKeydown))
  onUnmounted(() => window.removeEventListener('keydown', onKeydown))
}
