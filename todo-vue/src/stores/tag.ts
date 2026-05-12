import { defineStore } from 'pinia'
import { ref } from 'vue'
import { tagApi } from '@/api/tag'
import type { Tag, TagSaveRequest } from '@/types'

export const useTagStore = defineStore('tag', () => {
  const tags = ref<Tag[]>([])
  const loading = ref(false)

  async function fetchAll() {
    loading.value = true
    try {
      tags.value = await tagApi.list()
    } finally {
      loading.value = false
    }
  }

  async function create(data: TagSaveRequest) {
    const t = await tagApi.create(data)
    tags.value = [...tags.value, t].sort((a, b) => a.name.localeCompare(b.name))
    return t
  }

  async function update(id: number, data: TagSaveRequest) {
    const t = await tagApi.update(id, data)
    const idx = tags.value.findIndex(x => x.id === id)
    if (idx >= 0) tags.value[idx] = t
    tags.value = [...tags.value].sort((a, b) => a.name.localeCompare(b.name))
    return t
  }

  async function remove(id: number) {
    await tagApi.delete(id)
    tags.value = tags.value.filter(t => t.id !== id)
  }

  return { tags, loading, fetchAll, create, update, remove }
})
