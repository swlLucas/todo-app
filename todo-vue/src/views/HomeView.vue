<template>
  <div style="min-height:100vh;">
    <div class="container-fluid py-4 px-4" style="max-width:1200px;">

      <!-- Navbar -->
      <Masthead :username="authStore.currentUser?.username ?? ''" :is-admin="authStore.isAdmin" @logout="logout" />

      <div class="row g-4">

        <!-- 左侧：日期导航 + 统计 -->
        <div class="col-12 col-lg-3 order-2 order-lg-1 mobile-context-column">

              <!-- 统计卡 — 精炼玻璃风格 -->
          <div class="card stats-card glass-strong mb-3" style="border-radius:var(--radius-lg);overflow:hidden;">
            <div class="card-body p-4">
              <div class="d-flex align-items-center justify-content-between mb-3">
                <span class="font-mono" style="font-size:9px;letter-spacing:.15em;text-transform:uppercase;color:var(--ink-3);">
                  <i class="bi bi-list-check me-1"></i>今日任务
                </span>
                <div class="d-flex align-items-center gap-2">
                  <span style="font-size:11px;color:var(--ink-3);font-family:var(--font-mono);">完成率</span>
                  <span class="fw-bold font-head" style="font-size:22px;color:var(--accent);line-height:1;">{{ progressPct }}<span style="font-size:13px;color:var(--ink-3);">%</span></span>
                </div>
              </div>

              <div class="d-flex align-items-end gap-4">
                <div>
                  <div class="fw-bold font-head" style="font-size:2.6rem;line-height:1;color:var(--ink);letter-spacing:-.03em;">
                    {{ taskStore.totalCount }}
                  </div>
                  <div style="font-size:12px;color:var(--ink-2);margin-top:6px;font-family:var(--font-mono);">
                    <span style="color:var(--accent);font-weight:600;">{{ taskStore.activeCount }}</span> 待完成
                    <span style="color:var(--ink-3);margin:0 6px;">·</span>
                    {{ taskStore.doneCount }} 已完成
                  </div>
                </div>
              </div>

              <div class="progress mt-3" style="height:4px;border-radius:99px;background:var(--accent-glow);">
                <div class="progress-bar" :style="{
                  width: progressPct + '%',
                  background: 'linear-gradient(90deg, var(--accent), var(--accent-l))',
                  borderRadius: '99px'
                }"></div>
              </div>
            </div>
          </div>

          <!-- 日期导航 -- 精炼 -->
          <div class="card glass-strong" style="border-radius:var(--radius-lg);overflow:hidden;">
            <div class="card-header" style="background:transparent !important;border:none;padding:16px 18px 8px;">
              <div class="d-flex align-items-center justify-content-between">
                <span class="fw-semibold font-head" style="font-size:13px;letter-spacing:.02em;">
                  <i class="bi bi-calendar3 me-2" style="color:var(--ink-3);"></i>日期
                </span>
                <button
                  class="btn btn-sm"
                  :class="taskStore.selectedDate === todayStr ? 'btn-primary' : 'btn-outline-dark'"
                  style="font-size:10px;padding:2px 10px;letter-spacing:.06em;"
                  @click="taskStore.setSelectedDate(todayStr)"
                >今天</button>
              </div>
            </div>
            <div class="p-0">
              <!-- 日期搜索 -->
              <div class="px-3 pb-2">
                <div class="input-group input-group-sm">
                  <span class="input-group-text"><i class="bi bi-search text-muted"></i></span>
                  <input
                    v-model="dateSearch"
                    type="date"
                    class="form-control"
                    placeholder="跳转到日期"
                    @change="onDateSearch"
                  />
                </div>
              </div>

              <!-- 日期列表 -->
              <div style="max-height:420px;overflow-y:auto;">
                <div v-if="!taskStore.availableDates.length" class="text-center py-5" style="font-size:13px;color:var(--ink-3);">
                  <i class="bi bi-inbox d-block mb-2" style="font-size:1.4rem;opacity:.3;"></i>
                  暂无任务记录
                </div>
                <button
                  v-for="date in visibleDates"
                  :key="date"
                  class="date-btn w-100 text-start border-0 d-flex align-items-center justify-content-between"
                  :class="{ 'date-btn-active': taskStore.selectedDate === date }"
                  @click="taskStore.setSelectedDate(date)"
                >
                  <div class="py-2 px-3 w-100 d-flex align-items-center justify-content-between">
                    <div>
                      <div style="font-size:13px;font-weight:500;color:var(--ink);">{{ formatDate(date) }}</div>
                      <div style="font-size:10px;" class="font-mono" :style="{color: taskStore.selectedDate === date ? 'var(--accent)' : 'var(--ink-3)'}">{{ date }}</div>
                    </div>
                    <span class="date-dot" :class="{ 'date-dot-active': taskStore.selectedDate === date }"></span>
                  </div>
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- 中间：主内容 -->
        <div class="col-12 col-lg-6 order-1 order-lg-2">

          <!-- 当前筛选提示（非今天时显示） -->
          <div v-if="taskStore.selectedDate && taskStore.selectedDate !== todayStr"
               class="alert border-0 shadow-sm d-flex align-items-center justify-content-between py-2 mb-3"
               style="background:#fff;">
            <span style="font-size:14px;">
              <i class="bi bi-calendar-check me-2 text-muted"></i>
              正在查看 <strong>{{ formatDate(taskStore.selectedDate) }}</strong>
              的任务（{{ taskStore.totalCount }} 条）
            </span>
            <button class="btn btn-sm btn-outline-dark"
                    @click="taskStore.setSelectedDate(new Date().toISOString().slice(0,10))">
              <i class="bi bi-house me-1"></i>回到今天
            </button>
          </div>

          <!-- 输入区 -->

          <!-- 耗时 + 卡路里统计卡片 -->
          <div v-if="dayStats" class="mb-4">
            <!-- 当前统计的日期范围提示 -->
            <div class="d-flex align-items-center justify-content-between mb-2 flex-wrap gap-2">
              <span class="text-muted font-mono" style="font-size:11px;">
                <i class="bi bi-calendar3 me-1"></i>
                {{ taskStore.selectedDate
                   ? `${formatDate(taskStore.selectedDate)} 统计`
                   : `今日统计（${new Date().toLocaleDateString('zh-CN')}）` }}
              </span>
              <!-- 查全部 Sports 卡路里按钮 -->
              <button class="btn btn-sm btn-outline-danger"
                      style="font-size:12px;"
                      @click="loadTotalSportsStats">
                <i class="bi bi-fire me-1"></i>查所有 Sports 消耗
              </button>
            </div>

            <div class="row g-2">
              <!-- 总时长卡片 -->
              <div class="col-4">
                <div class="card glass h-100" style="border-radius:var(--radius-md);">
                  <div class="card-body p-3 text-center">
                    <div class="font-mono mb-2" style="font-size:9px;letter-spacing:.12em;text-transform:uppercase;color:var(--ink-3);">
                      <i class="bi bi-clock me-1"></i>耗时
                    </div>
                    <div class="fw-bold font-head" style="font-size:1.5rem;line-height:1.2;color:var(--ink);">
                      {{ dayStats.totalDuration ?? 0 }}
                    </div>
                    <div style="font-size:10px;color:var(--ink-3);font-family:var(--font-mono);">分钟</div>
                  </div>
                </div>
              </div>

              <!-- 冰淇淋卡片 -->
              <div class="col-4">
                <div class="card glass h-100" style="border-radius:var(--radius-md);">
                  <div class="card-body p-3 text-center">
                    <div class="font-mono mb-2" style="font-size:9px;letter-spacing:.12em;text-transform:uppercase;color:var(--ink-3);">
                      耗时 🍦
                    </div>
                    <div class="fw-bold font-head" style="font-size:1.5rem;line-height:1.2;color:var(--ink);">
                      {{ dayStats.totalIceCream }}
                    </div>
                    <div style="font-size:10px;color:var(--ink-3);font-family:var(--font-mono);">个</div>
                  </div>
                </div>
              </div>

              <!-- 卡路里卡片 -->
              <div class="col-4">
                <div class="card glass h-100" style="border-radius:var(--radius-md);border-left:2px solid var(--red) !important;">
                  <div class="card-body p-3 text-center">
                    <div class="font-mono mb-2" style="font-size:9px;letter-spacing:.12em;text-transform:uppercase;color:var(--red);">
                      <i class="bi bi-fire me-1"></i>运动
                    </div>
                    <div class="fw-bold font-head" style="font-size:1.5rem;line-height:1.2;color:var(--red);">
                      {{ dayStats.totalCalories }}
                    </div>
                    <div style="font-size:10px;color:var(--ink-3);font-family:var(--font-mono);">千卡</div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 全部 Sports 总消耗弹窗 -->
          <div v-if="showTotalSports && totalSportsStats"
               class="alert border-0 shadow-sm mb-3 d-flex align-items-center justify-content-between"
               style="background:#fff3f3;border-left:4px solid #dc3545 !important;">
            <div class="d-flex align-items-center gap-3">
              <i class="bi bi-fire text-danger" style="font-size:1.5rem;"></i>
              <div>
                <div class="fw-semibold" style="font-size:14px;">
                  所有 Sports 任务总消耗
                </div>
                <div class="text-muted" style="font-size:12px;">
                  共 {{ totalSportsStats.completedCount }} 个已完成任务 ·
                  🍦 {{ totalSportsStats.totalIceCream }} 个冰淇淋 ·
                  <span class="text-danger fw-semibold">
                    🔥 {{ totalSportsStats.totalCalories }} 千卡
                  </span>
                </div>
              </div>
            </div>
            <button type="button" class="btn-close" @click="showTotalSports = false"></button>
          </div>

          <!-- 只读访客提示 -->
          <div v-if="authStore.isGuest"
               class="alert d-flex align-items-center gap-2 mb-3 py-2"
               style="background:var(--accent-soft);border:1px solid var(--accent-glow);border-radius:var(--radius-md);font-size:13px;color:var(--accent);">
            <i class="bi bi-eye" style="font-size:15px;flex-shrink:0;"></i>
            <span>访客模式（只读）——可查看所有任务，但无法新建、编辑或删除。如需操作权限请联系管理员。</span>
          </div>

          <TaskCompose v-if="!authStore.isGuest" ref="composeRef" @submit="onAddTask" />

          <!-- 搜索框 -->
          <div class="input-group input-group-sm mb-2">
            <span class="input-group-text bg-white"><i class="bi bi-search text-muted"></i></span>
            <input v-model="searchInput"
                   ref="searchInputRef"
                   type="text" class="form-control"
                   placeholder="搜索任务内容（关键词搜索时忽略日期）"
                   @input="onSearchInput" />
            <button v-if="taskStore.keyword"
                    class="btn btn-outline-secondary"
                    @click="clearSearch">
              <i class="bi bi-x"></i>
            </button>
          </div>

          <!-- 标签筛选 chip 行 -->
          <div v-if="tagStore.tags.length"
               class="d-flex flex-wrap gap-1 align-items-center mb-3">
            <span class="text-muted me-1" style="font-size:11px;">
              <i class="bi bi-tags"></i> 按标签：
            </span>
            <button class="btn btn-sm py-0 px-2"
                    :class="taskStore.filterTagId == null ? 'btn-dark' : 'btn-outline-secondary'"
                    style="font-size:11px;"
                    @click="taskStore.setFilterTagId(null)">全部</button>
            <TagChip v-for="t in tagStore.tags" :key="t.id"
                     :name="t.name" :color="t.color"
                     clickable
                     :class="{ 'tag-active-outline': taskStore.filterTagId === t.id }"
                     @click="onFilterTagClick(t.id)" />
          </div>

          <!-- 过滤器 + 选择模式 -->
          <div class="d-flex align-items-center justify-content-between gap-3 mb-3 flex-wrap">
            <ul class="nav nav-pills gap-1">
              <li v-for="f in filters" :key="f.value" class="nav-item">
                <button
                  class="nav-link px-3 py-1"
                  :class="{ active: taskStore.filter === f.value }"
                  style="font-size:13px;"
                  @click="taskStore.setFilter(f.value)"
                >
                  <i :class="f.icon" class="me-1"></i>{{ f.label }}
                  <span
                    v-if="f.count > 0"
                    class="badge ms-1 rounded-pill"
                    :class="taskStore.filter === f.value ? 'bg-white text-dark' : 'bg-dark'"
                  >{{ f.count }}</span>
                </button>
              </li>
            </ul>
            <div v-if="!authStore.isGuest" class="d-flex gap-2 flex-wrap">
              <button class="btn btn-sm"
                      :class="selectMode ? 'btn-warning' : 'btn-outline-dark'"
                      @click="toggleSelectMode">
                <i class="bi bi-check2-square me-1"></i>
                {{ selectMode ? '退出选择' : '多选' }}
              </button>
              <button v-if="taskStore.doneCount > 0"
                      class="btn btn-sm btn-outline-danger"
                      @click="onClearCompleted">
                <i class="bi bi-trash3 me-1"></i>清除已完成 ({{ taskStore.doneCount }})
              </button>
              <button class="btn btn-sm"
                      :class="showTrash ? 'btn-dark' : 'btn-outline-dark'"
                      @click="toggleTrash">
                <i class="bi bi-archive me-1"></i>回收站
              </button>
            </div>
          </div>

          <div v-if="showTrash" class="card border-0 shadow-sm mb-3">
            <div class="card-header bg-white d-flex align-items-center justify-content-between">
              <span class="fw-semibold" style="font-size:13px;"><i class="bi bi-archive me-2"></i>回收站</span>
              <button class="btn btn-sm btn-outline-danger" :disabled="!taskStore.trash.length" @click="onPurgeTrash">
                <i class="bi bi-trash3 me-1"></i>清空
              </button>
            </div>
            <div class="card-body p-0">
              <div v-if="!taskStore.trash.length" class="text-center py-4 text-muted" style="font-size:13px;">回收站为空</div>
              <div v-for="t in taskStore.trash" :key="t.id" class="trash-row d-flex align-items-center justify-content-between gap-2">
                <div class="min-w-0">
                  <div class="text-truncate fw-medium" style="font-size:13px;">{{ t.text }}</div>
                  <div class="text-muted font-mono" style="font-size:11px;">{{ t.taskDate ?? '未设置日期' }}</div>
                </div>
                <button class="btn btn-sm btn-outline-dark" @click="onRestoreFromTrash(t.id)">
                  <i class="bi bi-arrow-counterclockwise me-1"></i>恢复
                </button>
              </div>
            </div>
          </div>

          <!-- 批量操作工具栏 -->
          <div v-if="selectMode"
               class="alert alert-warning d-flex align-items-center justify-content-between flex-wrap gap-2 py-2 mb-3">
            <div class="d-flex align-items-center gap-2 flex-wrap">
              <span class="fw-semibold" style="font-size:13px;">
                已选 {{ selectedIds.size }} 项
              </span>
              <button class="btn btn-sm btn-outline-dark py-0 px-2"
                      style="font-size:11px;"
                      @click="selectAllVisible">全选可见</button>
              <button class="btn btn-sm btn-outline-dark py-0 px-2"
                      style="font-size:11px;"
                      @click="clearSelection">清空</button>
            </div>
            <div class="d-flex align-items-center gap-1 flex-wrap">
              <button class="btn btn-sm btn-success py-0 px-2"
                      style="font-size:11px;"
                      :disabled="!selectedIds.size"
                      @click="onBulkComplete">
                <i class="bi bi-check2-all me-1"></i>批量完成
              </button>
              <!-- 改日期下拉 -->
              <div class="btn-group btn-group-sm" role="group">
                <button class="btn btn-outline-primary py-0 px-2"
                        style="font-size:11px;"
                        :disabled="!selectedIds.size"
                        @click="onBulkChangeDate(quickDate(0))">今天</button>
                <button class="btn btn-outline-primary py-0 px-2"
                        style="font-size:11px;"
                        :disabled="!selectedIds.size"
                        @click="onBulkChangeDate(quickDate(1))">明天</button>
                <button class="btn btn-outline-primary py-0 px-2"
                        style="font-size:11px;"
                        :disabled="!selectedIds.size"
                        @click="onBulkChangeDate(quickDate(2))">后天</button>
                <button class="btn btn-outline-primary py-0 px-2"
                        style="font-size:11px;"
                        :disabled="!selectedIds.size"
                        @click="onBulkChangeDate(quickNextMonday())">下周一</button>
                <button class="btn btn-outline-primary py-0 px-2"
                        style="font-size:11px;"
                        :disabled="!selectedIds.size"
                        @click="onBulkChangeDate(quickWeekend())">周末</button>
              </div>
              <input type="date" class="form-control form-control-sm py-0"
                     style="font-size:11px;width:130px;"
                     :disabled="!selectedIds.size"
                     @change="onBulkChangeDateInput" />
              <button class="btn btn-sm btn-danger py-0 px-2"
                      style="font-size:11px;"
                      :disabled="!selectedIds.size"
                      @click="onBulkDelete">
                <i class="bi bi-trash3 me-1"></i>批量删除
              </button>
            </div>
          </div>

          <!-- 全文搜索模式（v3.8） -->
          <template v-if="taskStore.keyword.trim()">
            <!-- 搜索模式提示 -->
            <div class="alert border-0 shadow-sm d-flex align-items-center justify-content-between py-2 mb-3"
                 style="background:var(--accent-soft);border-left:3px solid var(--accent) !important;">
              <div class="d-flex align-items-center gap-2">
                <i class="bi bi-search" style="color:var(--accent);"></i>
                <span style="font-size:13px;">
                  搜索 <strong>"{{ taskStore.keyword }}"</strong>
                  <span class="text-muted ms-1" style="font-size:12px;">
                    · 共 {{ taskStore.searchTotal }} 条结果
                  </span>
                </span>
              </div>
              <button class="btn btn-sm btn-outline-dark py-0 px-2" style="font-size:11px;"
                      @click="clearSearch">
                <i class="bi bi-x me-1"></i>清除搜索
              </button>
            </div>

            <!-- 搜索加载中 -->
            <div v-if="taskStore.searchLoading" class="text-center py-5">
              <div class="spinner-border text-dark" role="status"></div>
              <p class="text-muted mt-3 mb-0" style="font-size:13px;">搜索中...</p>
            </div>

            <!-- 无结果 -->
            <div v-else-if="!taskStore.searchResults.length" class="card border-0 shadow-sm">
              <div class="card-body text-center py-5">
                <i class="bi bi-search-heart display-4 text-muted d-block mb-3"></i>
                <p class="text-muted mb-0" style="font-size:14px;">
                  没有找到匹配的任务
                </p>
              </div>
            </div>

            <!-- 搜索结果列表（按日期分组） -->
            <div v-else>
              <!-- 相关性提示 -->
              <div class="d-flex align-items-center justify-content-end mb-2">
                <span class="font-mono" style="font-size:11px;color:var(--ink-3);">
                  <i class="bi bi-bar-chart-steps me-1"></i>
                  相关性最高 <strong>{{ taskStore.searchMaxRank.toFixed(3) }}</strong>
                </span>
              </div>

              <div v-for="group in searchGroupedByDate" :key="group.date" class="mb-4">
                <div class="d-flex align-items-center gap-3 mb-2">
                  <div class="d-flex align-items-center gap-2">
                    <div class="date-badge-box flex-shrink-0">
                      <div style="font-size:16px;font-weight:700;font-family:var(--font-head);">{{ dayNum(group.date) }}</div>
                      <div style="font-size:9px;opacity:.6;text-transform:uppercase;font-family:var(--font-mono);">{{ monthStr(group.date) }}</div>
                    </div>
                    <div>
                      <div class="fw-semibold" style="font-size:14px;color:var(--ink);">{{ formatDate(group.date) }}</div>
                      <div class="font-mono" style="font-size:11px;color:var(--ink-3);">
                        {{ group.items.length }} 条 · {{ group.items.filter(t => t.done).length }} 已完成
                      </div>
                    </div>
                  </div>
                  <div class="flex-fill" style="height:1px;background:var(--border);"></div>
                  <div class="font-mono" style="font-size:11px;color:var(--ink-3);">{{ weekday(group.date) }}</div>
                </div>

                <TransitionGroup name="task-list" tag="div" class="ps-0">
                  <TaskItem
                    v-for="(task, i) in group.items"
                    :key="task.id"
                    :task="task"
                    :index="i"
                    :style="{ '--i': i }"
                    :select-mode="selectMode"
                    :selected="selectedIds.has(task.id)"
                    :readonly="authStore.isGuest"
                    :draggable="false"
                    @toggle="onToggle"
                    @delete="onDelete"
                    @update="onUpdate"
                    @copy="onCopy"
                    @select-toggle="onSelectToggle"
                    @tag-click="onTagClickInTask"
                    @lightbox="lightboxUrl = $event"
                  />
                </TransitionGroup>
              </div>
            </div>
          </template>

          <!-- 非搜索模式：加载中 -->
          <div v-else-if="taskStore.loading" class="text-center py-5">
            <div class="spinner-border text-dark" role="status"></div>
            <p class="text-muted mt-3 mb-0" style="font-size:13px;">加载中...</p>
          </div>

          <!-- 按日期分组的任务列表 -->
          <template v-else>
            <div v-if="!taskStore.groupedByDate.length" class="card border-0 shadow-sm">
              <div class="card-body text-center py-5">
                <i class="bi bi-inbox display-4 text-muted d-block mb-3"></i>
                <p class="text-muted mb-0" style="font-size:14px;">
                  {{ taskStore.selectedDate === todayStr
                    ? '今天还没有任务，添加一个开始吧！'
                    : '该日期没有任务' }}
                </p>
              </div>
            </div>

            <div v-for="group in taskStore.groupedByDate" :key="group.date" class="mb-4">
              <!-- 日期分组标题 -->
              <div class="d-flex align-items-center gap-3 mb-2">
                <div class="d-flex align-items-center gap-2">
                  <div class="date-badge-box flex-shrink-0">
                    <div style="font-size:16px;font-weight:700;font-family:var(--font-head);">{{ dayNum(group.date) }}</div>
                    <div style="font-size:9px;opacity:.6;text-transform:uppercase;font-family:var(--font-mono);">{{ monthStr(group.date) }}</div>
                  </div>
                  <div>
                    <div class="fw-semibold" style="font-size:14px;color:var(--ink);">{{ formatDate(group.date) }}</div>
                    <div class="font-mono" style="font-size:11px;color:var(--ink-3);">
                      {{ group.items.length }} 条 · {{ group.items.filter(t => t.done).length }} 已完成
                    </div>
                  </div>
                </div>
                <div class="flex-fill" style="height:1px;background:var(--border);"></div>
                <div class="font-mono" style="font-size:11px;color:var(--ink-3);">
                  {{ weekday(group.date) }}
                </div>
              </div>

              <!-- 该日期的任务列表 -->
              <TransitionGroup name="task-list" tag="div" class="ps-0">
                  <TaskItem
                  v-for="(task, i) in group.items"
                  :key="task.id"
                  :task="task"
                  :index="i"
                  :style="{ '--i': i }"
                  :select-mode="selectMode"
                  :selected="selectedIds.has(task.id)"
                  :readonly="authStore.isGuest"
                  :draggable="canDragGroup(group.items)"
                  :is-dragging="draggingTaskId === task.id"
                  @toggle="onToggle"
                  @delete="onDelete"
                  @update="onUpdate"
                  @copy="onCopy"
                  @select-toggle="onSelectToggle"
                  @tag-click="onTagClickInTask"
                  @lightbox="lightboxUrl = $event"
                  @drag-start="onDragStart"
                  @drag-over="onDragOver"
                  @drag-end="onDragEnd"
                  @drop="onTaskDrop(group.items, $event)"
                />
              </TransitionGroup>
            </div>
          </template>

          <!-- 底部 -->
          <div class="text-center mt-4 mb-2">
            <button
              v-if="taskStore.hasMore"
              class="btn btn-outline-dark btn-sm px-4"
              :disabled="taskStore.loadingMore"
              @click="taskStore.loadMore()"
            >
              <span v-if="taskStore.loadingMore" class="spinner-border spinner-border-sm me-1"></span>
              <i v-else class="bi bi-chevron-down me-1"></i>
              加载更多
            </button>
            <p class="text-center text-muted mt-3 mb-0 font-mono" style="font-size:11px;">
              TASKS · Made with care · 2026
            </p>
          </div>
        </div>

        <!-- 移动端快捷操作（仅 <992px 可见） -->
        <div class="col-12 d-lg-none mb-4 order-3">
          <div class="card glass-strong" style="border-radius:var(--radius-lg);">
            <div class="p-2 d-flex flex-wrap gap-1 justify-content-center">
              <button class="uc-action-btn-mobile"
                      data-bs-toggle="modal" data-bs-target="#templateManagerModal">
                <i class="bi bi-layout-text-sidebar"></i>模板
              </button>
              <button class="uc-action-btn-mobile"
                      data-bs-toggle="modal" data-bs-target="#tagManagerModal">
                <i class="bi bi-tags"></i>标签
              </button>
              <button class="uc-action-btn-mobile"
                      data-bs-toggle="modal" data-bs-target="#dataModal">
                <i class="bi bi-database"></i>备份
              </button>
              <RouterLink to="/anime" class="uc-action-btn-mobile text-decoration-none">
                <i class="bi bi-tv"></i>番剧
              </RouterLink>
              <RouterLink to="/stats" class="uc-action-btn-mobile text-decoration-none">
                <i class="bi bi-bar-chart-line"></i>统计
              </RouterLink>
            </div>
          </div>
        </div>

        <!-- 右侧：用户信息 + 快捷操作 -->
        <div class="col-12 col-lg-3 d-none d-lg-block order-lg-3">

          <!-- 用户信息卡 -- 精炼玻璃 -->
          <div class="card glass-strong user-card mb-3" style="border-radius:var(--radius-lg);overflow:hidden;">
            <div class="card-body p-4 text-center">
              <!-- 头像 -->
              <div class="uc-avatar-wrap mx-auto mb-3"
                   :class="{ 'has-avatar': authStore.currentUser?.avatarUrl }"
                   title="点击更换头像"
                   @click="avatarInput?.click()">
                <OssImage v-if="authStore.currentUser?.avatarUrl"
                     :src="authStore.currentUser.avatarUrl"
                     img-class="uc-avatar-img" alt="avatar" />
                <span v-else class="uc-avatar-placeholder">
                  {{ (authStore.currentUser?.username ?? 'U').charAt(0).toUpperCase() }}
                </span>
                <span class="uc-avatar-overlay">
                  <span v-if="avatarUploading" class="spinner-border" style="width:20px;height:20px;border-width:2px;color:var(--accent);"></span>
                  <i v-else class="bi bi-camera-fill" style="font-size:18px;color:var(--accent);"></i>
                </span>
              </div>
              <input ref="avatarInput" type="file" accept="image/*" class="d-none" @change="onAvatarChange" />

              <!-- 用户名 -->
              <div class="uc-username">{{ authStore.currentUser?.username }}</div>
              <div class="uc-role-badge"
                   :class="`uc-role-${authStore.currentUser?.role ?? 'user'}`">
                {{ authStore.currentUser?.role === 'admin' ? 'ADMIN'
                 : authStore.currentUser?.role === 'guest' ? 'GUEST'
                 : 'USER' }}
              </div>
              <div class="uc-hint">点击头像可更换</div>
            </div>
          </div>

          <!-- 今日进度卡 -- 精炼 -->
          <div class="card glass-strong mb-3" style="border-radius:var(--radius-lg);">
            <div class="card-body p-4">
              <div class="d-flex justify-content-between align-items-center mb-3">
                <span class="font-mono" style="font-size:9px;letter-spacing:.12em;text-transform:uppercase;color:var(--ink-3);">
                  <i class="bi bi-graph-up me-1"></i>今日进度
                </span>
                <span class="fw-bold font-head" style="font-size:22px;color:var(--accent);line-height:1;">{{ progressPct }}<span style="font-size:13px;color:var(--ink-3);">%</span></span>
              </div>
              <div class="progress mb-3" style="height:4px;border-radius:99px;background:var(--accent-glow);">
                <div class="progress-bar" :style="{
                  width: progressPct + '%',
                  background: 'linear-gradient(90deg, var(--accent), var(--accent-l))',
                  borderRadius: '99px'
                }"></div>
              </div>
              <div class="d-flex justify-content-between font-mono" style="font-size:11px;color:var(--ink-3);">
                <span><span style="color:var(--accent);font-weight:600;">{{ taskStore.activeCount }}</span> 待完成</span>
                <span>{{ taskStore.doneCount }} 已完成</span>
              </div>
            </div>
          </div>

          <!-- 快捷操作卡 -- 精炼 -->
          <div class="card glass-strong mb-3" style="border-radius:var(--radius-lg);">
            <div class="p-2">
              <p class="font-mono px-3 pt-3 pb-1" style="font-size:9px;letter-spacing:.12em;text-transform:uppercase;color:var(--ink-3);margin:0;">
                <i class="bi bi-grid me-1"></i>快捷
              </p>
              <button class="uc-action-btn w-100"
                      data-bs-toggle="modal" data-bs-target="#templateManagerModal">
                <i class="bi bi-layout-text-sidebar"></i>任务模板
              </button>
              <button class="uc-action-btn w-100"
                      data-bs-toggle="modal" data-bs-target="#tagManagerModal">
                <i class="bi bi-tags"></i>标签管理
              </button>
              <button class="uc-action-btn w-100"
                      data-bs-toggle="modal" data-bs-target="#dataModal">
                <i class="bi bi-database"></i>数据备份
              </button>
              <RouterLink to="/anime" class="uc-action-btn w-100 text-decoration-none d-block">
                <i class="bi bi-tv"></i>番剧追踪
              </RouterLink>
              <RouterLink to="/stats" class="uc-action-btn w-100 text-decoration-none d-block">
                <i class="bi bi-bar-chart-line"></i>数据统计
              </RouterLink>
            </div>
          </div>

        </div>
      </div>
    </div>
  </div>

  <Lightbox :url="lightboxUrl" @close="lightboxUrl = null" />
  <TagManagerModal modal-id="tagManagerModal" />
  <DataModal @imported="taskStore.fetchTasks()" />
  <TemplateManagerModal @tasks-generated="taskStore.fetchTasks()" />

  <!-- 复制任务 - 日期选择 modal -->
  <div class="modal fade" id="copyTaskModal" tabindex="-1" aria-labelledby="copyTaskModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-sm modal-dialog-centered">
      <div class="modal-content glass-strong" style="border-radius:var(--radius-lg);border:1px solid var(--border);">
        <div class="modal-header border-0 pb-1">
          <span class="modal-title font-mono" id="copyTaskModalLabel"
                style="font-size:11px;letter-spacing:.1em;text-transform:uppercase;color:var(--ink-3);">
            <i class="bi bi-files me-1"></i>复制任务到
          </span>
          <button type="button" class="btn-close btn-sm" data-bs-dismiss="modal" aria-label="Close"></button>
        </div>
        <div class="modal-body pt-2 pb-3">
          <input
            v-model="copyTargetDate"
            type="date"
            class="form-control form-control-sm font-mono"
            style="font-size:13px;"
            :min="todayStr"
          />
        </div>
        <div class="modal-footer border-0 pt-0">
          <button type="button" class="btn btn-sm btn-outline-secondary border-0" data-bs-dismiss="modal">取消</button>
          <button type="button" class="btn btn-sm btn-dark" :disabled="!copyTargetDate" @click="confirmCopy">确认复制</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRouter, useRoute, RouterLink } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useTaskStore } from '@/stores/task'
import { useTagStore } from '@/stores/tag'
import { taskApi } from '@/api/task'
import { useAnimeStore } from '@/stores/anime'
import { useToast } from '@/components/useToast'
import { Modal } from 'bootstrap'
import { useHotkeys } from '@/composables/useHotkeys'
import Masthead from '@/components/Masthead.vue'
import TaskCompose from '@/components/TaskCompose.vue'
import TaskItem from '@/components/TaskItem.vue'
import Lightbox from '@/components/Lightbox.vue'
import OssImage from '@/components/OssImage.vue'
import type { Task } from '@/types'
import TagChip from '@/components/TagChip.vue'
import TagManagerModal from '@/components/TagManagerModal.vue'
import DataModal from '@/components/DataModal.vue'
import TemplateManagerModal from '@/components/TemplateManagerModal.vue'
import type { FilterType, CreateTaskRequest, UpdateTaskRequest, DayStats, SportType, TaskPriority } from '@/types'

const router    = useRouter()
const authStore = useAuthStore()
const taskStore = useTaskStore()
const tagStore  = useTagStore()
const animeStore = useAnimeStore()
const { show: showToast, showWithAction } = useToast()

const lightboxUrl      = ref<string | null>(null)
const composeRef       = ref<InstanceType<typeof TaskCompose>>()
const searchInputRef   = ref<HTMLInputElement>()
const dateSearch       = ref('')
const todayStr         = new Date().toISOString().slice(0, 10)
const copyTaskId       = ref<number | null>(null)
const copyTargetDate   = ref('')
const dayStats         = ref<DayStats | null>(null)
const totalSportsStats = ref<DayStats | null>(null)
const showTotalSports  = ref(false)
const avatarInput      = ref<HTMLInputElement>()
const avatarUploading  = ref(false)
const showTrash        = ref(false)
const draggingTaskId   = ref<number | null>(null)
const route = useRoute()
const validFilters: FilterType[] = ['all', 'active', 'done']

async function onAvatarChange(e: Event) {
  const file = (e.target as HTMLInputElement).files?.[0]
  if (!file) return
  avatarUploading.value = true
  try {
    await authStore.uploadAvatar(file)
    showToast('头像已更新')
  } catch {
    showToast('头像上传失败', 'error')
  } finally {
    avatarUploading.value = false;
    (e.target as HTMLInputElement).value = ''
  }
}

// 搜索（防抖 300ms）
const searchInput = ref('')
let searchTimer: ReturnType<typeof setTimeout> | null = null
function onSearchInput() {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    taskStore.setKeyword(searchInput.value.trim())
  }, 300)
}
function clearSearch() {
  searchInput.value = ''
  taskStore.setKeyword('')
}

function firstQueryValue(value: unknown) {
  return Array.isArray(value) ? value[0] : value
}

function queryString(value: unknown) {
  const first = firstQueryValue(value)
  return typeof first === 'string' ? first : undefined
}

function queryDate(value: unknown) {
  const date = queryString(value)
  return date && /^\d{4}-\d{2}-\d{2}$/.test(date) ? date : undefined
}

function queryFilter(value: unknown): FilterType {
  const filter = queryString(value)
  return validFilters.includes(filter as FilterType) ? filter as FilterType : 'all'
}

function queryTagId(value: unknown) {
  const tag = queryString(value)
  if (!tag) return null
  const parsed = Number(tag)
  return Number.isInteger(parsed) && parsed > 0 ? parsed : null
}

function applyHomeQuery() {
  const nextDate = queryDate(route.query.date) ?? todayStr
  const nextFilter = queryFilter(route.query.filter)
  const nextTagId = queryTagId(route.query.tagId)
  const changed = taskStore.selectedDate !== nextDate
    || taskStore.filter !== nextFilter
    || taskStore.filterTagId !== nextTagId
  taskStore.selectedDate = nextDate
  taskStore.filter = nextFilter
  taskStore.filterTagId = nextTagId
  return changed
}

function syncHomeQuery() {
  if (route.path !== '/') return
  const next: Record<string, string> = {}
  if (taskStore.selectedDate && taskStore.selectedDate !== todayStr) next.date = taskStore.selectedDate
  if (taskStore.filter !== 'all') next.filter = taskStore.filter
  if (taskStore.filterTagId != null) next.tagId = String(taskStore.filterTagId)
  const current = route.query
  if (
    queryString(current.date) === next.date
    && queryString(current.filter) === next.filter
    && queryString(current.tagId) === next.tagId
  ) return
  router.replace({ path: '/', query: next })
}

function goToday() {
  taskStore.setSelectedDate(todayStr)
}

useHotkeys([
  {
    key: 'k',
    ctrl: true,
    allowInInput: true,
    handler: () => {
      searchInputRef.value?.focus()
      searchInputRef.value?.select()
    }
  },
  {
    key: 'Enter',
    ctrl: true,
    allowInInput: true,
    handler: () => composeRef.value?.submit()
  },
  {
    key: 'd',
    handler: goToday
  }
])

/** 将搜索结果按日期分组（全文搜索模式） */
const searchGroupedByDate = computed(() => {
  const map = new Map<string, Task[]>()
  for (const t of taskStore.searchResults) {
    const d = t.taskDate ?? '未设置日期'
    if (!map.has(d)) map.set(d, [])
    map.get(d)!.push(t)
  }
  return Array.from(map.entries())
    .sort((a, b) => b[0].localeCompare(a[0]))
    .map(([date, items]) => ({ date, items }))
})

// 多选
const selectMode  = ref(false)
const selectedIds = ref<Set<number>>(new Set())
function toggleSelectMode() {
  selectMode.value = !selectMode.value
  if (!selectMode.value) selectedIds.value = new Set()
}
function onSelectToggle(id: number) {
  const next = new Set(selectedIds.value)
  if (next.has(id)) next.delete(id); else next.add(id)
  selectedIds.value = next
}
function selectAllVisible() {
  const next = new Set<number>()
  for (const t of taskStore.tasks) next.add(t.id)
  selectedIds.value = next
}
function clearSelection() { selectedIds.value = new Set() }

const progressPct = computed(() => {
  if (!taskStore.totalCount) return 0
  return Math.round((taskStore.doneCount / taskStore.totalCount) * 100)
})

const filters: { label: string; value: FilterType; icon: string; count: number }[] = [
  { label: '全部',   value: 'all',    icon: 'bi bi-list-ul',      get count() { return taskStore.totalCount } },
  { label: '进行中', value: 'active', icon: 'bi bi-circle',       get count() { return taskStore.activeCount } },
  { label: '已完成', value: 'done',   icon: 'bi bi-check-circle', get count() { return taskStore.doneCount } },
]

// -------- 无操作自动登出 --------
const IDLE_TIMEOUT = 2 * 60 * 60 * 1000
const WARN_BEFORE  = 5 * 60 * 1000
let idleTimer: ReturnType<typeof setTimeout> | null = null
let warnTimer: ReturnType<typeof setTimeout> | null = null

function resetIdleTimer() {
  if (idleTimer) clearTimeout(idleTimer)
  if (warnTimer) clearTimeout(warnTimer)
  warnTimer = setTimeout(() => {
    showToast('即将因长时间未操作自动登出，请保存工作', 'error')
  }, IDLE_TIMEOUT - WARN_BEFORE)
  idleTimer = setTimeout(() => {
    showToast('长时间未操作，已自动登出', 'error')
    authStore.logout().then(() => router.push('/login'))
  }, IDLE_TIMEOUT)
}

const IDLE_EVENTS = ['mousemove', 'keydown', 'click', 'scroll', 'touchstart']

// -------- 统计 --------
function loadDayStats(date?: string) {
  const queryDate = date ?? taskStore.selectedDate ?? new Date().toISOString().slice(0, 10)
  taskApi.dayStats(queryDate).then(d => { dayStats.value = d })
}

function loadTotalSportsStats() {
  taskApi.sportsStats().then(d => {
    totalSportsStats.value = d
    showTotalSports.value = true
  })
}

// -------- 生命周期 --------
onMounted(() => {
  resetIdleTimer()
  IDLE_EVENTS.forEach(e => window.addEventListener(e, resetIdleTimer, { passive: true }))
  // 默认只显示今天的任务
  applyHomeQuery()
  taskStore.fetchTasks()
  taskStore.fetchDates()
  tagStore.fetchAll()
  loadDayStats()
  setTimeout(() => composeRef.value?.focus(), 100)
})

onUnmounted(() => {
  if (idleTimer) clearTimeout(idleTimer)
  if (warnTimer) clearTimeout(warnTimer)
  IDLE_EVENTS.forEach(e => window.removeEventListener(e, resetIdleTimer))
})

watch(() => route.path, (path) => {
  if (path === '/') {
    taskStore.fetchTasks()
    taskStore.fetchDates()
    loadDayStats()
  }
})

watch(() => taskStore.selectedDate, (date) => {
  loadDayStats(date ?? undefined)
})

watch(
  () => [taskStore.selectedDate, taskStore.filter, taskStore.filterTagId] as const,
  syncHomeQuery
)

watch(() => route.query, () => {
  if (route.path !== '/') return
  if (applyHomeQuery()) taskStore.fetchTasks()
})

// -------- 日期工具 --------
function formatDate(d: string) {
  if (!d || d === '未设置日期') return '未设置日期'
  const date      = new Date(d + 'T00:00:00')
  const today     = new Date(); today.setHours(0,0,0,0)
  const yesterday = new Date(today); yesterday.setDate(today.getDate() - 1)
  const tomorrow  = new Date(today); tomorrow.setDate(today.getDate() + 1)
  if (date.getTime() === today.getTime())     return '今天'
  if (date.getTime() === yesterday.getTime()) return '昨天'
  if (date.getTime() === tomorrow.getTime())  return '明天'
  return date.toLocaleDateString('zh-CN', { month: 'long', day: 'numeric' })
}

function dayNum(d: string) {
  if (!d || d === '未设置日期') return '?'
  return new Date(d + 'T00:00:00').getDate()
}

function monthStr(d: string) {
  if (!d || d === '未设置日期') return ''
  return new Date(d + 'T00:00:00').toLocaleDateString('en-US', { month: 'short' })
}

function weekday(d: string) {
  if (!d || d === '未设置日期') return ''
  return new Date(d + 'T00:00:00').toLocaleDateString('zh-CN', { weekday: 'long' })
}

function dateTaskCount(date: string) {
  return taskStore.tasks.filter(t => t.taskDate === date).length
}

const visibleDates = computed(() => taskStore.availableDates)

function onDateSearch() {
  if (dateSearch.value) taskStore.setSelectedDate(dateSearch.value)
}

// -------- 任务操作 --------
function onAddTask(payload: {
	  text: string; taskDate: string
	  isSports: boolean; sportType?: SportType; calories?: number; duration?: number
	  remindAt?: string; reminderEnabled?: boolean
    priority: TaskPriority
	  images: CreateTaskRequest['images']; links: CreateTaskRequest['links']
  tagIds: number[]
}) {
  taskStore.addTask({
    text:     payload.text,
    taskDate: payload.taskDate,
    isSports: payload.isSports,
    sportType: payload.sportType,
	    calories: payload.calories,
	    duration: payload.duration,
	    priority: payload.priority,
	    remindAt: payload.remindAt,
	    reminderEnabled: payload.reminderEnabled,
	    images:   payload.images,
    links:    payload.links,
    tagIds:   payload.tagIds
  }).then(() => {
    taskStore.fetchDates()
    showToast('任务已添加')
  }).catch((e: unknown) => {
    showToast(e instanceof Error ? e.message : '添加失败', 'error')
  })
}

function onToggle(id: number) {
  taskStore.toggleTask(id).then(() => {
    loadDayStats()
  }).catch((e: unknown) => {
    showToast(e instanceof Error ? e.message : '更新失败', 'error')
  })
}

function onDelete(id: number) {
  taskStore.deleteTask(id).then(() => {
    loadDayStats()
    showWithAction('已删除', {
      label: '撤销',
      onClick: () => {
        taskStore.restoreTask(id).then(() => {
          showToast('已恢复')
          loadDayStats()
        }).catch((e: unknown) => {
          showToast(e instanceof Error ? e.message : '恢复失败', 'error')
        })
      }
    })
  }).catch((e: unknown) => {
    showToast(e instanceof Error ? e.message : '删除失败', 'error')
  })
}

function onUpdate(id: number, payload: {
  text: string
	  isSports: boolean
	  sportType?: SportType
	  calories?: number
	  duration?: number
	  remindAt?: string
	  reminderEnabled?: boolean
    priority: TaskPriority
	  images: UpdateTaskRequest['images']
  links: UpdateTaskRequest['links']
  tagIds: number[]
}) {
  taskStore.updateTask(id, {
    text:     payload.text,
    isSports: payload.isSports,
    sportType: payload.sportType,
	    calories: payload.calories,
	    duration: payload.duration,
	    priority: payload.priority,
	    remindAt: payload.remindAt,
	    reminderEnabled: payload.reminderEnabled,
	    images:   payload.images,
    links:    payload.links,
    tagIds:   payload.tagIds
  }).then(() => {
    showToast('已保存')
    loadDayStats()
  }).catch((e: unknown) => {
    showToast(e instanceof Error ? e.message : '保存失败', 'error')
  })
}

function onClearCompleted() {
  if (!confirm(`确定清除 ${taskStore.doneCount} 条已完成任务？`)) return
  taskStore.clearCompleted().then(n => {
    showToast(`已清除 ${n} 条`)
  }).catch((e: unknown) => {
    showToast(e instanceof Error ? e.message : '清除失败', 'error')
  })
}

async function toggleTrash() {
  showTrash.value = !showTrash.value
  if (showTrash.value) await taskStore.fetchTrash()
}

async function onRestoreFromTrash(id: number) {
  try {
    await taskStore.restoreTask(id)
    await taskStore.fetchTrash()
    showToast('已恢复')
  } catch (e: unknown) {
    showToast(e instanceof Error ? e.message : '恢复失败', 'error')
  }
}

async function onPurgeTrash() {
  if (!confirm(`确定永久删除回收站中的 ${taskStore.trash.length} 条任务？`)) return
  try {
    const n = await taskStore.purgeTrash()
    showToast(`已永久删除 ${n} 条`)
  } catch (e: unknown) {
    showToast(e instanceof Error ? e.message : '清空失败', 'error')
  }
}

function canDragGroup(items: { id: number }[]) {
  return !authStore.isGuest && !selectMode.value && !taskStore.keyword.trim() && items.length > 1
}

function onDragStart(id: number) {
  draggingTaskId.value = id
}

function onDragOver(id: number) {
  if (draggingTaskId.value && draggingTaskId.value !== id) {
    // hover state is intentionally implicit; drop performs the actual reorder.
  }
}

function onDragEnd() {
  draggingTaskId.value = null
}

async function onTaskDrop(items: { id: number }[], targetId: number) {
  const sourceId = draggingTaskId.value
  draggingTaskId.value = null
  if (!sourceId || sourceId === targetId) return
  const ids = items.map(t => t.id)
  const from = ids.indexOf(sourceId)
  const to = ids.indexOf(targetId)
  if (from < 0 || to < 0) return
  ids.splice(to, 0, ids.splice(from, 1)[0])
  try {
    await taskStore.reorderTasks(ids)
    showToast('排序已更新')
  } catch (e: unknown) {
    showToast(e instanceof Error ? e.message : '排序失败', 'error')
    taskStore.fetchTasks()
  }
}

// -------- 复制 / 标签 / 批量 --------

function onCopy(id: number) {
  copyTaskId.value = id
  const tomorrow = new Date()
  tomorrow.setDate(tomorrow.getDate() + 1)
  copyTargetDate.value = tomorrow.toISOString().slice(0, 10)
  const el = document.getElementById('copyTaskModal')
  if (el) {
    Modal.getOrCreateInstance(el).show()
  }
}

function confirmCopy() {
  if (!copyTaskId.value || !copyTargetDate.value) return
  const id = copyTaskId.value
  const dateStr = copyTargetDate.value
  const el = document.getElementById('copyTaskModal')
  if (el) Modal.getInstance(el)?.hide()
  taskStore.copyTask(id, dateStr).then(() => {
    showToast(`已复制到 ${dateStr}`)
  }).catch((e: unknown) => {
    showToast(e instanceof Error ? e.message : '复制失败', 'error')
  })
}

function onTagClickInTask(tagId: number) {
  taskStore.setFilterTagId(tagId)
}

function onFilterTagClick(tagId: number) {
  // 再次点同一个 tag = 取消筛选
  if (taskStore.filterTagId === tagId) {
    taskStore.setFilterTagId(null)
  } else {
    taskStore.setFilterTagId(tagId)
  }
}

// 批量动作
async function onBulkComplete() {
  const ids = Array.from(selectedIds.value)
  if (!ids.length) return
  try {
    const n = await taskStore.bulkAction(ids, 'complete')
    showToast(`已标记 ${n} 条为完成`)
    clearSelection()
    loadDayStats()
  } catch (e: unknown) {
    showToast(e instanceof Error ? e.message : '操作失败', 'error')
  }
}

async function onBulkDelete() {
  const ids = Array.from(selectedIds.value)
  if (!ids.length) return
  if (!confirm(`确定删除 ${ids.length} 条任务？`)) return
  try {
    const n = await taskStore.bulkAction(ids, 'delete')
    clearSelection()
    loadDayStats()
    showWithAction(`已删除 ${n} 条`, {
      label: '撤销',
      onClick: async () => {
        for (const id of ids) {
          try { await taskStore.restoreTask(id) } catch {}
        }
        showToast('已恢复')
        loadDayStats()
      }
    })
  } catch (e: unknown) {
    showToast(e instanceof Error ? e.message : '操作失败', 'error')
  }
}

async function onBulkChangeDate(dateStr: string) {
  const ids = Array.from(selectedIds.value)
  if (!ids.length) return
  try {
    const n = await taskStore.bulkAction(ids, 'change-date', { newDate: dateStr })
    showToast(`已将 ${n} 条任务移到 ${dateStr}`)
    clearSelection()
  } catch (e: unknown) {
    showToast(e instanceof Error ? e.message : '操作失败', 'error')
  }
}

function onBulkChangeDateInput(e: Event) {
  const v = (e.target as HTMLInputElement).value
  if (v) onBulkChangeDate(v)
}

// 日期快捷
function quickDate(offset: number) {
  const d = new Date()
  d.setDate(d.getDate() + offset)
  return d.toISOString().slice(0, 10)
}
function quickNextMonday() {
  const d = new Date()
  const day = d.getDay() // 0=Sun ... 6=Sat
  const offset = day === 0 ? 1 : 8 - day
  d.setDate(d.getDate() + offset)
  return d.toISOString().slice(0, 10)
}
function quickWeekend() {
  // 取最近的周六
  const d = new Date()
  const day = d.getDay()
  const offset = day === 6 ? 7 : (6 - day)
  d.setDate(d.getDate() + offset)
  return d.toISOString().slice(0, 10)
}

function logout() {
  authStore.logout().then(() => router.push('/login'))
}
</script>

<style scoped>
.font-mono { font-family: var(--font-mono) !important; }
.task-list-enter-active, .task-list-leave-active { transition: all 0.2s ease; }
.task-list-enter-from { opacity: 0; transform: translateY(-8px); }
.task-list-leave-to   { opacity: 0; transform: translateX(20px); }

.trash-row {
  padding: 10px 14px;
  border-top: 1px solid var(--border);
}

/* 日期按钮 */
.date-btn {
  background: transparent;
  color: var(--ink-2);
  transition: background .15s, color .15s;
  cursor: pointer;
}
.date-btn:hover { background: var(--bg2) !important; color: var(--ink) !important; }
.date-btn-active { background: var(--accent-soft) !important; color: var(--accent) !important; }

/* 日期圆点 */
.date-dot {
  width: 6px; height: 6px; border-radius: 50%;
  background: var(--border-h); flex-shrink: 0;
  transition: background .18s, box-shadow .18s;
}
.date-dot-active { background: var(--accent); box-shadow: 0 0 8px var(--accent); }

/* 日期徽章盒 */
.date-badge-box {
  width: 40px; height: 40px;
  border-radius: 8px;
  background: var(--accent-soft);
  border: 1px solid var(--accent-glow);
  display: flex; flex-direction: column;
  align-items: center; justify-content: center;
  line-height: 1;
  color: var(--ink);
}

/* ── 用户信息卡 ─────────────────────────────────── */
.user-card { overflow: hidden; }

.uc-avatar-wrap {
  position: relative;
  width: 88px; height: 88px;
  border-radius: 50%;
  cursor: pointer;
  box-shadow: 0 0 0 3px var(--accent-glow), 0 0 20px var(--accent-glow);
  transition: box-shadow .25s ease;
}
.uc-avatar-wrap.has-avatar {
  box-shadow: 0 0 0 3px var(--accent), 0 0 24px var(--accent-glow);
}
.uc-avatar-wrap:hover {
  box-shadow: 0 0 0 3px var(--accent), 0 0 28px var(--accent-glow);
}
.uc-avatar-wrap:hover .uc-avatar-overlay { opacity: 1; }

.uc-avatar-img {
  width: 88px; height: 88px;
  border-radius: 50%;
  object-fit: cover;
  display: block;
}
.uc-avatar-placeholder {
  width: 88px; height: 88px;
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, var(--bg2) 0%, var(--bg3) 100%);
  border: 1px solid var(--border-h);
  font-size: 36px;
  font-weight: 600;
  color: var(--accent);
  font-family: var(--font-head, 'Cormorant Garamond', serif);
  user-select: none;
  letter-spacing: .02em;
}
.uc-avatar-overlay {
  position: absolute; inset: 0;
  border-radius: 50%;
  background: rgba(0,0,0,.52);
  display: flex; align-items: center; justify-content: center;
  opacity: 0;
  transition: opacity .2s;
}

.uc-username {
  font-size: 17px;
  font-weight: 600;
  color: var(--ink);
  margin-bottom: 4px;
  letter-spacing: .01em;
}
.uc-role-badge {
  display: inline-block;
  font-size: 9px;
  font-family: var(--font-mono);
  letter-spacing: .12em;
  border-radius: 3px;
  padding: 1px 6px;
  margin-bottom: 6px;
  border: 1px solid;
}
.uc-role-admin {
  color: var(--accent);
  border-color: var(--accent-glow);
  background: var(--accent-soft);
}
.uc-role-user {
  color: #7ea8f8;
  border-color: rgba(126,168,248,.35);
  background: rgba(126,168,248,.06);
}
.uc-role-guest {
  color: var(--ink-3);
  border-color: var(--border);
  background: transparent;
}
.uc-hint {
  font-size: 11px;
  color: var(--ink-3);
  font-family: var(--font-mono);
}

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

/* mobile quick action buttons */
.uc-action-btn-mobile {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  font-size: 12px;
  color: var(--ink-2);
  background: transparent;
  border: 1px solid var(--border);
  border-radius: var(--radius-sm, 6px);
  cursor: pointer;
  font-family: var(--font-ui);
  transition: all .15s ease;
}
.uc-action-btn-mobile i { font-size: 13px; color: var(--ink-3); }
.uc-action-btn-mobile:hover { background: var(--accent-soft); color: var(--ink); }
.uc-action-btn-mobile:hover i { color: var(--accent); }

@media (max-width: 640px) {
  .mobile-context-column {
    margin-top: 4px;
  }

  .mobile-context-column .stats-card .card-body {
    padding: 14px !important;
  }

  .mobile-context-column .card:not(.stats-card) {
    max-height: 260px;
  }

  .date-badge-box {
    width: 36px;
    height: 36px;
  }

  .nav-pills {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    width: 100%;
  }

  .nav-pills .nav-item,
  .nav-pills .nav-link {
    width: 100%;
  }

  .nav-pills .nav-link {
    padding: 6px 8px !important;
    text-align: center;
  }

  .alert {
    align-items: flex-start !important;
  }

  .uc-action-btn-mobile {
    flex: 1 1 calc(33.333% - 6px);
    justify-content: center;
    min-width: 94px;
  }
}
</style>
