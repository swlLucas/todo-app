<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { statsApi } from '../api/stats'
import type { DashboardStats } from '../types'

const stats = ref<DashboardStats | null>(null)
const range = ref('7d')

async function fetchStats() {
  try {
    stats.value = await statsApi.dashboard(range.value)
  } catch {}
}

onMounted(fetchStats)

function changeRange(r: string) { range.value = r; fetchStats() }
</script>

<template>
  <div class="page">
    <h3 style="margin-bottom:12px;">数据统计</h3>
    <div style="display:flex;gap:8px;margin-bottom:16px;">
      <van-button size="small" :type="range === '7d' ? 'primary' : 'default'" @click="changeRange('7d')">7天</van-button>
      <van-button size="small" :type="range === '30d' ? 'primary' : 'default'" @click="changeRange('30d')">30天</van-button>
      <van-button size="small" :type="range === '90d' ? 'primary' : 'default'" @click="changeRange('90d')">90天</van-button>
      <van-button size="small" :type="range === 'all' ? 'primary' : 'default'" @click="changeRange('all')">全部</van-button>
    </div>

    <div v-if="stats" class="stats-grid" style="grid-template-columns:1fr 1fr;">
      <div class="stats-card">
        <div class="value">{{ stats.completion.completionRate }}%</div>
        <div class="label">完成率</div>
      </div>
      <div class="stats-card">
        <div class="value">{{ stats.completion.currentStreak }}天</div>
        <div class="label">当前连续</div>
      </div>
      <div class="stats-card">
        <div class="value">{{ stats.completion.longestStreak }}天</div>
        <div class="label">最长连续</div>
      </div>
      <div class="stats-card">
        <div class="value">{{ stats.completion.doneTasks }}</div>
        <div class="label">已完成</div>
      </div>
      <div class="stats-card">
        <div class="value">{{ stats.sports.totalMinutes }}min</div>
        <div class="label">运动时长</div>
      </div>
      <div class="stats-card">
        <div class="value">{{ stats.sports.totalCalories }}kcal</div>
        <div class="label">卡路里</div>
      </div>
      <div class="stats-card">
        <div class="value">{{ stats.sports.activeDays }}天</div>
        <div class="label">运动天数</div>
      </div>
      <div class="stats-card">
        <div class="value">{{ stats.completion.totalTasks }}</div>
        <div class="label">总任务数</div>
      </div>
    </div>
    <div v-else class="empty">加载中...</div>
  </div>
</template>
