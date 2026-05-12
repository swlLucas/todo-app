<script setup lang="ts">
import { useAuthStore } from './stores/auth'
import { useNotificationStore } from './stores/notification'
import { onMounted } from 'vue'

const auth = useAuthStore()
const notif = useNotificationStore()

onMounted(async () => {
  if (auth.isLoggedIn) {
    await auth.fetchMe()
    notif.fetchUnreadCount()
  }
})
</script>

<template>
  <div id="app-shell">
    <router-view />
    <van-tabbar v-if="auth.isLoggedIn" route>
      <van-tabbar-item to="/" icon="todo-list-o">任务</van-tabbar-item>
      <van-tabbar-item to="/stats" icon="chart-trending-o">统计</van-tabbar-item>
      <van-tabbar-item to="/notifications" icon="bell-o" :badge="notif.unreadCount || ''">通知</van-tabbar-item>
      <van-tabbar-item to="/me" icon="contact-o">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<style scoped>
#app-shell { min-height: 100vh; padding-bottom: 50px; background: var(--bg); color: var(--text); }
</style>
