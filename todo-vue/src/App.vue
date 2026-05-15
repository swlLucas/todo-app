<template>
  <RouterView />
  <Teleport to="body">
    <ToastManager />
  </Teleport>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted, watch } from 'vue'
import { RouterView } from 'vue-router'
import ToastManager from '@/components/ToastManager.vue'
import { useAuthStore } from '@/stores/auth'
import { useThemeStore } from '@/stores/theme'
import { startSync, stopSync } from '@/composables/useSync'

const authStore = useAuthStore()
const themeStore = useThemeStore()

onMounted(() => {
  themeStore.init()
  if (authStore.isLoggedIn) startSync()
})

onUnmounted(() => {
  stopSync()
})

watch(() => authStore.isLoggedIn, (loggedIn) => {
  if (loggedIn) startSync()
  else stopSync()
})
</script>
