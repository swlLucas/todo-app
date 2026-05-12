<template>
  <img
    v-if="src"
    :src="src"
    :alt="alt"
    :class="imgClass"
    :style="imgStyle as string"
    @click="$emit('click', src)"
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
defineProps<{
  src?: string
  alt?: string
  imgClass?: string
  imgStyle?: string
}>()
defineEmits<{ click: [url: string] }>()
</script>
