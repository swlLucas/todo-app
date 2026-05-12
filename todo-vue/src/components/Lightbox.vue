<template>
  <Teleport to="body">
    <Transition name="fade">
      <div
        v-if="url"
        class="position-fixed top-0 start-0 w-100 h-100 d-flex align-items-center justify-content-center"
        style="background:rgba(0,0,0,0.88);z-index:2000;cursor:zoom-out;"
        @click="$emit('close')"
      >
        <img
          :src="url"
          class="img-fluid rounded-2 shadow-lg"
          style="max-height:88vh;cursor:default;"
          alt=""
          @click.stop
        />
        <button
          type="button"
          class="btn-close btn-close-white position-absolute top-0 end-0 m-3"
          style="opacity:.8;"
          @click="$emit('close')"
        />
        <p class="position-absolute bottom-0 text-white-50 mb-3"
           style="font-size:12px;font-family:'JetBrains Mono',monospace;">
          按 ESC 或点击空白处关闭
        </p>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted } from 'vue'
const props = defineProps<{ url: string | null }>()
const emit  = defineEmits<{ close: [] }>()
function onKey(e: KeyboardEvent) { if (e.key === 'Escape' && props.url) emit('close') }
onMounted(() => window.addEventListener('keydown', onKey))
onUnmounted(() => window.removeEventListener('keydown', onKey))
</script>

<style scoped>
.fade-enter-active, .fade-leave-active { transition: opacity 0.2s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>
