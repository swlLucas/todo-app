import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { taskApi } from '@/api/task'
import { useAnimeStore } from '@/stores/anime'
import type {
  BulkAction,
  CreateTaskRequest,
  FilterType,
  Task,
  UpdateTaskRequest
} from '@/types'

const PAGE_SIZE = 30

export const useTaskStore = defineStore('task', () => {
  const tasks = ref<Task[]>([])
  const filter = ref<FilterType>('all')
  const loading = ref(false)
  const loadingMore = ref(false)
  const availableDates = ref<string[]>([])
  const selectedDate = ref<string | null>(null)
  const keyword = ref<string>('')
  const filterTagId = ref<number | null>(null)
  const trash = ref<Task[]>([])

  const searchResults = ref<Task[]>([])
  const searchTotal = ref(0)
  const searchMaxRank = ref(0)
  const searchLoading = ref(false)

  const currentPage = ref(0)
  const totalPages = ref(1)
  const hasMore = computed(() => currentPage.value + 1 < totalPages.value)

  const filtered = computed(() => {
    let list = tasks.value
    if (filter.value === 'active') list = list.filter(t => !t.done)
    if (filter.value === 'done') list = list.filter(t => t.done)
    return list
  })

  const groupedByDate = computed(() => {
    const map = new Map<string, Task[]>()
    for (const task of filtered.value) {
      const date = task.taskDate ?? '未设置日期'
      if (!map.has(date)) map.set(date, [])
      map.get(date)!.push(task)
    }
    return Array.from(map.entries())
      .sort((a, b) => b[0].localeCompare(a[0]))
      .map(([date, items]) => ({ date, items }))
  })

  const activeCount = computed(() => tasks.value.filter(t => !t.done).length)
  const doneCount = computed(() => tasks.value.filter(t => t.done).length)
  const totalCount = computed(() => tasks.value.length)

  function effectiveDates(): { start?: string; end?: string } {
    if (keyword.value || filterTagId.value != null) return {}
    return {
      start: selectedDate.value ?? undefined,
      end: selectedDate.value ?? undefined
    }
  }

  async function fetchTasks() {
    loading.value = true
    tasks.value = []
    currentPage.value = 0
    try {
      const { start, end } = effectiveDates()
      const res = await taskApi.list(
        filter.value,
        0,
        PAGE_SIZE,
        start,
        end,
        keyword.value || undefined,
        filterTagId.value ?? undefined
      )
      tasks.value = res.items
      totalPages.value = res.totalPages
      currentPage.value = 0
    } finally {
      loading.value = false
    }
  }

  async function loadMore() {
    if (!hasMore.value || loadingMore.value) return
    loadingMore.value = true
    try {
      const nextPage = currentPage.value + 1
      const { start, end } = effectiveDates()
      const res = await taskApi.list(
        filter.value,
        nextPage,
        PAGE_SIZE,
        start,
        end,
        keyword.value || undefined,
        filterTagId.value ?? undefined
      )
      tasks.value = [...tasks.value, ...res.items]
      currentPage.value = nextPage
      totalPages.value = res.totalPages
    } finally {
      loadingMore.value = false
    }
  }

  async function fetchDates() {
    availableDates.value = await taskApi.dates()
  }

  async function addTask(data: CreateTaskRequest) {
    const task = await taskApi.create(data)
    tasks.value.unshift(task)
    if (task.taskDate && !availableDates.value.includes(task.taskDate)) {
      availableDates.value = [task.taskDate, ...availableDates.value].sort((a, b) => b.localeCompare(a))
    }
    return task
  }

  async function updateLinkedAnime(taskId: number, data: { currentEp?: number; siteUrl?: string }) {
    const updated = await taskApi.updateLinkedAnime(taskId, data)
    const idx = tasks.value.findIndex(t => t.id === taskId)
    if (idx >= 0) tasks.value[idx] = updated
    useAnimeStore().fetchAll()
    return updated
  }

  async function updateTask(id: number, data: UpdateTaskRequest) {
    const updated = await taskApi.update(id, data)
    const idx = tasks.value.findIndex(t => t.id === id)
    if (idx >= 0) tasks.value[idx] = updated
    return updated
  }

  async function toggleTask(id: number) {
    const task = await taskApi.toggle(id)
    const idx = tasks.value.findIndex(t => t.id === id)
    if (idx >= 0) tasks.value[idx] = task
    return task
  }

  async function deleteTask(id: number) {
    await taskApi.delete(id)
    tasks.value = tasks.value.filter(t => t.id !== id)
    await fetchDates()
  }

  async function restoreTask(id: number) {
    const restored = await taskApi.restore(id)
    tasks.value = [restored, ...tasks.value.filter(t => t.id !== id)]
    await fetchDates()
    return restored
  }

  async function copyTask(id: number, taskDate: string) {
    const copy = await taskApi.copy(id, taskDate)
    tasks.value.unshift(copy)
    if (copy.taskDate && !availableDates.value.includes(copy.taskDate)) {
      availableDates.value = [copy.taskDate, ...availableDates.value].sort((a, b) => b.localeCompare(a))
    }
    return copy
  }

  async function bulkAction(
    taskIds: number[],
    action: BulkAction,
    opts?: { newDate?: string; tagId?: number }
  ) {
    const res = await taskApi.bulk({
      taskIds,
      action,
      newDate: opts?.newDate,
      tagId: opts?.tagId
    })
    await fetchTasks()
    await fetchDates()
    return res.affected
  }

  async function clearCompleted() {
    const res = await taskApi.clearCompleted()
    tasks.value = tasks.value.filter(t => !t.done)
    await fetchDates()
    return res.deleted
  }

  async function fetchTrash() {
    trash.value = await taskApi.trash()
  }

  async function purgeTrash() {
    const res = await taskApi.purgeTrash()
    trash.value = []
    await fetchDates()
    return res.deleted
  }

  async function reorderTasks(taskIds: number[]) {
    await taskApi.reorder(taskIds)
    const order = new Map(taskIds.map((id, index) => [id, index]))
    tasks.value = [...tasks.value].sort((a, b) => {
      const ao = order.get(a.id)
      const bo = order.get(b.id)
      if (ao != null && bo != null) return ao - bo
      if (ao != null) return -1
      if (bo != null) return 1
      return 0
    })
  }

  function setFilter(value: FilterType) {
    filter.value = value
    fetchTasks()
  }

  function setSelectedDate(date: string | null) {
    selectedDate.value = date
    if (keyword.value.trim()) return
    fetchTasks()
  }

  async function searchByFullText(query: string, page = 0) {
    if (!query.trim()) {
      searchResults.value = []
      searchTotal.value = 0
      searchMaxRank.value = 0
      return
    }
    searchLoading.value = true
    try {
      const res = await taskApi.search(query, page, PAGE_SIZE)
      searchResults.value = res.items
      searchTotal.value = res.total
      searchMaxRank.value = res.maxRank
    } finally {
      searchLoading.value = false
    }
  }

  function setKeyword(value: string) {
    keyword.value = value
    if (value.trim()) {
      searchByFullText(value)
    } else {
      searchResults.value = []
      searchTotal.value = 0
      searchMaxRank.value = 0
      fetchTasks()
    }
  }

  function setFilterTagId(id: number | null) {
    filterTagId.value = id
    fetchTasks()
  }

  return {
    tasks,
    filter,
    loading,
    loadingMore,
    hasMore,
    availableDates,
    selectedDate,
    keyword,
    filterTagId,
    trash,
    filtered,
    groupedByDate,
    activeCount,
    doneCount,
    totalCount,
    searchResults,
    searchTotal,
    searchMaxRank,
    searchLoading,
    fetchTasks,
    loadMore,
    fetchDates,
    addTask,
    updateTask,
    updateLinkedAnime,
    toggleTask,
    deleteTask,
    clearCompleted,
    fetchTrash,
    purgeTrash,
    reorderTasks,
    restoreTask,
    copyTask,
    bulkAction,
    setFilter,
    setSelectedDate,
    setKeyword,
    setFilterTagId,
    searchByFullText
  }
})
