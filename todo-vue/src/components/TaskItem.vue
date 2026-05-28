<template>
  <div
    class="task-item card border-0 shadow-sm mb-2"
    :class="[`priority-${task.priority ?? 'medium'}`, { 'task-done': task.done, dragging: isDragging }]"
    :draggable="draggable && !editing && !props.readonly"
    @dragstart="$emit('drag-start', task.id)"
    @dragover.prevent="$emit('drag-over', task.id)"
    @dragend="$emit('drag-end')"
    @drop.prevent="$emit('drop', task.id)"
  >
    <div class="card-body py-3 px-4">
      <div class="d-flex align-items-start gap-3">
        <div v-if="selectMode" class="form-check flex-shrink-0 mt-1" @click.stop>
          <input
            type="checkbox"
            class="form-check-input"
            style="width:18px;height:18px;cursor:pointer;"
            :checked="selected"
            @change="$emit('select-toggle', task.id)"
          />
        </div>

        <span class="text-muted font-mono flex-shrink-0 mt-1 task-index">
          {{ String(index + 1).padStart(2, '0') }}
        </span>

        <button
          v-if="draggable && !props.readonly"
          type="button"
          class="btn btn-sm btn-outline-secondary border-0 p-1 drag-handle"
          title="拖拽排序"
        >
          <i class="bi bi-grip-vertical"></i>
        </button>

        <div class="form-check flex-shrink-0 mt-1">
          <input
            type="checkbox"
            class="form-check-input"
            style="width:18px;height:18px;cursor:pointer;"
            :checked="task.done"
            :disabled="editing || props.readonly"
            @change="!props.readonly && $emit('toggle', task.id)"
          />
        </div>

        <div class="flex-fill min-w-0">
          <template v-if="!editing">
            <div class="task-main-row">
              <span
                class="task-text fw-medium"
                :class="task.done ? 'text-muted' : ''"
                :style="task.animeId ? '' : 'cursor:text'"
                @dblclick="task.animeId ? undefined : startEdit()"
              >
                {{ task.text }}
              </span>

              <div class="task-meta-row">
                <span
                  v-if="task.duration"
                  class="task-meta-pill"
                  :title="`耗时 ${task.duration} 分钟，约 ${task.iceCream ?? 0} 个冰淇淋`"
                >
                  <i class="bi bi-clock text-muted"></i>
                  <span>{{ task.duration }}min</span>
                  <span class="text-muted">·</span>
                  <span>约 {{ task.iceCream ?? 0 }} 个冰淇淋</span>
                </span>

                <span v-if="task.isSports" class="badge sports-badge">
                  <i class="bi bi-fire"></i>
                  <span>{{ sportTypeLabel(task.sportType) }}</span>
                  <span v-if="task.calories" class="sports-separator">·</span>
                  <span v-if="task.calories">{{ task.calories }} 千卡</span>
                </span>

                <span class="badge priority-badge" :class="`priority-badge-${task.priority ?? 'medium'}`">
                  <i class="bi bi-flag"></i>{{ priorityLabel(task.priority) }}
                </span>

                <span class="text-muted font-mono d-none d-md-inline task-time">
                  {{ formatTime(task.createdAt) }}
                </span>

                <span
                  v-if="task.reminderEnabled && task.remindAt"
                  class="badge reminder-badge"
                  :class="{ 'reminder-sent': task.remindedAt }"
                  :title="task.remindedAt ? '已提醒' : '待提醒'"
                >
                  <i class="bi bi-bell"></i>
                  {{ formatReminder(task.remindAt) }}
                </span>

                <template v-if="!props.readonly">
                  <button
                    v-if="!task.animeId"
                    class="btn btn-sm btn-outline-dark border-0 p-1"
                    title="编辑任务"
                    @click="startEdit"
                  >
                    <i class="bi bi-pencil task-action-icon"></i>
                  </button>
                  <button
                    class="btn btn-sm btn-outline-secondary border-0 p-1"
                    title="复制任务"
                    @click="$emit('copy', task.id)"
                  >
                    <i class="bi bi-files task-action-icon"></i>
                  </button>
                  <button
                    class="btn btn-sm btn-outline-danger border-0 p-1"
                    title="删除任务"
                    @click="$emit('delete', task.id)"
                  >
                    <i class="bi bi-trash3 task-action-icon"></i>
                  </button>
                </template>
              </div>
            </div>

            <div v-if="images.length || links.length" class="mt-2 d-flex flex-wrap gap-2">
              <OssImage
                v-for="img in images"
                :key="img.id ?? img.url"
                :src="img.url"
                :alt="img.filename ?? '附件'"
                img-class="rounded-2 border object-fit-cover"
                img-style="width:72px;height:72px;cursor:pointer;transition:transform .15s;"
                @click="$emit('lightbox', $event)"
              />
              <a
                v-for="link in links"
                :key="link.id ?? link.url"
                :href="link.url"
                target="_blank"
                rel="noopener noreferrer"
                class="badge link-badge"
              >
                <i class="bi bi-box-arrow-up-right flex-shrink-0"></i>
                <span class="text-truncate">{{ shorten(link.url) }}</span>
              </a>
            </div>

            <div v-if="tags.length" class="mt-2 d-flex flex-wrap gap-1">
              <TagChip
                v-for="tag in tags"
                :key="tag.id"
                :name="tag.name"
                :color="tag.color"
                clickable
                @click="$emit('tag-click', tag.id)"
              />
            </div>

            <SubTaskList v-if="!editing" :task-id="task.id" :readonly="props.readonly" />
          </template>

          <template v-else>
            <div class="edit-box p-3 rounded-2">
              <div class="mb-3">
                <label class="form-label text-muted mb-1 edit-label-title">任务内容</label>
                <textarea
                  ref="editInputRef"
                  v-model="editText"
                  class="form-control form-control-sm"
                  rows="2"
                  style="resize:none;"
                  @keydown.enter.ctrl="saveEdit"
                  @keydown.esc="cancelEdit"
                ></textarea>
                <div class="text-muted mt-1 edit-help">
                  <i class="bi bi-info-circle me-1"></i>Ctrl+Enter 保存，Esc 取消
                </div>
              </div>

              <div class="mb-3 d-flex align-items-center gap-3 flex-wrap">
                <div class="d-flex align-items-center gap-2">
                  <i class="bi bi-clock text-muted"></i>
                  <input
                    v-model.number="editDuration"
                    type="number"
                    min="0"
                    class="form-control form-control-sm text-center"
                    style="width:72px;font-size:12px;"
                    placeholder="分钟"
                  />
                  <span class="text-muted small">分钟</span>
                  <span v-if="editDuration" class="text-muted small">
                    约 {{ Math.ceil(editDuration / 45) }} 个冰淇淋
                  </span>
                </div>

                <div class="d-flex align-items-center gap-2">
                  <button
                    type="button"
                    class="btn btn-sm"
                    :class="editIsSports ? 'btn-danger' : 'btn-outline-secondary'"
                    @click="editIsSports = !editIsSports"
                  >
                    <i class="bi bi-fire me-1"></i>运动
                  </button>
                  <template v-if="editIsSports">
                    <select
                      v-model="editSportType"
                      class="form-select form-select-sm"
                      style="width:98px;font-size:12px;"
                    >
                      <option :value="undefined">类型</option>
                      <option v-for="option in SPORT_TYPE_OPTIONS" :key="option.value" :value="option.value">
                        {{ option.label }}
                      </option>
                    </select>
                    <input
                      v-model.number="editCalories"
                      type="number"
                      min="0"
                      class="form-control form-control-sm text-center"
                      style="width:72px;font-size:12px;"
                      placeholder="千卡"
                    />
                    <span class="text-muted small">千卡</span>
                  </template>
                </div>
              </div>

              <div class="mb-3 d-flex align-items-center gap-2 flex-wrap">
                <span class="edit-label"><i class="bi bi-flag me-1"></i>优先级</span>
                <select v-model="editPriority" class="form-select form-select-sm priority-select">
                  <option value="low">低</option>
                  <option value="medium">中</option>
                  <option value="high">高</option>
                  <option value="urgent">急</option>
                </select>
              </div>

              <div class="mb-3 d-flex align-items-center gap-2 flex-wrap">
                <div class="form-check form-switch mb-0">
                  <input :id="`task-reminder-${task.id}`" v-model="editReminderEnabled" class="form-check-input" type="checkbox" />
                  <label class="form-check-label text-muted small" :for="`task-reminder-${task.id}`">
                    <i class="bi bi-bell me-1"></i>提醒
                  </label>
                </div>
                <input
                  v-if="editReminderEnabled"
                  v-model="editRemindAt"
                  type="datetime-local"
                  class="form-control form-control-sm reminder-input"
                />
              </div>

              <div class="mb-3">
                <label class="form-label text-muted mb-1 edit-label-title">
                  <i class="bi bi-image me-1"></i>图片
                </label>
                <div class="d-flex flex-wrap gap-2 mb-2">
                  <div v-for="img in editImages" :key="img.id ?? img.tempId" class="edit-image">
                    <OssImage v-if="img.url && !img.dataUrl" :src="img.url" img-class="w-100 h-100 rounded-2 border object-fit-cover" />
                    <img
                      v-else
                      :src="img.dataUrl ?? img.url"
                      class="w-100 h-100 rounded-2 border object-fit-cover"
                      :style="img.uploading ? 'opacity:.5' : ''"
                      alt=""
                    />
                    <div v-if="img.uploading" class="position-absolute top-50 start-50 translate-middle">
                      <div class="spinner-border spinner-border-sm text-dark"></div>
                    </div>
                    <button
                      v-else
                      type="button"
                      class="btn-close position-absolute top-0 end-0 bg-dark rounded-circle p-1"
                      style="font-size:8px;transform:translate(40%,-40%);"
                      @click="removeEditImage(img.id ?? img.tempId ?? '')"
                    ></button>
                  </div>
                  <button
                    type="button"
                    class="btn btn-outline-dark btn-sm d-flex align-items-center justify-content-center rounded-2 add-image-btn"
                    @click="editFileRef?.click()"
                  >
                    <i class="bi bi-plus-lg"></i>
                  </button>
                </div>
                <input ref="editFileRef" type="file" accept="image/*" multiple class="d-none" @change="onEditFileChange" />
              </div>

              <div class="mb-3">
                <label class="form-label text-muted mb-1 edit-label-title">
                  <i class="bi bi-link-45deg me-1"></i>链接
                </label>
                <div class="d-flex flex-wrap gap-2 mb-2">
                  <span v-for="(link, i) in editLinks" :key="link.id ?? i" class="badge edit-link-chip">
                    <i class="bi bi-link-45deg flex-shrink-0"></i>
                    <span class="text-truncate">{{ shorten(link.url) }}</span>
                    <button type="button" class="btn-close ms-1" @click="editLinks.splice(i, 1)"></button>
                  </span>
                </div>
                <div class="input-group input-group-sm">
                  <span class="input-group-text bg-white">
                    <i class="bi bi-link text-muted"></i>
                  </span>
                  <input
                    v-model="newLinkUrl"
                    type="url"
                    class="form-control"
                    placeholder="https://example.com"
                    @keydown.enter.prevent="addEditLink"
                  />
                  <button class="btn btn-outline-dark btn-sm" type="button" @click="addEditLink">
                    添加
                  </button>
                </div>
              </div>

              <div class="mb-3">
                <label class="form-label text-muted mb-1 edit-label-title">
                  <i class="bi bi-tags me-1"></i>标签
                </label>
                <TagSelector v-model="editTagIds" />
              </div>

              <div class="d-flex gap-2 justify-content-end">
                <button class="btn btn-sm btn-outline-secondary" :disabled="saving" @click="cancelEdit">
                  <i class="bi bi-x me-1"></i>取消
                </button>
                <button class="btn btn-sm btn-primary" :disabled="saving || editImages.some(i => i.uploading)" @click="saveEdit">
                  <span v-if="saving" class="spinner-border spinner-border-sm me-1"></span>
                  <i v-else class="bi bi-check-lg me-1"></i>保存
                </button>
              </div>
            </div>
          </template>
        </div>
      </div>

      <div v-if="task.anime && !editing" class="anime-block mt-3">
        <div class="anime-cover-wrap" @click="animeExpanded = !animeExpanded">
          <OssImage v-if="task.anime.coverUrl" :src="task.anime.coverUrl" :alt="task.anime.name" img-class="anime-cover-img" />
          <div v-else class="anime-cover-placeholder">
            <i class="bi bi-image"></i>
          </div>

          <div class="anime-info-bar">
            <div class="anime-info-title">{{ task.anime.name }}</div>
            <div class="anime-info-sub">
              <span class="anime-ep-badge">
                第 {{ task.anime.currentEp }} / {{ task.anime.totalEp ?? '?' }} 话
              </span>
              <div class="anime-progress-track">
                <div
                  class="anime-progress-fill"
                  :style="{
                    width: progressPct(task.anime) + '%',
                    background: task.anime.status === 'completed' ? '#28c840' : '#ffc107'
                  }"
                ></div>
              </div>
            </div>
          </div>

          <div class="anime-expand-hint">
            <i :class="animeExpanded ? 'bi bi-chevron-up' : 'bi bi-pencil-square'"></i>
          </div>

          <a
            v-if="task.anime.siteUrl"
            :href="task.anime.siteUrl"
            target="_blank"
            rel="noopener noreferrer"
            class="anime-play-btn"
            @click.stop
          >
            <i class="bi bi-play-fill me-1"></i>去看番
          </a>
        </div>

        <Transition name="anime-edit">
          <div v-if="animeExpanded" class="anime-edit-panel" @click.stop>
            <div class="d-flex align-items-center gap-2 mb-2">
              <span class="edit-label"><i class="bi bi-collection-play me-1"></i>观看进度</span>
              <button
                class="btn btn-sm btn-outline-secondary py-0 px-2"
                style="font-size:13px;line-height:1.8;"
                :disabled="animeEp <= 0"
                @click="animeEp = Math.max(0, animeEp - 1)"
              >
                -
              </button>
              <input
                v-model.number="animeEp"
                type="number"
                min="0"
                :max="task.anime.totalEp ?? 9999"
                class="form-control form-control-sm text-center"
                style="width:64px;font-size:13px;"
              />
              <span class="edit-label">/ {{ task.anime.totalEp ?? '?' }} 话</span>
              <button
                class="btn btn-sm btn-outline-warning py-0 px-2"
                style="font-size:13px;line-height:1.8;"
                :disabled="task.anime.totalEp != null && animeEp >= task.anime.totalEp"
                @click="animeEp = animeEp + 1"
              >
                +
              </button>
            </div>

            <div class="d-flex align-items-center gap-2 mb-3">
              <span class="edit-label"><i class="bi bi-link-45deg me-1"></i>网页链接</span>
              <input v-model.trim="animeSiteUrl" type="url" class="form-control form-control-sm flex-fill" style="font-size:12px;" placeholder="https://..." />
              <a
                v-if="animeSiteUrl"
                :href="animeSiteUrl"
                target="_blank"
                rel="noopener noreferrer"
                class="btn btn-sm btn-outline-secondary py-0 px-2"
                @click.stop
              >
                <i class="bi bi-box-arrow-up-right"></i>
              </a>
            </div>

            <div class="d-flex justify-content-end gap-2">
              <button class="btn btn-sm btn-outline-secondary py-1 px-3" style="font-size:12px;" @click="resetAnimeEdit">
                <i class="bi bi-arrow-counterclockwise me-1"></i>重置
              </button>
              <button class="btn btn-sm btn-dark py-1 px-3" style="font-size:12px;" :disabled="animeSaving" @click="saveAnimeEdit">
                <span v-if="animeSaving" class="spinner-border spinner-border-sm me-1" style="width:11px;height:11px;"></span>
                <i v-else class="bi bi-check-circle me-1"></i>
                同步到番剧
              </button>
            </div>
          </div>
        </Transition>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, ref, watch } from 'vue'
import { fileApi } from '@/api/file'
import OssImage from './OssImage.vue'
import TagChip from './TagChip.vue'
import TagSelector from './TagSelector.vue'
import SubTaskList from './SubTaskList.vue'
import { useToast } from './useToast'
import { useTaskStore } from '@/stores/task'
import { SPORT_TYPE_OPTIONS, sportTypeLabel } from '@/constants/sports'
import type { AnimeInfo, SportType, Task } from '@/types'

interface EditImage {
  id?: number
  tempId?: string
  url?: string
  dataUrl?: string
  filename?: string
  size?: number
  uploading?: boolean
}

interface EditLink {
  id?: number
  url: string
  title?: string
}

const props = defineProps<{
  task: Task
  index: number
  selectMode?: boolean
  selected?: boolean
  readonly?: boolean
  draggable?: boolean
  isDragging?: boolean
}>()

const emit = defineEmits<{
  toggle: [id: number]
  delete: [id: number]
  lightbox: [url: string]
  copy: [id: number]
  'select-toggle': [id: number]
  'tag-click': [tagId: number]
  'drag-start': [id: number]
  'drag-over': [id: number]
  'drag-end': []
  drop: [id: number]
  update: [id: number, payload: {
    text: string
    isSports: boolean
    sportType?: SportType
    calories?: number
    duration?: number
    priority: 'low' | 'medium' | 'high' | 'urgent'
    remindAt?: string
    reminderEnabled?: boolean
    images: { url: string; filename?: string; size?: number }[]
    links: { url: string }[]
    tagIds: number[]
  }]
}>()

const { show: showToast } = useToast()
const taskStore = useTaskStore()

const images = computed(() => props.task.images ?? [])
const links = computed(() => props.task.links ?? [])
const tags = computed(() => props.task.tags ?? [])

const editing = ref(false)
const saving = ref(false)
const editText = ref('')
const editImages = ref<EditImage[]>([])
const editLinks = ref<EditLink[]>([])
const newLinkUrl = ref('')
const editInputRef = ref<HTMLTextAreaElement>()
const editFileRef = ref<HTMLInputElement>()
const editIsSports = ref(false)
const editSportType = ref<SportType | undefined>(undefined)
const editCalories = ref<number | undefined>(undefined)
const editDuration = ref<number | undefined>(undefined)
const editPriority = ref<'low' | 'medium' | 'high' | 'urgent'>('medium')
const editReminderEnabled = ref(false)
const editRemindAt = ref('')
const editTagIds = ref<number[]>([])

function startEdit() {
  editText.value = props.task.text
  editImages.value = images.value.map(i => ({ id: i.id, url: i.url, filename: i.filename, size: i.size }))
  editLinks.value = links.value.map(l => ({ id: l.id, url: l.url, title: l.title }))
  editIsSports.value = props.task.isSports ?? false
  editSportType.value = props.task.sportType
  editCalories.value = props.task.calories ?? undefined
  editDuration.value = props.task.duration ?? undefined
  editPriority.value = props.task.priority ?? 'medium'
  editReminderEnabled.value = !!props.task.reminderEnabled
  editRemindAt.value = toDatetimeLocal(props.task.remindAt)
  editTagIds.value = tags.value.map(t => t.id)
  editing.value = true
  nextTick(() => {
    editInputRef.value?.focus()
    editInputRef.value?.select()
  })
}

function cancelEdit() {
  editing.value = false
  newLinkUrl.value = ''
  editIsSports.value = false
  editSportType.value = undefined
  editCalories.value = undefined
  editDuration.value = undefined
  editPriority.value = 'medium'
  editReminderEnabled.value = false
  editRemindAt.value = ''
  editTagIds.value = []
}

async function saveEdit() {
  if (!editText.value.trim() && editImages.value.length === 0) {
    showToast('任务内容不能为空', 'error')
    return
  }
  if (editImages.value.some(i => i.uploading)) {
    showToast('图片上传中，请稍候', 'error')
    return
  }
  saving.value = true
  try {
    emit('update', props.task.id, {
      text: editText.value.trim() || '(无题)',
      isSports: editIsSports.value,
      sportType: editIsSports.value ? editSportType.value : undefined,
      calories: editCalories.value,
      duration: editDuration.value,
      priority: editPriority.value,
      remindAt: editReminderEnabled.value && editRemindAt.value ? editRemindAt.value : undefined,
      reminderEnabled: editReminderEnabled.value && !!editRemindAt.value,
      images: editImages.value.filter(i => i.url).map(i => ({ url: i.url!, filename: i.filename, size: i.size })),
      links: editLinks.value.map(l => ({ url: l.url })),
      tagIds: editTagIds.value
    })
    editing.value = false
    newLinkUrl.value = ''
  } finally {
    saving.value = false
  }
}

function addEditLink() {
  let url = newLinkUrl.value.trim()
  if (!url) return
  if (!/^https?:\/\//i.test(url)) url = 'https://' + url
  try {
    new URL(url)
  } catch {
    showToast('链接格式不正确', 'error')
    return
  }
  editLinks.value.push({ url })
  newLinkUrl.value = ''
}

function removeEditImage(idOrTempId: number | string) {
  editImages.value = editImages.value.filter(i => i.id !== idOrTempId && i.tempId !== idOrTempId)
}

async function onEditFileChange(e: Event) {
  const files = Array.from((e.target as HTMLInputElement).files ?? [])
  ;(e.target as HTMLInputElement).value = ''
  for (const file of files) {
    if (!file.type.startsWith('image/')) continue
    const dataUrl = await readDataUrl(file)
    const tempId = `edit-${Date.now()}-${Math.random()}`
    editImages.value.push({ tempId, dataUrl, uploading: true })
    try {
      const result = await fileApi.upload(file)
      const found = editImages.value.find(i => i.tempId === tempId)
      if (found) {
        found.url = result.url
        found.filename = result.filename
        found.size = result.size
        found.uploading = false
      }
    } catch (err: unknown) {
      editImages.value = editImages.value.filter(i => i.tempId !== tempId)
      showToast('图片上传失败: ' + (err instanceof Error ? err.message : '未知错误'), 'error')
    }
  }
}

function readDataUrl(file: File): Promise<string> {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => resolve(reader.result as string)
    reader.onerror = reject
    reader.readAsDataURL(file)
  })
}

const animeExpanded = ref(false)
const animeEp = ref(0)
const animeSiteUrl = ref('')
const animeSaving = ref(false)

watch(() => props.task.anime, (anime) => {
  if (!animeExpanded.value) {
    animeEp.value = anime?.currentEp ?? 0
    animeSiteUrl.value = anime?.siteUrl ?? ''
  }
}, { immediate: true, deep: true })

watch(editIsSports, (enabled) => {
  if (!enabled) editSportType.value = undefined
})

function resetAnimeEdit() {
  animeEp.value = props.task.anime?.currentEp ?? 0
  animeSiteUrl.value = props.task.anime?.siteUrl ?? ''
}

async function saveAnimeEdit() {
  animeSaving.value = true
  try {
    await taskStore.updateLinkedAnime(props.task.id, {
      currentEp: animeEp.value,
      siteUrl: animeSiteUrl.value || undefined
    })
    showToast('已同步到番剧')
    animeExpanded.value = false
  } catch (e: unknown) {
    showToast(e instanceof Error ? e.message : '同步失败', 'error')
  } finally {
    animeSaving.value = false
  }
}

function progressPct(anime: AnimeInfo): number {
  if (!anime.totalEp || anime.totalEp === 0) return 0
  return Math.min(100, Math.round((anime.currentEp / anime.totalEp) * 100))
}

function shorten(url: string) {
  try {
    const u = new URL(url)
    return u.hostname.replace(/^www\./, '') + (u.pathname !== '/' ? u.pathname : '')
  } catch {
    return url
  }
}

function formatTime(value: string) {
  return new Date(value).toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit',
    hour12: false
  })
}

function toDatetimeLocal(value?: string) {
  if (!value) return ''
  return value.slice(0, 16)
}

function formatReminder(value: string) {
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value.slice(0, 16).replace('T', ' ')
  return date.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    hour12: false
  })
}

function priorityLabel(priority?: string) {
  return ({ low: '低', medium: '中', high: '高', urgent: '急' } as Record<string, string>)[priority ?? 'medium'] ?? '中'
}
</script>

<style scoped>
.task-index,
.task-time {
  font-size: 12px;
}

.task-item {
  border-left: 3px solid transparent !important;
}

.task-item.priority-low {
  border-left-color: #8a94a6 !important;
}

.task-item.priority-medium {
  border-left-color: #4f8cff !important;
}

.task-item.priority-high {
  border-left-color: #ff9f1c !important;
}

.task-item.priority-urgent {
  border-left-color: #dc3545 !important;
}

.task-item.dragging {
  opacity: .55;
}

.drag-handle {
  cursor: grab;
  color: var(--ink-3);
}

.task-main-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
}

.task-text {
  flex: 1 1 auto;
  min-width: 0;
  color: var(--ink);
  font-family: var(--font-ui);
  font-size: 14px;
  line-height: 1.6;
  overflow-wrap: anywhere;
  word-break: break-word;
}

.task-meta-row {
  display: flex;
  flex: 0 0 auto;
  align-items: center;
  justify-content: flex-end;
  flex-wrap: wrap;
  gap: 8px;
  max-width: 54%;
}

.task-meta-pill {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--ink-2);
  font-size: 12px;
  white-space: nowrap;
}

.sports-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  background: #dc3545;
  font-size: 10px;
}

.sports-separator {
  opacity: .7;
}

.priority-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--ink-2);
  background: var(--surface-2);
  border: 1px solid var(--border);
  font-size: 10px;
}

.priority-badge-high {
  color: #9a5a00;
  background: #fff4df;
  border-color: #ffd699;
}

.priority-badge-urgent {
  color: #b02a37;
  background: #fff0f1;
  border-color: #ffc2c8;
}

.priority-select {
  width: 110px;
}

.task-action-icon {
  font-size: 13px;
}

.link-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  max-width: 200px;
  align-self: flex-start;
  padding: 4px 8px;
  color: var(--ink-2);
  background: var(--surface-2);
  border: 1px solid var(--border);
  border-radius: var(--radius-sm);
  font-size: 11px;
  font-weight: 400;
  text-decoration: none;
}

.font-mono {
  font-family: var(--font-mono) !important;
}

.edit-box {
  background: var(--surface-2);
  border: 1px solid var(--border);
  animation: editOpen 0.2s ease;
}

.edit-label-title {
  font-size: 11px;
  text-transform: uppercase;
}

.edit-help {
  font-size: 11px;
}

.reminder-input {
  max-width: 215px;
}

.edit-image,
.add-image-btn {
  width: 72px;
  height: 72px;
}

.add-image-btn {
  border-style: dashed !important;
}

.edit-link-chip {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  max-width: 220px;
  color: #333;
  background: #e8e8e8;
  font-size: 11px;
  font-weight: 400;
}

.edit-link-chip .btn-close {
  width: 8px;
  height: 8px;
  padding: 0;
}

.reminder-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--accent) !important;
  background: var(--accent-soft) !important;
  border: 1px solid var(--accent-glow);
  font-size: 10px;
}

.reminder-badge.reminder-sent {
  color: var(--ink-3) !important;
  background: var(--bg2) !important;
  border-color: var(--border);
}

@keyframes editOpen {
  from { opacity: 0; transform: translateY(-6px); }
  to { opacity: 1; transform: translateY(0); }
}

.anime-block {
  border-radius: var(--radius-md, 10px);
  overflow: hidden;
  border: 1px solid var(--border);
}

.anime-cover-wrap {
  position: relative;
  cursor: pointer;
  overflow: hidden;
  aspect-ratio: 16 / 7;
  background: #111;
}

.anime-cover-img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform .5s cubic-bezier(.25,.46,.45,.94);
}

.anime-cover-wrap:hover .anime-cover-img {
  transform: scale(1.06);
}

.anime-cover-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  color: var(--ink-3);
  background: var(--bg2);
}

.anime-info-bar {
  position: absolute;
  right: 0;
  bottom: 0;
  left: 0;
  padding: 20px 14px 12px;
  background: linear-gradient(to top, rgba(0,0,0,.85) 0%, rgba(0,0,0,.4) 55%, transparent 100%);
  pointer-events: none;
}

.anime-info-title {
  margin-bottom: 6px;
  overflow: hidden;
  color: #fff;
  font-size: 14px;
  font-weight: 700;
  line-height: 1.3;
  text-overflow: ellipsis;
  text-shadow: 0 1px 4px rgba(0,0,0,.6);
  white-space: nowrap;
}

.anime-info-sub {
  display: flex;
  align-items: center;
  gap: 10px;
}

.anime-ep-badge {
  flex-shrink: 0;
  padding: 2px 10px;
  color: rgba(255,255,255,.9);
  background: rgba(255,255,255,.12);
  border-radius: 99px;
  font-family: var(--font-mono);
  font-size: 10px;
  white-space: nowrap;
}

.anime-progress-track {
  flex: 1;
  height: 3px;
  overflow: hidden;
  background: rgba(255,255,255,.2);
  border-radius: 99px;
}

.anime-progress-fill {
  height: 100%;
  border-radius: 99px;
  transition: width .4s ease;
}

.anime-expand-hint {
  position: absolute;
  top: 8px;
  right: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  color: rgba(255,255,255,.8);
  background: rgba(0,0,0,.4);
  border-radius: 50%;
  font-size: 12px;
  opacity: 0;
  transition: all .2s ease;
}

.anime-cover-wrap:hover .anime-expand-hint {
  opacity: 1;
  background: rgba(0,0,0,.6);
}

.anime-play-btn {
  position: absolute;
  right: 14px;
  bottom: 14px;
  padding: 5px 14px;
  color: #000;
  background: rgba(255,193,7,.92);
  border-radius: 99px;
  font-size: 11px;
  font-weight: 600;
  text-decoration: none;
  opacity: 0;
  pointer-events: none;
  transform: translateY(6px);
  transition: opacity .25s ease, transform .25s ease;
}

.anime-cover-wrap:hover .anime-play-btn {
  opacity: 1;
  pointer-events: auto;
  transform: translateY(0);
}

.anime-edit-panel {
  padding: 14px;
  background: var(--surface-2);
  border-top: 1px solid var(--border);
}

.edit-label {
  flex-shrink: 0;
  color: var(--ink-2);
  font-family: var(--font-mono);
  font-size: 11px;
  white-space: nowrap;
}

.anime-edit-enter-active,
.anime-edit-leave-active {
  overflow: hidden;
  transition: all .22s ease;
}

.anime-edit-enter-from,
.anime-edit-leave-to {
  max-height: 0;
  opacity: 0;
}

.anime-edit-enter-to,
.anime-edit-leave-from {
  max-height: 200px;
  opacity: 1;
}

@media (max-width: 640px) {
  .task-item .card-body {
    padding: 10px 12px !important;
  }

  .task-item {
    margin-bottom: 8px !important;
  }

  .task-item > .card-body > .d-flex {
    gap: 8px !important;
  }

  .task-index {
    display: none;
  }

  .task-main-row {
    flex-direction: column;
    gap: 6px;
  }

  .task-meta-row {
    justify-content: flex-start;
    width: 100%;
    max-width: none;
    gap: 6px;
  }

  .task-text {
    width: 100%;
    font-size: 13px;
    line-height: 1.55;
  }

  .task-meta-row .badge {
    padding: 2px 6px !important;
    font-size: 9px !important;
  }

  .task-meta-row button {
    padding: 2px 4px !important;
  }

  .task-meta-row button i {
    font-size: 11px !important;
  }

  .anime-cover-wrap {
    aspect-ratio: 16 / 9;
  }

  .edit-box {
    padding: 10px !important;
  }

  .edit-box .d-flex {
    align-items: stretch !important;
  }

  .reminder-input,
  .edit-box .input-group,
  .edit-box input[type="datetime-local"] {
    width: 100% !important;
    max-width: none;
  }

  .anime-info-sub,
  .anime-edit-panel .d-flex {
    flex-wrap: wrap;
  }

  .anime-play-btn {
    opacity: 1;
    pointer-events: auto;
    transform: none;
  }
}

@media (max-width: 390px) {
  .task-meta-pill {
    white-space: normal;
  }

  .edit-image,
  .add-image-btn {
    width: 64px;
    height: 64px;
  }
}
</style>
