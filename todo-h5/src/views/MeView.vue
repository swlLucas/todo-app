<script setup lang="ts">
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'

const auth = useAuthStore()
const router = useRouter()

async function onLogout() {
  await auth.logout()
  router.replace('/auth')
}
</script>

<template>
  <div class="page">
    <div class="card" style="text-align:center;">
      <van-image v-if="auth.currentUser?.avatarUrl" :src="auth.currentUser.avatarUrl" round width="64" height="64" />
      <div v-else style="width:64px;height:64px;border-radius:50%;background:var(--primary);color:#fff;display:flex;align-items:center;justify-content:center;font-size:24px;margin:0 auto;">
        {{ auth.currentUser?.username?.charAt(0)?.toUpperCase() || 'U' }}
      </div>
      <h3 style="margin-top:12px;">{{ auth.currentUser?.username }}</h3>
      <van-tag type="primary" round>{{ auth.currentUser?.role }}</van-tag>
    </div>

    <div class="card">
      <van-cell title="用户名" :value="auth.currentUser?.username" />
      <van-cell title="角色" :value="auth.currentUser?.role === 'admin' ? '管理员' : auth.currentUser?.role === 'guest' ? '访客' : '用户'" />
    </div>

    <div style="padding:12px 0;">
      <van-button type="danger" block round @click="onLogout">退出登录</van-button>
    </div>
  </div>
</template>
