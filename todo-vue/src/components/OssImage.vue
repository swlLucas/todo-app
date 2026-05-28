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

watch(() => props.src, async (src) => {
  const seq = ++requestSeq
  signedUrl.value = ''
  failed.value = false
  if (!src) return

  try {
    const result = await fileApi.presign(src)
    if (seq === requestSeq) signedUrl.value = result.url || src
  } catch {
    if (seq === requestSeq) failed.value = true
  }
}, { immediate: true })
</script>
