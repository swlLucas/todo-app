<script setup lang="ts">
import { onMounted } from 'vue'
import { useNotificationStore } from '../stores/notification'
import { relativeTime } from '../utils/date'

const store = useNotificationStore()

onMounted(store.fetchList)
</script>

<template>
  <div class="page">
    <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px;">
      <h3>通知中心</h3>
      <van-button v-if="store.unreadCount > 0" size="small" type="primary" plain @click="store.markAllRead()">全部已读</van-button>
    </div>
    <div v-if="store.loading" class="empty">加载中...</div>
    <div v-else-if="store.items.length === 0" class="empty">暂无通知</div>
    <div v-else class="card" style="padding:0 16px;">
      <div v-for="n in store.items" :key="n.id" class="notif-item" :class="{ unread: !n.isRead }">
        <div class="notif-icon" :style="{ background: n.type === 'task_reminder' ? 'var(--primary)' : 'var(--success)' }">
          {{ n.type === 'task_reminder' ? '!' : '✓' }}
        </div>
        <div style="flex:1;min-width:0;">
          <div style="font-weight:500;">{{ n.title }}</div>
          <div style="font-size:13px;color:var(--text-secondary);margin-top:2px;">{{ n.content }}</div>
          <div class="text-secondary" style="margin-top:4px;">{{ relativeTime(n.createdAt) }}</div>
        </div>
        <van-button v-if="!n.isRead" size="mini" @click="store.markRead(n.id)">已读</van-button>
      </div>
    </div>
  </div>
</template>
