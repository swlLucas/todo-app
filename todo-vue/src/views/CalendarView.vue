<template>
  <div style="min-height:100vh;">
    <div class="container-fluid py-4 px-4" style="max-width:1200px;">
      <Masthead :username="authStore.currentUser?.username ?? ''" :is-admin="authStore.isAdmin" @logout="logout" />

      <div class="row g-4">
        <!-- 左侧：日历 -->
        <div class="col-12 col-lg-9">
          <!-- 日历导航 -->
          <div class="card glass-strong mb-3" style="border-radius:var(--radius-lg);overflow:hidden;">
            <div class="card-body p-4">
              <!-- 月份导航 -->
              <div class="d-flex align-items-center justify-content-between mb-3">
                <div class="calendar-nav-main d-flex align-items-center gap-3 flex-wrap">
                  <button class="btn btn-sm btn-outline-dark px-2" @click="prevMonth">
                    <i class="bi bi-chevron-left"></i>
                  </button>
                  <h5 class="mb-0 fw-bold font-head" style="font-size:1.2rem;letter-spacing:.02em;">
                    {{ year }} 年 {{ month + 1 }} 月
                  </h5>
                  <button class="btn btn-sm btn-outline-dark px-2" @click="nextMonth">
                    <i class="bi bi-chevron-right"></i>
                  </button>
                  <div class="calendar-jump d-flex align-items-center gap-1">
                    <select v-model.number="jumpYear" class="form-select form-select-sm" title="选择年份">
                      <option v-for="y in jumpYears" :key="y" :value="y">{{ y }}</option>
                    </select>
                    <select v-model.number="jumpMonth" class="form-select form-select-sm" title="选择月份">
                      <option v-for="m in 12" :key="m" :value="m - 1">{{ m }}月</option>
                    </select>
                    <button class="btn btn-sm btn-outline-dark px-2" title="跳转到选择的年月" @click="jumpToMonth">
                      <i class="bi bi-arrow-right-circle"></i>
                    </button>
                  </div>
                </div>
                <div class="d-flex align-items-center gap-2">
                  <button class="btn btn-sm" :class="viewMode === 'month' ? 'btn-dark' : 'btn-outline-dark'"
                          @click="viewMode = 'month'">
                    <i class="bi bi-calendar3 me-1"></i>月视图
                  </button>
                  <button class="btn btn-sm" :class="viewMode === 'week' ? 'btn-dark' : 'btn-outline-dark'"
                          @click="viewMode = 'week'">
                    <i class="bi bi-calendar-week me-1"></i>周视图
                  </button>
                  <button class="btn btn-sm btn-primary px-3" @click="goToToday">
                    <i class="bi bi-dot me-1"></i>今天
                  </button>
                </div>
              </div>

              <!-- 周视图 -->
              <template v-if="viewMode === 'week'">
                <div class="week-view">
                  <div v-for="(day, idx) in weekDays" :key="idx"
                       class="week-day-card"
                       :class="{
                         'week-day-today': isToday(day.dateStr),
                         'week-day-selected': selectedDate === day.dateStr
                       }"
                       @click="selectedDate = day.dateStr">
                    <div class="week-day-name">{{ day.name }}</div>
                    <div class="week-day-num" :class="{ 'text-accent fw-bold': isToday(day.dateStr) }">{{ day.num }}</div>
                    <div v-if="day.count > 0" class="week-day-bar-wrap">
                      <div class="week-day-bar" :style="{ width: day.doneRatio * 100 + '%', background: 'var(--accent)' }"></div>
                    </div>
                    <div v-if="day.count > 0" class="week-day-count">{{ day.doneCount }}/{{ day.count }}</div>
                  </div>
                </div>

                <!-- 选中日期的任务 -->
                <div v-if="selectedDate" class="mt-3">
                  <div class="d-flex align-items-center justify-content-between mb-2">
                    <h6 class="mb-0 font-head">
                      <i class="bi bi-list-task me-2"></i>{{ formatDate(selectedDate) }}
                      <span class="text-muted font-mono ms-2" style="font-size:12px;">{{ selectedDate }}</span>
                    </h6>
                    <button class="btn btn-sm btn-outline-dark" @click="jumpToHome(selectedDate)">
                      <i class="bi bi-box-arrow-up-right me-1"></i>完整视图
                    </button>
                  </div>
                  <div v-if="selectedDateTasks.length === 0" class="text-center py-4" style="color:var(--ink-3);font-size:13px;">
                    <i class="bi bi-inbox d-block mb-2" style="font-size:1.4rem;opacity:.3;"></i>
                    该日期没有任务
                  </div>
                  <TransitionGroup v-else name="task-list" tag="div">
                    <TaskItem
                      v-for="(task, i) in selectedDateTasks"
                      :key="task.id"
                      :task="task"
                      :index="i"
                      :style="{ '--i': i }"
                      :readonly="authStore.isGuest"
                      @toggle="onToggle"
                      @delete="onDelete"
                      @update="onUpdate"
                      @copy="onCopy"
                      @tag-click="onTagClick"
                      @lightbox="lightboxUrl = $event"
                    />
                  </TransitionGroup>
                </div>
              </template>

              <!-- 月视图网格 -->
              <template v-if="viewMode === 'month'">
                <div class="cal-grid">
                  <div v-for="h in dayHeaders" :key="h" class="cal-header text-center font-mono">
                    {{ h }}
                  </div>
                  <div v-for="(day, idx) in calendarDays" :key="idx"
                       class="cal-cell"
                       :class="{
                         'cal-cell-today': day !== null && isToday(dateStr(year, month, day)),
                         'cal-cell-selected': day !== null && selectedDate === dateStr(year, month, day),
                         'cal-cell-other': day === null
                       }"
                       @click="day && (selectedDate = dateStr(year, month, day))">
                    <template v-if="day !== null">
                      <div class="cal-day-num" :class="{ 'fw-bold': isToday(dateStr(year, month, day)) }">
                        {{ day }}
                      </div>
                      <div v-if="dayTasks(day).length" class="cal-day-info">
                        <div class="cal-day-count">
                          <span class="cal-dot cal-done"></span>
                          {{ dayTasks(day).filter(t => t.done).length }}
                          <span class="cal-dot cal-active"></span>
                          {{ dayTasks(day).filter(t => !t.done).length }}
                        </div>
                      </div>
                    </template>
                  </div>
                </div>

                <!-- 选中日期的任务 -->
                <div v-if="selectedDate && calendarDays.flat().filter(d => d !== null).length" class="mt-4 pt-3" style="border-top:1px solid var(--border);">
                  <div class="d-flex align-items-center justify-content-between mb-3">
                    <h6 class="mb-0 font-head d-flex align-items-center gap-2">
                      <i class="bi bi-list-task"></i>
                      {{ formatDate(selectedDate) }}
                      <span class="text-muted font-mono" style="font-size:12px;font-weight:400;">{{ selectedDate }}</span>
                    </h6>
                    <button class="btn btn-sm btn-outline-dark" @click="jumpToHome(selectedDate)">
                      <i class="bi bi-box-arrow-up-right me-1"></i>完整视图
                    </button>
                  </div>
                  <div v-if="selectedDateTasks.length === 0" class="text-center py-4" style="color:var(--ink-3);font-size:13px;">
                    <i class="bi bi-inbox d-block mb-2" style="font-size:1.4rem;opacity:.3;"></i>
                    该日期没有任务
                  </div>
                  <TransitionGroup v-else name="task-list" tag="div" class="ps-0">
                    <TaskItem
                      v-for="(task, i) in selectedDateTasks"
                      :key="task.id"
                      :task="task"
                      :index="i"
                      :style="{ '--i': i }"
                      :readonly="authStore.isGuest"
                      @toggle="onToggle"
                      @delete="onDelete"
                      @update="onUpdate"
                      @copy="onCopy"
                      @tag-click="onTagClick"
                      @lightbox="lightboxUrl = $event"
                    />
                  </TransitionGroup>
                </div>
              </template>
            </div>
          </div>
        </div>

        <!-- 右侧：统计 + 快捷 -->
        <div class="col-12 col-lg-3">
          <!-- 统计卡 -->
          <div class="card glass-strong mb-3" style="border-radius:var(--radius-lg);">
            <div class="card-body p-4">
              <div class="font-mono mb-3" style="font-size:9px;letter-spacing:.15em;text-transform:uppercase;color:var(--ink-3);">
                <i class="bi bi-pie-chart me-1"></i>本月概览
              </div>
              <div class="d-flex justify-content-between mb-2">
                <span style="font-size:13px;color:var(--ink-2);">总任务</span>
                <span class="fw-bold font-head" style="font-size:18px;">{{ monthTotal }}</span>
              </div>
              <div class="d-flex justify-content-between mb-2">
                <span style="font-size:13px;color:var(--ink-2);">已完成</span>
                <span class="fw-bold font-head" style="font-size:18px;color:var(--accent);">{{ monthDone }}</span>
              </div>
              <div class="d-flex justify-content-between mb-2">
                <span style="font-size:13px;color:var(--ink-2);">待完成</span>
                <span class="fw-bold font-head" style="font-size:18px;color:var(--ink);">{{ monthActive }}</span>
              </div>
              <div class="progress mt-3" style="height:4px;border-radius:99px;background:var(--accent-glow);">
                <div class="progress-bar" :style="{
                  width: monthProgress + '%',
                  background: 'linear-gradient(90deg, var(--accent), var(--accent-l))',
                  borderRadius: '99px'
                }"></div>
              </div>
              <div class="text-end mt-1 font-mono" style="font-size:11px;color:var(--ink-3);">
                {{ monthProgress }}%
              </div>
            </div>
          </div>

          <!-- 快捷操作卡 -->
          <div class="card glass-strong" style="border-radius:var(--radius-lg);">
            <div class="p-2">
              <p class="font-mono px-3 pt-3 pb-1" style="font-size:9px;letter-spacing:.12em;text-transform:uppercase;color:var(--ink-3);margin:0;">
                <i class="bi bi-grid me-1"></i>快捷
              </p>
              <RouterLink to="/" class="uc-action-btn w-100 text-decoration-none d-block">
                <i class="bi bi-list-check"></i>任务列表
              </RouterLink>
              <RouterLink to="/stats" class="uc-action-btn w-100 text-decoration-none d-block">
                <i class="bi bi-bar-chart-line"></i>数据统计
              </RouterLink>
              <RouterLink to="/anime" class="uc-action-btn w-100 text-decoration-none d-block">
                <i class="bi bi-tv"></i>番剧追踪
              </RouterLink>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>

  <Lightbox :url="lightboxUrl" @close="lightboxUrl = null" />
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useTaskStore } from '@/stores/task'
import { useTagStore } from '@/stores/tag'
import { taskApi } from '@/api/task'
import { useToast } from '@/components/useToast'
import Masthead from '@/components/Masthead.vue'
import TaskItem from '@/components/TaskItem.vue'
import Lightbox from '@/components/Lightbox.vue'
import type { Task, UpdateTaskRequest } from '@/types'

const router = useRouter()
const authStore = useAuthStore()
const taskStore = useTaskStore()
const tagStore = useTagStore()
const { show: showToast, showWithAction } = useToast()

const lightboxUrl = ref<string | null>(null)

// 日历状态
const today = new Date()
const year = ref(today.getFullYear())
const month = ref(today.getMonth()) // 0-based
const jumpYear = ref(year.value)
const jumpMonth = ref(month.value)
const selectedDate = ref<string | null>(null)
const viewMode = ref<'month' | 'week'>('month')

// 当月任务数据
const monthTasks = ref<Task[]>([])

const dayHeaders = ['一', '二', '三', '四', '五', '六', '日']
const jumpYears = computed(() => {
  const current = new Date().getFullYear()
  const start = Math.min(current - 10, year.value - 2)
  const end = Math.max(current + 5, year.value + 2)
  return Array.from({ length: end - start + 1 }, (_, i) => start + i)
})

// 切换月份
function prevMonth() {
  if (month.value === 0) {
    month.value = 11
    year.value--
  } else {
    month.value--
  }
  selectedDate.value = null
}

function nextMonth() {
  if (month.value === 11) {
    month.value = 0
    year.value++
  } else {
    month.value++
  }
  selectedDate.value = null
}

function goToToday() {
  const now = new Date()
  year.value = now.getFullYear()
  month.value = now.getMonth()
  selectedDate.value = todayStr.value
}

function jumpToMonth() {
  year.value = jumpYear.value
  month.value = jumpMonth.value
  selectedDate.value = dateStr(year.value, month.value, 1)
}

// 工具函数
function dateStr(y: number, m: number, d: number): string {
  return `${y}-${String(m + 1).padStart(2, '0')}-${String(d).padStart(2, '0')}`
}

function isToday(ds: string): boolean {
  return ds === todayStr.value
}

const todayStr = computed(() => {
  const t = new Date()
  return `${t.getFullYear()}-${String(t.getMonth() + 1).padStart(2, '0')}-${String(t.getDate()).padStart(2, '0')}`
})

// 计算日历网格（一维数组，每 7 个为一周）
const calendarDays = computed(() => {
  const firstDay = new Date(year.value, month.value, 1)
  const lastDay = new Date(year.value, month.value + 1, 0)
  const startDoW = firstDay.getDay() // 0=Sun
  const startOffset = startDoW === 0 ? 6 : startDoW - 1 // 周一为 0
  const daysInMonth = lastDay.getDate()

  const days: (number | null)[] = []
  for (let i = 0; i < startOffset; i++) days.push(null)
  for (let d = 1; d <= daysInMonth; d++) days.push(d)
  while (days.length % 7 !== 0) days.push(null)
  return days
})

// 获取某天的任务
function dayTasks(day: number): Task[] {
  const ds = dateStr(year.value, month.value, day)
  return monthTasks.value.filter(t => t.taskDate === ds)
}

// 选中日期的任务列表
const selectedDateTasks = computed(() => {
  if (!selectedDate.value) return []
  return monthTasks.value.filter(t => t.taskDate === selectedDate.value)
})

// 本月统计
const monthTotal = computed(() => monthTasks.value.length)
const monthDone = computed(() => monthTasks.value.filter(t => t.done).length)
const monthActive = computed(() => monthTasks.value.filter(t => !t.done).length)
const monthProgress = computed(() => {
  if (!monthTotal.value) return 0
  return Math.round((monthDone.value / monthTotal.value) * 100)
})

// 周视图相关
const weekDays = computed(() => {
  const now = new Date(year.value, month.value, 1)
  // 找到当前月第一周的周一
  const dayOfWeek = now.getDay()
  const mondayOffset = dayOfWeek === 0 ? -6 : 1 - dayOfWeek
  const monday = new Date(now)
  monday.setDate(monday.getDate() + mondayOffset)

  // 找到选中日期所在的周的周一
  if (selectedDate.value) {
    const sd = new Date(selectedDate.value + 'T00:00:00')
    const sdDow = sd.getDay()
    const sdMondayOffset = sdDow === 0 ? -6 : 1 - sdDow
    monday.setFullYear(sd.getFullYear())
    monday.setMonth(sd.getMonth())
    monday.setDate(sd.getDate() + sdMondayOffset)
  }

  const days: { name: string; num: number; dateStr: string; count: number; doneCount: number; doneRatio: number }[] = []
  const names = ['一', '二', '三', '四', '五', '六', '日']
  for (let i = 0; i < 7; i++) {
    const d = new Date(monday)
    d.setDate(monday.getDate() + i)
    const ds = dateStr(d.getFullYear(), d.getMonth(), d.getDate())
    const tasks = monthTasks.value.filter(t => t.taskDate === ds)
    const doneCount = tasks.filter(t => t.done).length
    days.push({
      name: names[i],
      num: d.getDate(),
      dateStr: ds,
      count: tasks.length,
      doneCount,
      doneRatio: tasks.length ? doneCount / tasks.length : 0
    })
  }
  return days
})

// 当月第一天（自动选中）
onMounted(() => {
  selectedDate.value = todayStr.value
  tagStore.fetchAll()
})

// 加载当月任务
async function loadMonth() {
  const start = dateStr(year.value, month.value, 1)
  const lastDay = new Date(year.value, month.value + 1, 0).getDate()
  const end = dateStr(year.value, month.value, lastDay)
  try {
    const res = await taskApi.list('all', 0, 200, start, end)
    monthTasks.value = res.items
  } catch {
    monthTasks.value = []
  }
}

// 监听月份变化
watch([year, month], () => {
  jumpYear.value = year.value
  jumpMonth.value = month.value
  loadMonth()
})
onMounted(() => loadMonth())

// 格式化日期
function formatDate(d: string) {
  if (!d) return ''
  const date = new Date(d + 'T00:00:00')
  const t = new Date(); t.setHours(0, 0, 0, 0)
  const yesterday = new Date(t); yesterday.setDate(t.getDate() - 1)
  const tomorrow = new Date(t); tomorrow.setDate(t.getDate() + 1)
  if (date.getTime() === t.getTime()) return '今天'
  if (date.getTime() === yesterday.getTime()) return '昨天'
  if (date.getTime() === tomorrow.getTime()) return '明天'
  return date.toLocaleDateString('zh-CN', { month: 'long', day: 'numeric', weekday: 'long' })
}

// 跳转到首页
function jumpToHome(date: string) {
  taskStore.setSelectedDate(date)
  router.push('/')
}

// 任务操作
function onToggle(id: number) {
  taskStore.toggleTask(id).then(() => { loadMonth() })
    .catch((e) => showToast(e instanceof Error ? e.message : '更新失败', 'error'))
}

function onDelete(id: number) {
  taskStore.deleteTask(id).then(() => {
    loadMonth()
    showWithAction('已删除', {
      label: '撤销',
      onClick: () => { taskStore.restoreTask(id).then(() => { loadMonth(); showToast('已恢复') }) }
    })
  }).catch((e) => showToast(e instanceof Error ? e.message : '删除失败', 'error'))
}

function onUpdate(id: number, payload: {
  text: string; isSports: boolean; calories?: number; duration?: number
  sportType?: UpdateTaskRequest['sportType']
  priority?: UpdateTaskRequest['priority']
  images: UpdateTaskRequest['images']; links: UpdateTaskRequest['links']; tagIds: number[]
}) {
  taskStore.updateTask(id, payload).then(() => { showToast('已保存'); loadMonth() })
    .catch((e) => showToast(e instanceof Error ? e.message : '保存失败', 'error'))
}

function onCopy(id: number) {
  const copyTargetDate = new Date()
  copyTargetDate.setDate(copyTargetDate.getDate() + 1)
  const dateStr = copyTargetDate.toISOString().slice(0, 10)
  taskStore.copyTask(id, dateStr).then(() => { showToast(`已复制到 ${dateStr}`); loadMonth() })
    .catch((e) => showToast(e instanceof Error ? e.message : '复制失败', 'error'))
}

function onTagClick(tagId: number) {
  taskStore.setFilterTagId(tagId)
  router.push('/')
}

function logout() {
  authStore.logout().then(() => router.push('/login'))
}
</script>

<style scoped>
.font-mono { font-family: var(--font-mono) !important; }
.font-head { font-family: var(--font-head) !important; }

.task-list-enter-active, .task-list-leave-active { transition: all 0.2s ease; }
.task-list-enter-from { opacity: 0; transform: translateY(-8px); }
.task-list-leave-to   { opacity: 0; transform: translateX(20px); }

/* ── 日历网格 ─────────────────────────────── */
.cal-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 2px;
}
.cal-header {
  padding: 8px 4px;
  font-size: 11px;
  letter-spacing: .1em;
  text-transform: uppercase;
  color: var(--ink-3);
  border-bottom: 1px solid var(--border);
}
.cal-cell {
  min-height: 72px;
  padding: 6px;
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: background .15s, box-shadow .15s;
  position: relative;
  border: 1px solid transparent;
}
.cal-cell:hover {
  background: var(--accent-soft);
}
.cal-cell-today {
  border-color: var(--accent-glow) !important;
  background: var(--accent-soft);
}
.cal-cell-selected {
  background: var(--accent-soft) !important;
  box-shadow: inset 0 0 0 1.5px var(--accent);
}
.cal-cell-other {
  visibility: hidden;
}
.cal-day-num {
  font-size: 13px;
  font-weight: 500;
  color: var(--ink);
  line-height: 1.3;
}
.cal-day-info {
  margin-top: 4px;
}
.cal-day-count {
  font-size: 10px;
  font-family: var(--font-mono);
  color: var(--ink-3);
  display: flex;
  align-items: center;
  gap: 3px;
}
.cal-dot {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  display: inline-block;
}
.cal-done {
  background: var(--accent-l);
}
.cal-active {
  background: var(--ink-3);
}

.calendar-jump select {
  width: auto;
  min-width: 76px;
}

@media (max-width: 640px) {
  .calendar-nav-main {
    gap: 8px !important;
  }

  .calendar-jump {
    width: 100%;
  }

  .calendar-jump select {
    flex: 1 1 0;
    min-width: 0;
  }
}

/* ── 周视图 ──────────────────────────────── */
.week-view {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
  margin-bottom: 4px;
}
.week-day-card {
  padding: 12px 8px;
  border-radius: var(--radius-md);
  border: 1px solid var(--border);
  text-align: center;
  cursor: pointer;
  transition: all .15s;
  background: var(--surface);
}
.week-day-card:hover {
  border-color: var(--accent-glow);
  background: var(--accent-soft);
}
.week-day-today {
  border-color: var(--accent) !important;
  box-shadow: 0 0 0 2px var(--accent-glow);
}
.week-day-selected {
  background: var(--accent-soft) !important;
  border-color: var(--accent) !important;
}
.week-day-name {
  font-size: 11px;
  font-family: var(--font-mono);
  color: var(--ink-3);
  margin-bottom: 4px;
}
.week-day-num {
  font-size: 20px;
  font-weight: 600;
  color: var(--ink);
  line-height: 1.2;
  margin-bottom: 6px;
}
.week-day-bar-wrap {
  height: 3px;
  background: var(--accent-glow);
  border-radius: 99px;
  overflow: hidden;
  margin-bottom: 4px;
}
.week-day-bar {
  height: 100%;
  border-radius: 99px;
  transition: width .3s;
}
.week-day-count {
  font-size: 10px;
  font-family: var(--font-mono);
  color: var(--ink-3);
}

/* ── 快捷按钮 ─────────────────────────────── */
.uc-action-btn {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 14px;
  font-size: 13px;
  color: var(--ink-2);
  background: transparent;
  border: none;
  cursor: pointer;
  text-align: left;
  transition: all .18s ease;
  font-family: var(--font-ui);
}
.uc-action-btn i {
  font-size: 14px;
  color: var(--ink-3);
  flex-shrink: 0;
  transition: color .18s ease;
}
.uc-action-btn:hover {
  background: var(--accent-soft);
  color: var(--ink);
}
.uc-action-btn:hover i { color: var(--accent); }
</style>
