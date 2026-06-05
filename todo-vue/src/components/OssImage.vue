<template>
  <img
    v-if="displayUrl"
    :src="displayUrl"
    :alt="alt"
    :class="imgClass"
    :style="imgStyle as string"
    @click="$emit('click', displayUrl)"
  />
  <div
    v-else
    :class="imgClass"
    style="background:#f0f0f0;display:flex;align-items:center;justify-content:center;"
  >
    <i class="bi bi-image text-muted" />
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { fileApi } from '@/api/file'

const props = defineProps<{
  src?: string
  alt?: string
  imgClass?: string
  imgStyle?: string
}>()
defineEmits<{ click: [url: string] }>()

const signedUrl = ref('')
const failed = ref(false)
let requestSeq = 0

const needsSigning = computed(() => Boolean(props.src?.includes('/uploads/')))
const displayUrl = computed(() => {
  if (!needsSigning.value) return props.src || ''
  return signedUrl.value || (failed.value ? props.src || '' : '')
})

// presign 失败后按退避间隔重试，避免一次网络抖动导致永久裂图
const RETRY_DELAYS = [1000, 3000, 6000]

watch(() => props.src, async (src) => {
  const seq = ++requestSeq
  signedUrl.value = ''
  failed.value = false
  if (!src) return

  for (let attempt = 0; ; attempt++) {
    try {
      const result = await fileApi.presign(src)
      if (seq === requestSeq) signedUrl.value = result.url || src
      return
    } catch {
      if (seq !== requestSeq) return            // src 已变化，放弃本轮
      if (attempt >= RETRY_DELAYS.length) {
        failed.value = true
        return
      }
      await new Promise(r => setTimeout(r, RETRY_DELAYS[attempt]))
      if (seq !== requestSeq) return            // 等待期间 src 变化
    }
  }
}, { immediate: true })
</script>
