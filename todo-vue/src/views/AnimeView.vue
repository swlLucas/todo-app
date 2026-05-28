<template>
  <div style="min-height:100vh;background:var(--bg);">
    <div class="container-fluid py-4 px-4" style="max-width:1200px;">

      <!-- Navbar -->
      <nav class="navbar navbar-expand mb-4 px-4 py-3 rounded-3 glass-strong"
           style="border-radius:var(--radius-lg) !important;">
        <div class="d-flex align-items-center gap-2">
          <i class="bi bi-tv fs-5" style="color:var(--accent);"></i>
          <span class="fw-semibold font-head" style="color:var(--ink);letter-spacing:.02em;">番表</span>
        </div>
        <div class="ms-auto d-flex align-items-center gap-3 flex-wrap">
          <!-- 搜索框 -->
          <div class="input-group input-group-sm" style="width:200px;">
            <span class="input-group-text">
              <i class="bi bi-search" style="color:var(--ink-3);"></i>
            </span>
            <input v-model="searchKeyword" type="text"
                   class="form-control"
                   placeholder="搜索番剧..."
                   @input="onSearch" />
            <button v-if="searchKeyword" class="btn btn-outline-secondary btn-sm"
                    @click="clearSearch">
              <i class="bi bi-x"></i>
            </button>
          </div>
          <span class="d-none d-md-inline font-mono" style="font-size:12px;color:var(--ink-3);">
            {{ animeStore.allAnimes.length }} 部
          </span>
          <button class="btn btn-primary btn-sm fw-semibold" @click="openAdd">
            <i class="bi bi-plus-lg me-1"></i>添加番剧
          </button>
          <RouterLink to="/" class="btn btn-outline-secondary btn-sm">
            <i class="bi bi-list-check me-1"></i>任务
          </RouterLink>
        </div>
      </nav>

      <!-- Tab：播出表 / 已看完 -->
      <ul class="nav nav-pills mb-4 gap-2">
        <li class="nav-item">
          <button class="nav-link px-4 fw-semibold"
                  :class="activeTab === 'schedule' ? 'active' : ''"
                  @click="activeTab = 'schedule'">
            <i class="bi bi-calendar-week me-2"></i>播出表
            <span class="badge ms-2 rounded-pill"
                  :class="activeTab === 'schedule' ? 'bg-white text-primary' : 'bg-secondary'">
              {{ animeStore.allAnimes.length }}
            </span>
          </button>
        </li>
        <li class="nav-item">
          <button class="nav-link px-4 fw-semibold"
                  :class="activeTab === 'completed' ? 'active' : ''"
                  @click="activeTab = 'completed'">
            <i class="bi bi-check-circle me-2"></i>已看完
            <span class="badge ms-2 rounded-pill"
                  :class="activeTab === 'completed' ? 'bg-white text-primary' : 'bg-secondary'">
              {{ animeStore.completed.length }}
            </span>
          </button>
        </li>
      </ul>

      <!-- 加载中 -->
      <div v-if="animeStore.loading" class="text-center py-5">
        <div class="spinner-border" style="color:var(--accent);"></div>
        <p class="mt-3" style="font-size:13px;color:var(--ink-2);">加载中...</p>
      </div>

      <template v-else>

        <!-- ===== 播出表 ===== -->
        <div v-if="activeTab === 'schedule'">

          <!-- 搜索结果 -->
          <template v-if="searchKeyword">
            <div class="mb-3" style="font-size:13px;color:var(--ink-2);">
              搜索「{{ searchKeyword }}」，共 {{ searchResults.length }} 条结果
            </div>
            <div v-if="!searchResults.length" class="text-center py-4" style="color:var(--ink-2);">
              没有找到相关番剧
            </div>
            <div class="row g-3">
              <div v-for="anime in searchResults" :key="anime.id"
                   class="col-6 col-sm-4 col-md-3 col-lg-2">
                <AnimeCard :anime="anime"
                           @edit="openEdit" @delete="onDelete"
                           @add-task="onAddAsTask" @site="openSite"
                           @progress="onProgressChange"
                           @watch-one="onWatchOne" />
              </div>
            </div>
          </template>

          <!-- 正常播出表 -->
          <template v-else>
            <!-- 当前星期番剧轮播图 -->
            <AnimeBanner
                v-if="currentDayAnimes.length"
                :animes="currentDayAnimes"
                @site="openSite"
            />

            <!-- 星期切换 Tab -->
            <div class="d-flex gap-2 mb-4 overflow-auto pb-1" style="scrollbar-width:none;">
              <button v-for="d in 7" :key="d"
                      class="btn btn-sm flex-shrink-0 position-relative"
                      :class="selectedWeekday === d ? 'btn-primary fw-bold' : 'btn-outline-secondary'"
                      style="min-width:68px;"
                      @click="selectedWeekday = d">
                {{ weekdayName(d) }}
                <!-- 今天标记 -->
                <span v-if="todayNum === d"
                      class="position-absolute top-0 end-0 translate-middle badge rounded-pill bg-danger"
                      style="font-size:9px;padding:3px 5px;">今</span>
                <!-- 番剧数量 -->
                <span v-if="(animeStore.grouped[d]?.length ?? 0) > 0"
                      class="d-block mt-1" style="font-size:10px;opacity:.7;">
                  {{ animeStore.grouped[d]?.length }}部
                </span>
              </button>
            </div>

            <!-- 当前星期标题 -->
            <div class="d-flex align-items-center gap-3 mb-3">
              <h5 class="mb-0 fw-bold" style="color:var(--ink);">
                {{ weekdayName(selectedWeekday) }}
                <span v-if="todayNum === selectedWeekday"
                      class="badge bg-danger ms-2" style="font-size:12px;">今天</span>
              </h5>
              <span style="font-size:13px;color:var(--ink-2);">
                {{ currentDayAnimes.length }} 部番剧
              </span>
            </div>

            <!-- 当前星期的番剧网格 -->
            <div v-if="!currentDayAnimes.length"
                 class="text-center py-5 rounded-3"
                 style="background:var(--surface);border:1px dashed var(--border-h);">
              <i class="bi bi-calendar-x" style="font-size:2.5rem;color:var(--ink-3);"></i>
              <p class="mt-3 mb-0" style="color:var(--ink-2);">{{ weekdayName(selectedWeekday) }}没有番剧</p>
              <button class="btn btn-outline-primary btn-sm mt-3" @click="openAdd">
                <i class="bi bi-plus me-1"></i>添加番剧
              </button>
            </div>

            <div v-else class="row g-3">
              <div v-for="anime in currentDayAnimes" :key="anime.id"
                   class="col-6 col-sm-4 col-md-3 col-lg-2">
                <AnimeCard :anime="anime"
                           @edit="openEdit" @delete="onDelete"
                           @add-task="onAddAsTask" @site="openSite"
                           @progress="onProgressChange"
                           @watch-one="onWatchOne" />
              </div>
            </div>
          </template>
        </div>

        <!-- ===== 已看完 ===== -->
        <div v-if="activeTab === 'completed'">
          <div v-if="!animeStore.completed.length" class="text-center py-5">
            <i class="bi bi-check-circle" style="font-size:3rem;color:var(--ink-3);"></i>
            <p class="mt-3" style="color:var(--ink-2);">还没有看完的番剧</p>
          </div>
          <div v-else class="row g-3">
            <div v-for="anime in animeStore.completed" :key="anime.id"
                 class="col-6 col-sm-4 col-md-3 col-lg-2">
              <div class="anime-card rounded-3 overflow-hidden position-relative"
                   style="background:var(--surface);cursor:pointer;border:1px solid var(--border);"
                   @click="openSite(anime.siteUrl)">
                <div class="position-relative" style="height:160px;overflow:hidden;background:var(--bg2);">
                  <OssImage v-if="anime.coverUrl" :src="anime.coverUrl"
                       img-style="width:100%;height:100%;object-fit:cover;display:block;" />
                  <div v-else class="w-100 h-100 d-flex align-items-center justify-content-center"
                       style="background:var(--bg2);">
                    <i class="bi bi-image text-secondary" style="font-size:2rem;"></i>
                  </div>
                  <div class="position-absolute top-0 start-0 w-100 h-100 d-flex align-items-center justify-content-center"
                       style="background:rgba(0,0,0,0.35);">
                    <span class="badge bg-success px-3 py-2" style="font-size:12px;">
                      <i class="bi bi-check-circle me-1"></i>已看完
                    </span>
                  </div>
                  <div class="position-absolute top-0 end-0 m-1 d-flex gap-1 anime-actions"
                       @click.stop>
                    <button class="btn btn-sm btn-dark btn-icon" @click="openEdit(anime)">
                      <i class="bi bi-pencil" style="font-size:11px;"></i>
                    </button>
                    <button class="btn btn-sm btn-danger btn-icon" @click="onDelete(anime)">
                      <i class="bi bi-trash3" style="font-size:11px;"></i>
                    </button>
                  </div>
                </div>
                <div class="p-2">
                  <div class="fw-semibold text-truncate mb-1"
                       style="font-size:12px;color:var(--ink);">{{ anime.name }}</div>
                  <div style="font-size:11px;color:var(--ink-2);">
                    {{ anime.currentEp }}/{{ anime.totalEp ?? '?' }} 话
                  </div>
                  <button class="btn btn-sm btn-outline-secondary w-100 mt-2 py-1"
                          style="font-size:11px;"
                          @click.stop="openEdit(anime)">
                    <i class="bi bi-arrow-return-left me-1"></i>修改状态
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

      </template>
    </div>
  </div>

  <!-- 今日播出提醒弹窗 -->
  <Transition name="fade">
    <div v-if="showTodayModal && todayAnime"
         class="position-fixed top-0 start-0 w-100 h-100 d-flex align-items-center justify-content-center"
         style="background:rgba(0,0,0,0.7);z-index:1050;"
         @click.self="showTodayModal = false">
      <div class="card border-0 shadow-lg overflow-hidden" style="width:320px;background:var(--surface);">
        <div class="position-relative" style="height:160px;overflow:hidden;">
          <OssImage v-if="todayAnime.coverUrl" :src="todayAnime.coverUrl"
               img-style="width:100%;height:100%;object-fit:cover;display:block;" />
          <div v-else class="w-100 h-100" style="background:var(--bg2);"></div>
          <div class="position-absolute top-0 start-0 w-100 h-100"
               style="background:linear-gradient(to bottom,transparent 40%,rgba(0,0,0,0.85))"></div>
          <div class="position-absolute bottom-0 start-0 p-3">
            <div class="badge bg-warning text-dark mb-1" style="font-size:11px;">
              <i class="bi bi-bell-fill me-1"></i>今天更新啦！
            </div>
            <div class="text-white fw-bold" style="font-size:16px;">{{ todayAnime.name }}</div>
          </div>
        </div>
        <div class="p-3">
          <div class="mb-3" style="font-size:13px;color:var(--ink-2);">
            <i class="bi bi-collection-play me-1"></i>
            当前进度：第 {{ todayAnime.currentEp }} / {{ todayAnime.totalEp ?? '?' }} 话
          </div>
          <div class="d-flex gap-2">
            <button class="btn btn-primary btn-sm flex-fill fw-semibold"
                    @click="openSite(todayAnime!.siteUrl); showTodayModal = false">
              <i class="bi bi-play-fill me-1"></i>去看番
            </button>
            <button class="btn btn-outline-secondary btn-sm" @click="showTodayModal = false">
              稍后
            </button>
          </div>
        </div>
      </div>
    </div>
  </Transition>

  <!-- 新增/编辑弹窗 -->
  <AnimeFormModal modal-id="animeModal" :edit-target="editTarget"
                  @saved="onSaved" ref="modalRef" />

  <!-- 加入待办：日期选择弹窗 -->
  <div class="modal fade" id="addTaskModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-sm">
      <div class="modal-content border-0 shadow">
        <div class="modal-header border-0 pb-0">
          <h6 class="modal-title fw-bold">
            <i class="bi bi-calendar-plus me-2" style="color:var(--accent);"></i>加入待办
          </h6>
          <button type="button" class="btn-close" data-bs-dismiss="modal" />
        </div>
        <div class="modal-body">
          <p class="text-muted mb-3" style="font-size:13px;">
            将「{{ addTaskTarget?.name }}」加入哪天的待办？
          </p>
          <input v-model="addTaskDate" type="date" class="form-control form-control-sm" />
        </div>
        <div class="modal-footer border-0 pt-0">
          <button type="button" class="btn btn-outline-secondary btn-sm"
                  data-bs-dismiss="modal">取消</button>
          <button type="button" class="btn btn-primary btn-sm px-4 fw-semibold"
                  :disabled="addingTask" @click="confirmAddAsTask">
            <span v-if="addingTask" class="spinner-border spinner-border-sm me-1"></span>
            <i v-else class="bi bi-check-lg me-1"></i>确认
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRoute, useRouter, RouterLink } from 'vue-router'
// @ts-ignore
import { Modal } from 'bootstrap'
import { useAnimeStore } from '@/stores/anime'
import { useAuthStore } from '@/stores/auth'
import { animeApi } from '@/api/anime'
import { useToast } from '@/components/useToast'
import AnimeFormModal from '@/components/AnimeFormModal.vue'
import AnimeCard from '@/components/AnimeCard.vue'
import AnimeBanner from '@/components/AnimeBanner.vue'
import OssImage from '@/components/OssImage.vue'
import type { Anime, AnimeSaveRequest } from '@/types'

const animeStore = useAnimeStore()
const authStore  = useAuthStore()
const router     = useRouter()
const { show: showToast } = useToast()

const activeTab       = ref<'schedule' | 'completed'>('schedule')
const selectedWeekday = ref(0)
const editTarget      = ref<Anime | null>(null)
const modalRef        = ref<InstanceType<typeof AnimeFormModal>>()
const addTaskTarget   = ref<Anime | null>(null)
const addTaskDate     = ref(new Date().toISOString().slice(0, 10))
const addingTask      = ref(false)
const searchKeyword   = ref('')
const searchResults   = ref<Anime[]>([])
const todayAnime      = ref<Anime | null>(null)
const showTodayModal  = ref(false)

const todayNum = computed(() => {
  const d = new Date().getDay()
  return d === 0 ? 7 : d
})

const currentDayAnimes = computed(() =>
    animeStore.grouped[selectedWeekday.value] ?? []
)

const WEEKDAYS = ['', '周一', '周二', '周三', '周四', '周五', '周六', '周日']
function weekdayName(d: number) { return WEEKDAYS[d] ?? '' }

// 今日番剧弹窗（同天只弹一次）
function checkTodayAnime() {
  const todayKey = `anime_today_shown_${new Date().toISOString().slice(0, 10)}`
  if (sessionStorage.getItem(todayKey)) return
  animeApi.today().then(anime => {
    if (anime) {
      todayAnime.value = anime
      showTodayModal.value = true
      sessionStorage.setItem(todayKey, '1')
    }
  }).catch(() => {})
}

// -------- 无操作自动登出 --------
const IDLE_TIMEOUT = 2 * 60 * 60 * 1000
const WARN_BEFORE  = 5 * 60 * 1000
let idleTimer: ReturnType<typeof setTimeout> | null = null
let warnTimer: ReturnType<typeof setTimeout> | null = null

function resetIdleTimer() {
  if (idleTimer) clearTimeout(idleTimer)
  if (warnTimer) clearTimeout(warnTimer)
  warnTimer = setTimeout(() => showToast('即将因长时间未操作自动登出，请保存工作', 'error'), IDLE_TIMEOUT - WARN_BEFORE)
  idleTimer = setTimeout(() => {
    showToast('长时间未操作，已自动登出', 'error')
    authStore.logout().then(() => router.push('/login'))
  }, IDLE_TIMEOUT)
}

const IDLE_EVENTS = ['mousemove', 'keydown', 'click', 'scroll', 'touchstart']

onMounted(() => {
  animeStore.fetchAll()
  selectedWeekday.value = todayNum.value
  checkTodayAnime()
  resetIdleTimer()
  IDLE_EVENTS.forEach(e => window.addEventListener(e, resetIdleTimer, { passive: true }))
})

onUnmounted(() => {
  if (idleTimer) clearTimeout(idleTimer)
  if (warnTimer) clearTimeout(warnTimer)
  IDLE_EVENTS.forEach(e => window.removeEventListener(e, resetIdleTimer))
})

const route = useRoute()
watch(() => route.path, (path) => {
  if (path === '/anime') {
    animeStore.fetchAll()
    checkTodayAnime()
  }
})

// -------- 搜索 --------
let searchTimer: ReturnType<typeof setTimeout> | null = null
function onSearch() {
  if (searchTimer) clearTimeout(searchTimer)
  if (!searchKeyword.value.trim()) { searchResults.value = []; return }
  searchTimer = setTimeout(() => {
    animeApi.search(searchKeyword.value).then(r => { searchResults.value = r }).catch(() => {})
  }, 300)
}
function clearSearch() { searchKeyword.value = ''; searchResults.value = [] }

// -------- CRUD --------
function openAdd() {
  editTarget.value = null; modalRef.value?.reset()
  new Modal(document.getElementById('animeModal')!).show()
}
function openEdit(anime: Anime) {
  editTarget.value = anime
  new Modal(document.getElementById('animeModal')!).show()
}
function openSite(url?: string) {
  if (url) window.open(url, '_blank', 'noopener noreferrer')
}

function onSaved(data: AnimeSaveRequest, id?: number) {
  const promise = id ? animeStore.updateAnime(id, data) : animeStore.addAnime(data)
  promise.then(() => {
    showToast(id ? '已保存' : '已添加')
    if (data.status === 'completed') activeTab.value = 'completed'
    else if (activeTab.value === 'completed') activeTab.value = 'schedule'
    if (!id && data.status !== 'completed') selectedWeekday.value = data.weekday
    Modal.getInstance(document.getElementById('animeModal')!)?.hide()
  }).catch((e: unknown) => {
    showToast(e instanceof Error ? e.message : '操作失败', 'error')
  })
}

function onAddAsTask(anime: Anime) {
  addTaskTarget.value = anime
  addTaskDate.value   = new Date().toISOString().slice(0, 10)
  new Modal(document.getElementById('addTaskModal')!).show()
}

function confirmAddAsTask() {
  if (!addTaskTarget.value) return
  addingTask.value = true
  animeApi.addAsTask(addTaskTarget.value.id, addTaskDate.value).then(() => {
    showToast(`已将「${addTaskTarget.value!.name}」加入 ${addTaskDate.value} 的待办`)
    Modal.getInstance(document.getElementById('addTaskModal')!)?.hide()
  }).catch((e: unknown) => {
    showToast(e instanceof Error ? e.message : '操作失败', 'error')
  }).finally(() => { addingTask.value = false })
}

function onDelete(anime: Anime) {
  if (!confirm(`确定删除「${anime.name}」？`)) return
  animeStore.deleteAnime(anime.id).then(() => showToast('已删除'))
      .catch((e: unknown) => showToast(e instanceof Error ? e.message : '删除失败', 'error'))
}

function onProgressChange(anime: Anime, ep: number) {
  if (ep < 0) return
  animeStore.updateProgress(anime.id, ep)
      .catch((e: unknown) => showToast(e instanceof Error ? e.message : '更新失败', 'error'))
}

async function onWatchOne(anime: Anime) {
  try {
    const resp = await animeStore.watchOne(anime.id)
    if (resp.autoArchived) {
      showToast(`🎉 看完了《${anime.name}》！已归档`)
    } else {
      showToast(`已记录第 ${resp.anime.currentEp} 话`)
    }
  } catch (e: unknown) {
    showToast(e instanceof Error ? e.message : '记录失败', 'error')
  }
}
</script>

<style scoped>
.font-mono { font-family: 'JetBrains Mono', monospace; }
.anime-card { transition: transform .2s, box-shadow .2s; }
.anime-card:hover { transform: translateY(-3px); box-shadow: 0 8px 24px rgba(37,99,235,.15); }
.anime-actions { opacity: 0; transition: opacity .15s; }
.anime-card:hover .anime-actions { opacity: 1; }
.btn-icon { width:26px;height:26px;padding:0;display:flex;align-items:center;justify-content:center;border-radius:4px !important; }
.fade-enter-active,.fade-leave-active { transition: opacity .2s ease; }
.fade-enter-from,.fade-leave-to { opacity: 0; }

@media (max-width: 640px) {
  .anime-actions {
    opacity: 1;
  }

  .nav-pills {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    width: 100%;
    gap: 6px !important;
  }

  .nav-pills .nav-item,
  .nav-pills .nav-link {
    width: 100%;
  }

  .nav-pills .nav-link {
    padding: 7px 8px !important;
    text-align: center;
  }
}

@media (max-width: 390px) {
  :deep(.anime-card .p-2) {
    padding: 8px !important;
  }
}
</style>
