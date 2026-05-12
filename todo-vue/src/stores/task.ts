import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { taskApi } from '@/api/task'
import { useAnimeStore } from '@/stores/anime'
import type {
  Task, FilterType, CreateTaskRequest, UpdateTaskRequest,
  BulkAction, SearchResult
} from '@/types'

const PAGE_SIZE = 30

export const useTaskStore = defineStore('task', () => {
  const tasks      = ref<Task[]>([])
  const filter     = ref<FilterType>('all')
  const loading    = ref(false)
  const loadingMore = ref(false)
  const availableDates = ref<string[]>([])
  const selectedDate   = ref<string | null>(null)
  const keyword        = ref<string>('')
  const filterTagId    = ref<number | null>(null)

  // 全文搜索（v3.8）
  const searchResults  = ref<Task[]>([])
  const searchTotal    = ref(0)
  const searchMaxRank  = ref(0)
  const searchLoading  = ref(false)

  // 分页状态
  const currentPage  = ref(0)
  const totalPages   = ref(1)
  const hasMore      = computed(() => currentPage.value + 1 < totalPages.value)

  // -------- 计算属性 --------

  const filtered = computed(() => {
    let list = tasks.value
    if (filter.value === 'active') list = list.filter(t => !t.done)
    if (filter.value === 'done')   list = list.filter(t => t.done)
    return list
  })

  /** 按日期分组，返回 [{date, tasks}] 倒序 */
  const groupedByDate = computed(() => {
    const map = new Map<string, Task[]>()
    for (const t of filtered.value) {
      const d = t.taskDate ?? '未设置日期'
      if (!map.has(d)) map.set(d, [])
      map.get(d)!.push(t)
    }
    return Array.from(map.entries())
      .sort((a, b) => b[0].localeCompare(a[0]))
      .map(([date, items]) => ({ date, items }))
  })

  const activeCount = computed(() => tasks.value.filter(t => !t.done).length)
  const doneCount   = computed(() => tasks.value.filter(t => t.done).length)
  const totalCount  = computed(() => tasks.value.length)

  // -------- 数据加载 --------

  /** 当 keyword 或 tagId 存在时忽略日期过滤 */
  function effectiveDates(): { start?: string; end?: string } {
    if (keyword.value || filterTagId.value != null) return {}
    return {
      start: selectedDate.value ?? undefined,
      end: selectedDate.value ?? undefined
    }
  }

  /** 重置并加载第一页 */
  async function fetchTasks() {
    loading.value = true
    tasks.value   = []
    currentPage.value = 0
    try {
      const { start, end } = effectiveDates()
      const res = await taskApi.list(
        filter.value, 0, PAGE_SIZE,
        start, end,
        keyword.value || undefined,
        filterTagId.value ?? undefined
      )
      tasks.value      = res.items
      totalPages.value = res.totalPages
      currentPage.value = 0
    } finally {
      loading.value = false
    }
  }

  /** 加载下一页（追加到 tasks 末尾） */
  async function loadMore() {
    if (!hasMore.value || loadingMore.value) return
    loadingMore.value = true
    try {
      const nextPage = currentPage.value + 1
      const { start, end } = effectiveDates()
      const res = await taskApi.list(
        filter.value, nextPage, PAGE_SIZE,
        start, end,
        keyword.value || undefined,
        filterTagId.value ?? undefined
      )
      tasks.value = [...tasks.value, ...res.items]
      currentPage.value = nextPage
      totalPages.value  = res.totalPages
    } finally {
      loadingMore.value = false
    }
  }

  async function fetchDates() {
    availableDates.value = await taskApi.dates()
  }

  // -------- CRUD --------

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

  /** 撤销删除：把刚被软删的任务恢复到列表 */
  async function restoreTask(id: number) {
    const restored = await taskApi.restore(id)
    // 简单刷新：插回开头让用户看到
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

  /** 批量操作：动作完成后重新拉一页 */
  async function bulkAction(taskIds: number[], action: BulkAction,
                            opts?: { newDate?: string; tagId?: number }) {
    const res = await taskApi.bulk({
      taskIds, action,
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

  function setFilter(f: FilterType) {
    filter.value = f
    fetchTasks()
  }

  function setSelectedDate(date: string | null) {
    selectedDate.value = date
    // 搜索模式下点击日期不切换列表（搜索结果与日期无关）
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

  function setKeyword(k: string) {
    keyword.value = k
    if (k.trim()) {
      searchByFullText(k)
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
    tasks, filter, loading, loadingMore, hasMore,
    availableDates, selectedDate, keyword, filterTagId,
    filtered, groupedByDate, activeCount, doneCount, totalCount,
    searchResults, searchTotal, searchMaxRank, searchLoading,
    fetchTasks, loadMore, fetchDates,
    addTask, updateTask, updateLinkedAnime, toggleTask, deleteTask, clearCompleted,
    restoreTask, copyTask, bulkAction,
    setFilter, setSelectedDate, setKeyword, setFilterTagId,
    searchByFullText
  }
})
