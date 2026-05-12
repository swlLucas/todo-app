<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useTaskStore } from '../stores/task'
import { weekday, relativeTime } from '../utils/date'
import { showToast } from 'vant'

const store = useTaskStore()
const inputText = ref('')
const showSports = ref(false)
const sportsCalories = ref(200)
const sportsDuration = ref(45)

onMounted(() => {
  store.fetchTasks(true)
  store.fetchDayStats()
})

async function onAddTask() {
  const text = inputText.value.trim()
  if (!text) return
  try {
    await store.createTask(text)
    inputText.value = ''
    showSports.value = false
    showToast('已添加')
  } catch (e: any) {
    showToast(e.message || '添加失败')
  }
}

async function onToggle(task: any) {
  await store.toggleTask(task)
}

async function onDelete(task: any) {
  try {
    await store.removeTask(task.id)
    showToast('已删除')
  } catch (e: any) {
    showToast(e.message || '删除失败')
  }
}
</script>

<template>
  <div class="page">
    <!-- input -->
    <div class="card" style="position:sticky;top:0;z-index:10;">
      <van-field v-model="inputText" placeholder="添加待办..." @keyup.enter="onAddTask">
        <template #button>
          <van-button size="small" type="primary" @click="onAddTask">添加</van-button>
        </template>
      </van-field>
    </div>

    <!-- day stats -->
    <div v-if="store.dayStats" class="stats-grid" style="margin-bottom:12px;">
      <div class="stats-card">
        <div class="value">{{ store.dayStats.completedCount }}/{{ store.dayStats.completedCount + (store.tasks.filter(t => !t.done).length) }}</div>
        <div class="label">完成率</div>
      </div>
      <div class="stats-card">
        <div class="value">{{ store.dayStats.totalDuration || 0 }}min</div>
        <div class="label">运动时长</div>
      </div>
      <div class="stats-card">
        <div class="value">{{ store.dayStats.totalIceCream || 0 }}</div>
        <div class="label">冰淇淋</div>
      </div>
      <div class="stats-card">
        <div class="value">{{ store.dayStats.totalCalories || 0 }}kcal</div>
        <div class="label">卡路里</div>
      </div>
    </div>

    <!-- filters -->
    <div style="display:flex;gap:8px;margin-bottom:12px;">
      <van-button size="small" :type="store.filter === 'all' ? 'primary' : 'default'" @click="store.setFilter('all')">全部</van-button>
      <van-button size="small" :type="store.filter === 'active' ? 'primary' : 'default'" @click="store.setFilter('active')">未完成</van-button>
      <van-button size="small" :type="store.filter === 'done' ? 'primary' : 'default'" @click="store.setFilter('done')">已完成</van-button>
    </div>

    <!-- task list -->
    <van-loading v-if="store.loading && store.tasks.length === 0" style="display:flex;justify-content:center;padding:40px;" />
    <div v-else-if="store.tasks.length === 0" class="empty">
      <p>暂无任务</p>
      <p class="text-secondary">添加你的第一个待办吧</p>
    </div>
    <div v-else class="card" style="padding:0 16px;">
      <div v-for="t in store.tasks" :key="t.id" class="task-item" :class="{ 'task-done': t.done }">
        <van-checkbox :model-value="t.done" @update:model-value="onToggle(t)" />
        <div style="flex:1;min-width:0;">
          <div class="task-text">{{ t.text }}</div>
          <div class="task-meta">
            <span v-if="t.isSports">运动</span>
            <span v-if="t.iceCream">🍦{{ t.iceCream }}</span>
            <span v-if="t.tags?.length">{{ t.tags.map(g => g.name).join(', ') }}</span>
          </div>
        </div>
        <van-button size="mini" type="danger" plain @click="onDelete(t)">删</van-button>
      </div>
    </div>

    <div v-if="store.hasMore" style="text-align:center;padding:12px;">
      <van-button size="small" :loading="store.loading" @click="store.loadMore()">加载更多</van-button>
    </div>
  </div>
</template>
