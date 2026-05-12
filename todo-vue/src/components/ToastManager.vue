<template>
  <div class="toast-container position-fixed bottom-0 end-0 p-3" style="z-index:1080;">
    <TransitionGroup name="toast">
      <div
        v-for="t in toasts"
        :key="t.id"
        class="toast show align-items-center border-0"
        :class="t.type === 'error' ? 'text-bg-danger' : 'text-bg-dark'"
        role="alert"
      >
        <div class="d-flex align-items-center">
          <div class="toast-body d-flex align-items-center gap-2">
            <i :class="t.type === 'error' ? 'bi bi-exclamation-circle' : 'bi bi-check-circle'" />
            {{ t.message }}
          </div>
          <button v-if="t.action"
                  type="button"
                  class="btn btn-sm btn-warning fw-semibold ms-2 me-2 py-0 px-2"
                  style="font-size:12px;"
                  @click="onAction(t)">
            {{ t.action.label }}
          </button>
        </div>
      </div>
    </TransitionGroup>
  </div>
</template>

<script setup lang="ts">
import { useToast } from './useToast'
import type { Toast } from './useToast'

const { toasts, dismiss } = useToast()

function onAction(t: Toast) {
  t.action?.onClick()
  dismiss(t.id)
}
</script>

<style scoped>
.toast-enter-active, .toast-leave-active { transition: all 0.25s ease; }
.toast-enter-from, .toast-leave-to { opacity: 0; transform: translateX(60px); }
</style>
