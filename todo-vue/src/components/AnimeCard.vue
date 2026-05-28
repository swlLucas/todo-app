<template>
  <div class="anime-card rounded-3 overflow-hidden position-relative"
       style="background:var(--surface);cursor:pointer;border:1px solid var(--border);"
       @click="$emit('site', anime.siteUrl)">

    <!-- 封面 -->
    <div class="position-relative" style="height:160px;overflow:hidden;background:var(--bg2);">
      <OssImage v-if="anime.coverUrl" :src="anime.coverUrl" :alt="anime.name"
           img-style="width:100%;height:100%;object-fit:cover;display:block;transition:transform .3s;"
           @mouseenter="(e) => (e.target as HTMLElement).style.transform='scale(1.05)'"
           @mouseleave="(e) => (e.target as HTMLElement).style.transform='scale(1)'" />
      <div v-else class="w-100 h-100 d-flex align-items-center justify-content-center"
           style="background:var(--bg2);">
        <i class="bi bi-image text-secondary" style="font-size:2rem;"></i>
      </div>

      <!-- 状态角标 -->
      <span class="position-absolute top-0 start-0 m-2 badge"
            :class="statusBadge(anime.status)" style="font-size:10px;">
        {{ statusLabel(anime.status) }}
      </span>

      <!-- 操作按钮（悬停显示） -->
      <div class="position-absolute top-0 end-0 m-1 d-flex gap-1 anime-actions"
           @click.stop>
        <button class="btn btn-sm btn-primary btn-icon" title="加入待办"
                @click="$emit('add-task', anime)">
          <i class="bi bi-plus-circle" style="font-size:11px;"></i>
        </button>
        <button class="btn btn-sm btn-dark btn-icon" title="编辑"
                @click="$emit('edit', anime)">
          <i class="bi bi-pencil" style="font-size:11px;"></i>
        </button>
        <button class="btn btn-sm btn-danger btn-icon" title="删除"
                @click="$emit('delete', anime)">
          <i class="bi bi-trash3" style="font-size:11px;"></i>
        </button>
      </div>
    </div>

    <!-- 信息区 -->
    <div class="p-2">
      <div class="fw-semibold text-truncate mb-1"
           style="font-size:13px;color:var(--ink);" :title="anime.name">
        {{ anime.name }}
      </div>

      <!-- 进度条 -->
      <div class="d-flex align-items-center gap-2 mb-2">
        <div class="flex-fill" style="height:3px;background:var(--bg2);border-radius:2px;">
          <div class="h-100 rounded"
               :style="{ width: progressPct+'%',
                 background: anime.status==='completed' ? '#22c55e' : 'var(--accent)' }">
          </div>
        </div>
        <span class="flex-shrink-0 font-mono" style="font-size:10px;color:var(--ink-3);">
          {{ anime.currentEp }}/{{ anime.totalEp ?? '?' }}
        </span>
      </div>

      <!-- 快速 +/- 集数（+1 看一话会自动写任务） -->
      <div class="d-flex align-items-center gap-1" @click.stop>
        <button class="btn btn-sm btn-outline-secondary py-0 px-2"
                style="font-size:11px;" :disabled="anime.currentEp <= 0"
                title="减少进度（不会写任务）"
                @click="$emit('progress', anime, anime.currentEp - 1)">-</button>
        <span class="flex-fill text-center" style="font-size:11px;color:var(--ink-2);">
          第 {{ anime.currentEp }} 话
        </span>
        <button class="btn btn-sm btn-primary py-0 px-2 fw-semibold"
                style="font-size:11px;"
                :disabled="anime.totalEp != null && anime.currentEp >= anime.totalEp"
                title="看完一话（自动添加为今日已完成任务）"
                @click="$emit('watch-one', anime)">
          <i class="bi bi-play-fill"></i>+1
        </button>
      </div>

      <div v-if="anime.remark" class="text-truncate mt-1"
           style="font-size:10px;color:var(--ink-3);">{{ anime.remark }}</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import OssImage from './OssImage.vue'
import type { Anime, AnimeStatus } from '@/types'

const props = defineProps<{ anime: Anime }>()
defineEmits<{
  site:     [url?: string]
  edit:     [anime: Anime]
  delete:   [anime: Anime]
  'add-task': [anime: Anime]
  progress: [anime: Anime, ep: number]
  'watch-one': [anime: Anime]
}>()

const progressPct = computed(() => {
  if (!props.anime.totalEp || props.anime.totalEp === 0) return 0
  return Math.min(100, Math.round((props.anime.currentEp / props.anime.totalEp) * 100))
})

function statusLabel(s: AnimeStatus) {
  return { watching: '在看', completed: '看完' }[s] ?? ''
}
function statusBadge(s: AnimeStatus) {
  return { watching: 'bg-success', completed: 'bg-secondary' }[s] ?? 'bg-secondary'
}
</script>

<style scoped>
.font-mono { font-family: var(--font-mono) !important; }
.anime-card {
  border-radius: var(--radius-md, 10px);
  transition: transform .25s cubic-bezier(0.22,1,0.36,1), box-shadow .25s ease;
}
.anime-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}
.anime-actions { opacity: 0; transition: opacity .15s ease; }
.anime-card:hover .anime-actions { opacity: 1; }
.btn-icon {
  width:26px;height:26px;padding:0;
  display:flex;align-items:center;justify-content:center;
  border-radius: 6px !important;
  backdrop-filter: blur(4px);
}

@media (max-width: 640px) {
  .anime-card:hover {
    transform: none;
  }

  .anime-actions {
    opacity: 1;
  }

  .btn-icon {
    width: 28px;
    height: 28px;
  }
}

@media (max-width: 390px) {
  .anime-card .p-2 {
    padding: 8px !important;
  }
}
</style>
