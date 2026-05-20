<template>
  <div style="min-height:100vh;background:var(--bg);">
    <div class="container-fluid py-4 px-4" style="max-width:1200px;">

      <!-- Navbar -->
      <nav class="navbar navbar-expand mb-4 px-4 py-3 rounded-3 glass-strong"
           style="border-radius:var(--radius-lg) !important;">
        <div class="d-flex align-items-center gap-2">
          <i class="bi bi-bar-chart-line-fill fs-5" style="color:var(--accent);"></i>
          <span class="fw-semibold font-head" style="color:var(--ink);letter-spacing:.02em;">数据看板</span>
        </div>
        <div class="ms-auto d-flex align-items-center gap-2 flex-wrap">
          <!-- 时间范围 tab -->
          <div class="btn-group btn-group-sm" role="group">
            <button v-for="r in ranges" :key="r.value"
                    class="btn"
                    :class="range === r.value ? 'btn-primary' : 'btn-outline-secondary'"
                    @click="setRange(r.value)">
              {{ r.label }}
            </button>
          </div>
          <RouterLink to="/" class="btn btn-outline-secondary btn-sm ms-2">
            <i class="bi bi-list-check me-1"></i>任务
          </RouterLink>
        </div>
      </nav>

      <!-- Loading -->
      <div v-if="loading" class="text-center py-5" style="color:var(--ink-2);">
        <div class="spinner-border" role="status" style="color:var(--accent);"></div>
        <div class="mt-3 small">加载中...</div>
      </div>

      <!-- Error -->
      <div v-else-if="error" class="alert alert-danger">{{ error }}</div>

      <!-- Content -->
      <template v-else-if="data">
        <!-- 4 张数据卡 -->
        <div class="row g-3 mb-4">
          <div class="col-6 col-md-3">
            <div class="stat-card">
              <div class="stat-label"><i class="bi bi-check2-circle me-1"></i>完成率</div>
              <div class="stat-value">{{ percent(data.completion.completionRate) }}</div>
              <div class="stat-sub">
                {{ data.completion.doneTasks }} / {{ data.completion.totalTasks }} 任务
              </div>
            </div>
          </div>
          <div class="col-6 col-md-3">
            <div class="stat-card">
              <div class="stat-label"><i class="bi bi-fire me-1"></i>连续打卡</div>
              <div class="stat-value">{{ data.completion.currentStreak }}<small> 天</small></div>
              <div class="stat-sub">最长 {{ data.completion.longestStreak }} 天</div>
            </div>
          </div>
          <div class="col-6 col-md-3">
            <div class="stat-card">
              <div class="stat-label"><i class="bi bi-stopwatch me-1"></i>累计运动</div>
              <div class="stat-value">{{ data.sports.totalMinutes }}<small> 分</small></div>
              <div class="stat-sub">
                {{ data.sports.totalCalories }} 卡 · {{ data.sports.activeDays }} 天
              </div>
            </div>
          </div>
          <div class="col-6 col-md-3">
            <div class="stat-card">
              <div class="stat-label"><i class="bi bi-tv me-1"></i>已完成番剧</div>
              <div class="stat-value">{{ data.anime.completed }}</div>
              <div class="stat-sub">追番 {{ data.anime.totalEpisodesWatched }} 话</div>
            </div>
          </div>
        </div>

        <!-- 热力图 -->
        <div class="chart-card mb-4">
          <div class="chart-title">
            <i class="bi bi-calendar3 me-2"></i>任务打卡热力图
            <span class="ms-2 small" style="color:var(--ink-3);">注册日 → 今天</span>
          </div>
          <v-chart class="chart" :option="heatmapOption" autoresize />
        </div>

        <div class="row g-3 mb-4">
          <!-- 完成数折线 -->
          <div class="col-12 col-lg-6">
            <div class="chart-card">
              <div class="chart-title">
                <i class="bi bi-graph-up me-2"></i>每日完成趋势
              </div>
              <v-chart class="chart" :option="completionLineOption" autoresize />
            </div>
          </div>
          <!-- 运动折线 -->
          <div class="col-12 col-lg-6">
            <div class="chart-card">
              <div class="chart-title">
                <i class="bi bi-activity me-2"></i>运动时长趋势
              </div>
              <v-chart class="chart" :option="sportsLineOption" autoresize />
            </div>
          </div>
        </div>

        <div v-if="sportTypeRows.length" class="chart-card mb-4">
          <div class="chart-title">
            <i class="bi bi-diagram-3 me-2"></i>运动类型分布
          </div>
          <v-chart class="chart chart-pie" :option="sportTypePieOption" autoresize />
        </div>

        <!-- 番剧饼图 -->
        <div class="chart-card mb-4">
          <div class="chart-title">
            <i class="bi bi-pie-chart me-2"></i>番剧状态分布
          </div>
          <v-chart class="chart chart-pie" :option="animePieOption" autoresize />
        </div>
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { RouterLink } from 'vue-router'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { HeatmapChart, LineChart, PieChart } from 'echarts/charts'
import {
  GridComponent,
  CalendarComponent,
  TooltipComponent,
  VisualMapComponent,
  LegendComponent,
  TitleComponent
} from 'echarts/components'
import VChart from 'vue-echarts'

import { statsApi } from '@/api/stats'
import { sportTypeLabel } from '@/constants/sports'
import type { DashboardStats, StatsRange, HeatmapDay, DailySports, SportTypeSummary } from '@/types'

use([
  CanvasRenderer,
  HeatmapChart, LineChart, PieChart,
  GridComponent, CalendarComponent, TooltipComponent,
  VisualMapComponent, LegendComponent, TitleComponent
])

const ranges: { value: StatsRange; label: string }[] = [
  { value: '7d',  label: '7 天' },
  { value: '30d', label: '30 天' },
  { value: '90d', label: '90 天' },
  { value: 'all', label: '全部' }
]

const range = ref<StatsRange>('30d')
const data = ref<DashboardStats | null>(null)
const loading = ref(true)
const error = ref('')

const percent = (rate: number) => `${(rate * 100).toFixed(1)}%`

async function load() {
  loading.value = true
  error.value = ''
  try {
    data.value = await statsApi.dashboard(range.value)
  } catch (e: any) {
    error.value = e?.message || '加载失败'
  } finally {
    loading.value = false
  }
}

function setRange(r: StatsRange) {
  if (range.value === r) return
  range.value = r
}

watch(range, load)
onMounted(load)

// ── Charts ──────────────────────────────────────────────────────────────────

const ACCENT = '#2563eb'
const INK = '#1a2540'
const INK_2 = '#4a6080'
const GRID_LINE = 'rgba(59,130,246,.1)'
const SPORT_COLORS = ['#2563eb', '#ef4444', '#10b981', '#f59e0b', '#8b5cf6', '#06b6d4', '#64748b', '#ec4899']

const heatmapOption = computed(() => {
  if (!data.value) return {}
  const days: HeatmapDay[] = data.value.completion.heatmap || []
  const start = data.value.sinceDate ? new Date(data.value.sinceDate) : new Date()
  // 热力图始终从注册日起，不跟着 range
  const fullStart = days.length ? days[0].date : data.value.untilDate
  const fullEnd = data.value.untilDate
  const max = days.reduce((m, d) => Math.max(m, d.count), 1)

  return {
    tooltip: {
      formatter: (p: any) => `${p.value[0]}<br/>完成 ${p.value[1]} 个任务`
    },
    visualMap: {
      min: 0,
      max,
      calculable: false,
      orient: 'horizontal',
      left: 'center',
      bottom: 0,
      inRange: { color: ['#e8efff', '#bfdbfe', '#93c5fd', '#3b82f6', ACCENT] },
      textStyle: { color: INK_2 }
    },
    calendar: {
      top: 30,
      left: 50,
      right: 20,
      bottom: 40,
      cellSize: ['auto', 14],
      range: [fullStart, fullEnd],
      itemStyle: { color: '#f0f5ff', borderColor: '#e8efff', borderWidth: 2 },
      splitLine: { show: false },
      yearLabel: { show: false },
      monthLabel: { color: INK_2, fontSize: 11 },
      dayLabel: { color: INK_2, fontSize: 10, nameMap: ['日','一','二','三','四','五','六'] }
    },
    series: {
      type: 'heatmap',
      coordinateSystem: 'calendar',
      data: days.map(d => [d.date, d.count])
    }
  }
})

const completionLineOption = computed(() => {
  if (!data.value) return {}
  // 用 heatmap 的 date+count 子集（在 since 之后）作为完成数序列
  const since = data.value.sinceDate
  const filtered = (data.value.completion.heatmap || [])
    .filter(d => d.date >= since)
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 20, bottom: 30 },
    xAxis: {
      type: 'category',
      data: filtered.map(d => d.date),
      axisLine: { lineStyle: { color: GRID_LINE } },
      axisLabel: { color: INK_2, fontSize: 10 }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: GRID_LINE } },
      axisLabel: { color: INK_2, fontSize: 10 }
    },
    series: [{
      type: 'line',
      name: '已完成',
      data: filtered.map(d => d.count),
      smooth: true,
      symbol: 'circle',
      symbolSize: 6,
      itemStyle: { color: ACCENT },
      lineStyle: { width: 2, color: ACCENT },
      areaStyle: {
        color: {
          type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(37,99,235,0.2)' },
            { offset: 1, color: 'rgba(37,99,235,0.0)' }
          ]
        }
      }
    }]
  }
})

const sportsLineOption = computed(() => {
  if (!data.value) return {}
  const daily: DailySports[] = data.value.sports.daily || []
  return {
    tooltip: { trigger: 'axis' },
    legend: { textStyle: { color: INK_2 }, top: 0 },
    grid: { left: 40, right: 50, top: 30, bottom: 30 },
    xAxis: {
      type: 'category',
      data: daily.map(d => d.date),
      axisLine: { lineStyle: { color: GRID_LINE } },
      axisLabel: { color: INK_2, fontSize: 10 }
    },
    yAxis: [
      {
        type: 'value', name: '分钟',
        nameTextStyle: { color: INK_2 },
        splitLine: { lineStyle: { color: GRID_LINE } },
        axisLabel: { color: INK_2, fontSize: 10 }
      },
      {
        type: 'value', name: '卡',
        nameTextStyle: { color: INK_2 },
        splitLine: { show: false },
        axisLabel: { color: INK_2, fontSize: 10 }
      }
    ],
    series: [
      {
        name: '时长', type: 'line', smooth: true,
        data: daily.map(d => d.minutes),
        itemStyle: { color: '#3b82f6' }, lineStyle: { width: 2 }
      },
      {
        name: '卡路里', type: 'line', smooth: true, yAxisIndex: 1,
        data: daily.map(d => d.calories),
        itemStyle: { color: '#f59e0b' }, lineStyle: { width: 2 }
      }
    ]
  }
})

const sportTypeRows = computed<SportTypeSummary[]>(() => data.value?.sports.byType ?? [])

const sportTypePieOption = computed(() => ({
  tooltip: {
    trigger: 'item',
    formatter: (params: any) => {
      const item = sportTypeRows.value[params.dataIndex]
      if (!item) return ''
      return `${params.name}<br/>${item.totalMinutes} 分钟<br/>${item.totalCalories} 卡<br/>${item.taskCount} 次`
    }
  },
  legend: { bottom: 0, textStyle: { color: INK_2 } },
  color: SPORT_COLORS,
  series: [{
    name: '运动类型',
    type: 'pie',
    radius: ['42%', '68%'],
    center: ['50%', '44%'],
    avoidLabelOverlap: true,
    label: { formatter: '{b}', color: INK },
    data: sportTypeRows.value.map(row => ({
      name: sportTypeLabel(row.sportType),
      value: row.totalMinutes || row.taskCount
    }))
  }]
}))

const animePieOption = computed(() => {
  if (!data.value) return {}
  const a = data.value.anime
  return {
    tooltip: { trigger: 'item', formatter: '{b}: {c} 部 ({d}%)' },
    legend: { bottom: 10, textStyle: { color: INK_2 } },
    series: [{
      type: 'pie',
      radius: ['40%', '65%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: true,
      label: { color: INK, fontSize: 12 },
      labelLine: { lineStyle: { color: GRID_LINE } },
      data: [
        { value: a.watching,  name: '在追', itemStyle: { color: ACCENT } },
        { value: a.completed, name: '已完成', itemStyle: { color: '#3b82f6' } },
        { value: a.dropped,   name: '弃番', itemStyle: { color: '#ef4444' } },
        { value: a.plan,      name: '想看', itemStyle: { color: '#9ca3af' } }
      ].filter(d => d.value > 0)
    }]
  }
})
</script>

<style scoped>
.font-mono { font-family: ui-monospace, SFMono-Regular, Menlo, monospace; letter-spacing: .04em; }

.stat-card {
  background: rgba(255,255,255,.95);
  border: 1px solid var(--border);
  border-radius: 12px;
  padding: 18px 20px;
  height: 100%;
  box-shadow: 0 2px 12px rgba(37,99,235,.07);
}
.stat-label { color: var(--ink-3); font-size: 12px; letter-spacing: .04em; }
.stat-value {
  color: var(--accent);
  font-family: ui-monospace, SFMono-Regular, Menlo, monospace;
  font-size: 28px;
  font-weight: 700;
  margin-top: 6px;
  line-height: 1.2;
}
.stat-value small { font-size: 14px; color: var(--ink-2); font-weight: 400; margin-left: 2px; }
.stat-sub { color: var(--ink-3); font-size: 11px; margin-top: 4px; }

.chart-card {
  background: rgba(255,255,255,.95);
  border: 1px solid var(--border);
  border-radius: 12px;
  padding: 18px 20px;
  box-shadow: 0 2px 12px rgba(37,99,235,.07);
}
.chart-title {
  color: var(--ink);
  font-size: 13px;
  font-weight: 600;
  letter-spacing: .03em;
  margin-bottom: 12px;
}
.chart { height: 240px; width: 100%; }
.chart-pie { height: 320px; }

@media (max-width: 640px) {
  .stat-card {
    padding: 14px 12px;
  }

  .stat-label {
    font-size: 11px;
  }

  .stat-value {
    font-size: 23px;
  }

  .chart-card {
    padding: 14px 12px;
    overflow: hidden;
  }

  .chart {
    height: 220px;
  }

  .chart-pie {
    height: 280px;
  }
}

@media (max-width: 390px) {
  .chart {
    height: 205px;
  }
}
</style>
