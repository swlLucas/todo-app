import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { animeApi } from '@/api/anime'
import type { Anime, AnimeGrouped, AnimeSaveRequest } from '@/types'

const WEEKDAYS = ['', '周一', '周二', '周三', '周四', '周五', '周六', '周日']

export const useAnimeStore = defineStore('anime', () => {
  const grouped   = ref<AnimeGrouped>({})
  const completed = ref<Anime[]>([])
  const loading   = ref(false)

  /** 播出表番剧（非 completed） */
  const allAnimes = computed(() => Object.values(grouped.value).flat() as Anime[])

  /** 按星期顺序返回有番的星期 */
  const weekdayList = computed(() =>
    [1, 2, 3, 4, 5, 6, 7].filter(d => (grouped.value[d]?.length ?? 0) > 0)
  )

  function weekdayName(d: number) { return WEEKDAYS[d] ?? '' }

  async function fetchAll() {
    loading.value = true
    try {
      const [schedule, comp] = await Promise.all([
        animeApi.list(),
        animeApi.listCompleted()
      ])
      grouped.value   = schedule.groups ?? {}
      completed.value = comp
    } finally {
      loading.value = false
    }
  }

  async function fetchCompleted() {
    completed.value = await animeApi.listCompleted()
  }

  async function addAnime(data: AnimeSaveRequest) {
    const anime = await animeApi.create(data)
    if (anime.status === 'completed') {
      completed.value = [anime, ...completed.value]
    } else {
      if (!grouped.value[anime.weekday]) grouped.value[anime.weekday] = []
      grouped.value[anime.weekday].push(anime)
    }
    return anime
  }

  async function updateAnime(id: number, data: AnimeSaveRequest) {
    await animeApi.update(id, data)
    await fetchAll()
  }

  async function updateProgress(id: number, currentEp: number) {
    const updated = await animeApi.updateProgress(id, currentEp)
    syncAnime(updated)
    return updated
  }

  /** B2 一键看完一话（含自动归档可能改 status） */
  async function watchOne(id: number) {
    const resp = await animeApi.watchOne(id)
    syncAnime(resp.anime)
    return resp
  }

  /** 把更新后的 anime 同步到本地状态：可能跨 grouped → completed 移动 */
  function syncAnime(updated: Anime) {
    for (const d of Object.keys(grouped.value)) {
      grouped.value[+d] = grouped.value[+d].filter(a => a.id !== updated.id)
    }
    completed.value = completed.value.filter(a => a.id !== updated.id)
    if (updated.status === 'completed') {
      completed.value = [updated, ...completed.value]
    } else {
      if (!grouped.value[updated.weekday]) grouped.value[updated.weekday] = []
      grouped.value[updated.weekday].push(updated)
    }
  }

  async function deleteAnime(id: number) {
    await animeApi.delete(id)
    for (const d of Object.keys(grouped.value)) {
      grouped.value[+d] = grouped.value[+d].filter(a => a.id !== id)
    }
    completed.value = completed.value.filter(a => a.id !== id)
  }

  return {
    grouped, completed, loading, allAnimes, weekdayList,
    weekdayName,
    fetchAll, fetchCompleted, addAnime, updateAnime, updateProgress, watchOne, deleteAnime
  }
})
