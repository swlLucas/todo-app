import { defineStore } from 'pinia'
import { ref } from 'vue'
import { taskApi } from '../api/task'
import type { Task, TaskListResponse, DayStats, FilterType } from '../types'

export const useTaskStore = defineStore('task', () => {
  const tasks = ref<Task[]>([])
  const dayStats = ref<DayStats | null>(null)
  const loading = ref(false)
  const currentDate = ref(new Date().toISOString().slice(0, 10))
  const filter = ref<FilterType>('all')
  const page = ref(1)
  const hasMore = ref(true)

  async function fetchTasks(reset = false) {
    if (reset) page.value = 1
    loading.value = true
    try {
      const res = await taskApi.list({
        date: currentDate.value,
        page: page.value,
        filter: filter.value
      })
      tasks.value = reset ? res.items : [...tasks.value, ...res.items]
      hasMore.value = page.value < res.totalPages
    } finally { loading.value = false }
  }

  async function loadMore() {
    if (!hasMore.value || loading.value) return
    page.value++
    await fetchTasks(false)
  }

  async function toggleTask(task: Task) {
    await taskApi.toggle(task.id)
    task.done = !task.done
    await fetchDayStats()
  }

  async function createTask(text: string) {
    await taskApi.create({ text, taskDate: currentDate.value })
    await fetchTasks(true)
  }

  async function removeTask(id: number) {
    await taskApi.remove(id)
    tasks.value = tasks.value.filter(t => t.id !== id)
    await fetchDayStats()
  }

  async function fetchDayStats() {
    try {
      dayStats.value = await taskApi.dayStats(currentDate.value)
    } catch {}
  }

  function setDate(date: string) { currentDate.value = date; fetchTasks(true); fetchDayStats() }
  function setFilter(f: FilterType) { filter.value = f; fetchTasks(true) }

  return { tasks, dayStats, loading, currentDate, filter, hasMore, fetchTasks, loadMore, toggleTask, createTask, removeTask, fetchDayStats, setDate, setFilter }
})
