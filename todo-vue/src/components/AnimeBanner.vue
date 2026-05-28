<template>
  <div v-if="animes.length"
       class="anime-banner position-relative overflow-hidden rounded-4 mb-4"
       style="height:380px;background:#0a0a0a;user-select:none;">

    <!-- 每个番剧一层，opacity 控制显隐 -->
    <div v-for="(anime, idx) in animes" :key="anime.id"
         class="position-absolute top-0 start-0 w-100 h-100"
         :style="{
           opacity: idx === current ? 1 : 0,
           transition: 'opacity .7s ease',
           pointerEvents: idx === current ? 'auto' : 'none'
         }">

      <!-- 全屏封面背景 -->
      <div class="position-absolute top-0 start-0 w-100 h-100" style="overflow:hidden;">
        <OssImage v-if="anime.coverUrl" :src="anime.coverUrl"
             img-style="width:100%;height:100%;object-fit:cover;filter:brightness(.55) saturate(1.3);display:block;" />
        <div v-else style="width:100%;height:100%;background:var(--bg2);"></div>
      </div>

      <!-- 底部渐变，让文字区更清晰 -->
      <div class="position-absolute top-0 start-0 w-100 h-100"
           style="background:linear-gradient(to bottom,rgba(0,0,0,0) 30%,rgba(0,0,0,.75) 80%,rgba(0,0,0,.93) 100%);"></div>

      <!-- 底部文字 + 点击跳转 -->
      <div class="position-absolute bottom-0 start-0 w-100 text-center pb-5 px-4"
           style="cursor:pointer;" @click="$emit('site', anime.siteUrl)">
        <h3 class="text-white fw-bold mb-1"
            style="font-size:clamp(1.3rem,3vw,2rem);text-shadow:0 2px 16px rgba(0,0,0,.9);letter-spacing:.03em;">
          {{ anime.name }}
        </h3>
        <div class="text-white-50" style="font-size:13px;">
          第 {{ anime.currentEp }} / {{ anime.totalEp ?? '?' }} 话
          <span class="mx-2" style="opacity:.4;">·</span>
          <i class="bi bi-cursor-fill me-1" style="font-size:10px;"></i>点击观看
        </div>
      </div>
    </div>

    <!-- 左箭头 -->
    <button v-if="animes.length > 1"
            class="position-absolute top-50 start-0 translate-middle-y ms-3 btn border-0 d-flex align-items-center justify-content-center"
            style="z-index:20;width:40px;height:40px;border-radius:50%;background:rgba(0,0,0,.45);color:#fff;backdrop-filter:blur(4px);"
            @click.stop="prev">
      <i class="bi bi-chevron-left"></i>
    </button>

    <!-- 右箭头 -->
    <button v-if="animes.length > 1"
            class="position-absolute top-50 end-0 translate-middle-y me-3 btn border-0 d-flex align-items-center justify-content-center"
            style="z-index:20;width:40px;height:40px;border-radius:50%;background:rgba(0,0,0,.45);color:#fff;backdrop-filter:blur(4px);"
            @click.stop="next">
      <i class="bi bi-chevron-right"></i>
    </button>

    <!-- 指示点 -->
    <div v-if="animes.length > 1"
         class="position-absolute bottom-0 start-50 translate-middle-x mb-2 d-flex gap-2 align-items-center"
         style="z-index:20;">
      <div v-for="(_, idx) in animes" :key="idx"
           class="rounded-pill"
           style="height:3px;cursor:pointer;transition:all .3s ease;"
           :style="{ width: idx===current ? '28px':'8px',
                     background: idx===current ? 'var(--accent)':'rgba(255,255,255,.5)' }"
           @click.stop="go(idx)">
      </div>
    </div>

    <!-- 右上计数 -->
    <div v-if="animes.length > 1"
         class="position-absolute top-0 end-0 m-3" style="z-index:20;">
      <span class="badge px-3 py-2 rounded-pill font-mono"
            style="background:rgba(0,0,0,.5);font-size:10px;backdrop-filter:blur(8px);-webkit-backdrop-filter:blur(8px);">
        {{ current + 1 }} / {{ animes.length }}
      </span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted, onUnmounted } from 'vue'
import OssImage from './OssImage.vue'
import type { Anime } from '@/types'

const props = defineProps<{ animes: Anime[] }>()
defineEmits<{ site: [url?: string] }>()

const current = ref(0)
let timer: ReturnType<typeof setInterval> | null = null

function go(idx: number)  { current.value = idx; restartAuto() }
function next()            { current.value = (current.value + 1) % props.animes.length }
function prev()            { current.value = (current.value - 1 + props.animes.length) % props.animes.length }
function startAuto()       { if (props.animes.length > 1) timer = setInterval(next, 4500) }
function stopAuto()        { if (timer) { clearInterval(timer); timer = null } }
function restartAuto()     { stopAuto(); startAuto() }

watch(() => props.animes, () => { current.value = 0; restartAuto() })
onMounted(startAuto)
onUnmounted(stopAuto)
</script>

<style scoped>
.rounded-4 { border-radius: var(--radius-xl, 24px) !important; }

@media (max-width: 640px) {
  .anime-banner {
    height: 260px !important;
    border-radius: var(--radius-lg) !important;
    margin-bottom: 14px !important;
  }

  .anime-banner h3 {
    font-size: 1.2rem !important;
  }

  .anime-banner button {
    width: 34px !important;
    height: 34px !important;
  }
}

@media (max-width: 390px) {
  .anime-banner {
    height: 230px !important;
  }
}
</style>
