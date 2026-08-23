<template>
  <div class="card task-compose mb-3" :aria-busy="submitting">
    <div class="card-body">
      <fieldset class="border-0 m-0 p-0 w-100" :disabled="submitting">
      <div class="compose-input-group mb-3">
        <input
          ref="inputRef"
          v-model="text"
          type="text"
          class="compose-input"
          placeholder="添加一个新任务"
          autocomplete="off"
          @keydown.enter="submit"
        />
        <button class="compose-submit-btn" :disabled="submitting" @click="submit" title="添加任务">
          <span v-if="submitting" class="spinner-border spinner-border-sm"></span>
          <i v-else class="bi bi-plus-lg"></i>
        </button>
      </div>

      <div v-if="draftRestored" class="draft-banner mb-2">
        <span><i class="bi bi-pencil-square me-1"></i>Recovered local draft</span>
        <button type="button" class="btn btn-sm btn-link p-0" @click="discardDraft">Discard</button>
      </div>

      <div class="compose-tools">
        <label class="tool-field">
          <i class="bi bi-calendar3"></i>
          <input v-model="taskDate" type="date" class="form-control form-control-sm" />
        </label>

        <label class="tool-field compact">
          <i class="bi bi-clock"></i>
          <input v-model.number="duration" type="number" min="0" class="form-control form-control-sm" placeholder="分钟" />
        </label>

        <button type="button" class="btn btn-sm" :class="isSports ? 'btn-danger' : 'btn-outline-secondary'" @click="isSports = !isSports">
          <i class="bi bi-fire me-1"></i>运动
        </button>

        <label class="tool-field compact priority-field">
          <i class="bi bi-flag"></i>
          <select v-model="priority" class="form-select form-select-sm">
            <option value="low">低</option>
            <option value="medium">中</option>
            <option value="high">高</option>
            <option value="urgent">急</option>
          </select>
        </label>

        <label v-if="isSports" class="tool-field compact">
          <input v-model.number="calories" type="number" min="0" class="form-control form-control-sm" placeholder="千卡" />
        </label>

        <label v-if="isSports" class="tool-field compact sport-type-field">
          <i class="bi bi-activity"></i>
          <select v-model="sportType" class="form-select form-select-sm">
            <option :value="undefined">运动类型</option>
            <option v-for="option in SPORT_TYPE_OPTIONS" :key="option.value" :value="option.value">
              {{ option.label }}
            </option>
          </select>
        </label>

        <div class="form-check form-switch mb-0">
          <input id="compose-reminder" v-model="reminderEnabled" class="form-check-input" type="checkbox" />
          <label class="form-check-label" for="compose-reminder">提醒</label>
        </div>

        <input
          v-if="reminderEnabled"
          v-model="remindAt"
          type="datetime-local"
          class="form-control form-control-sm reminder-input"
        />
      </div>

      <div class="compose-tools mt-2">
        <button class="btn btn-sm" :class="draftImages.length ? 'btn-primary' : 'btn-outline-secondary'" @click="fileInputRef?.click()">
          <i class="bi bi-image me-1"></i>图片
          <span v-if="draftImages.length" class="badge text-bg-light ms-1">{{ draftImages.length }}</span>
        </button>

        <button class="btn btn-sm" :class="draftLinks.length ? 'btn-primary' : 'btn-outline-secondary'" @click="showLinkPanel = !showLinkPanel">
          <i class="bi bi-link-45deg me-1"></i>链接
          <span v-if="draftLinks.length" class="badge text-bg-light ms-1">{{ draftLinks.length }}</span>
        </button>

        <span v-if="duration" class="text-muted small">约 {{ iceCreamPreview }} 个冰淇淋</span>
        <input ref="fileInputRef" type="file" accept="image/*" multiple class="d-none" @change="onFileChange" />
      </div>

      <Transition name="slide-down">
        <div v-if="showLinkPanel" class="link-panel mt-3">
          <div class="input-group input-group-sm">
            <span class="input-group-text"><i class="bi bi-link"></i></span>
            <input v-model="linkUrl" type="url" class="form-control" placeholder="https://example.com" @keydown.enter.prevent="addLink" />
            <button class="btn btn-primary" @click="addLink"><i class="bi bi-plus-lg"></i></button>
          </div>
          <div v-if="draftLinks.length" class="d-flex flex-wrap gap-2 mt-2">
            <span v-for="(url, i) in draftLinks" :key="i" class="badge link-chip">
              <i class="bi bi-link-45deg"></i>
              <span class="text-truncate">{{ shortenUrl(url) }}</span>
              <button type="button" class="btn-close" @click="draftLinks.splice(i, 1)"></button>
            </span>
          </div>
        </div>
      </Transition>

      <div class="mt-2">
        <TagSelector v-model="tagIds" />
      </div>

      <div v-if="draftImages.length" class="d-flex flex-wrap gap-2 mt-3">
        <div v-for="img in draftImages" :key="img.tempId" class="image-preview">
          <img :src="img.dataUrl" :style="img.uploading ? 'opacity:.5' : ''" alt="" />
          <div v-if="img.uploading" class="position-absolute top-50 start-50 translate-middle">
            <div class="spinner-border spinner-border-sm text-primary" role="status"></div>
          </div>
          <button v-else type="button" class="btn-close image-remove" @click="removeImage(img.tempId)"></button>
        </div>
      </div>
      </fieldset>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, watch, ref } from 'vue'
import { fileApi } from '@/api/file'
import { useToast } from './useToast'
import TagSelector from './TagSelector.vue'
import { SPORT_TYPE_OPTIONS } from '@/constants/sports'
import { appToday } from '@/utils/date'
import type { CreateTaskRequest, DraftImage, SportType } from '@/types'

const props = defineProps<{
  submitHandler: (payload: CreateTaskRequest) => Promise<void>
}>()

const { show: showToast } = useToast()

const text = ref('')
const todayStr = appToday()
const taskDate = ref(todayStr)
const isSports = ref(false)
const sportType = ref<SportType | undefined>(undefined)
const calories = ref<number | undefined>(undefined)
const duration = ref<number | undefined>(undefined)
const priority = ref<'low' | 'medium' | 'high' | 'urgent'>('medium')
const reminderEnabled = ref(false)
const remindAt = ref('')
const tagIds = ref<number[]>([])
const submitting = ref(false)
const showLinkPanel = ref(false)
const linkUrl = ref('')
const draftImages = ref<DraftImage[]>([])
const draftLinks = ref<string[]>([])
const inputRef = ref<HTMLInputElement>()
const fileInputRef = ref<HTMLInputElement>()
const draftRestored = ref(false)

const DRAFT_KEY = 'todo_task_compose_draft_v1'

const iceCreamPreview = computed(() => duration.value ? Math.ceil(duration.value / 45) : 0)

watch(isSports, (enabled) => {
  if (!enabled) sportType.value = undefined
})

function hasDraftContent() {
  return !!text.value.trim()
    || taskDate.value !== todayStr
    || isSports.value
    || sportType.value != null
    || calories.value != null
    || duration.value != null
    || priority.value !== 'medium'
    || reminderEnabled.value
    || !!remindAt.value
    || tagIds.value.length > 0
    || draftLinks.value.length > 0
}

function clearDraftStorage() {
  localStorage.removeItem(DRAFT_KEY)
  draftRestored.value = false
}

function saveDraft() {
  if (!hasDraftContent()) {
    clearDraftStorage()
    return
  }
  localStorage.setItem(DRAFT_KEY, JSON.stringify({
    text: text.value,
    taskDate: taskDate.value,
    isSports: isSports.value,
    sportType: sportType.value,
    calories: calories.value,
    duration: duration.value,
    priority: priority.value,
    reminderEnabled: reminderEnabled.value,
    remindAt: remindAt.value,
    tagIds: tagIds.value,
    draftLinks: draftLinks.value
  }))
}

function restoreDraft() {
  const raw = localStorage.getItem(DRAFT_KEY)
  if (!raw) return
  try {
    const draft = JSON.parse(raw) as {
      text?: string
      taskDate?: string
      isSports?: boolean
      sportType?: SportType
      calories?: number
      duration?: number
      priority?: 'low' | 'medium' | 'high' | 'urgent'
      reminderEnabled?: boolean
      remindAt?: string
      tagIds?: number[]
      draftLinks?: string[]
    }
    text.value = draft.text ?? ''
    taskDate.value = draft.taskDate ?? todayStr
    isSports.value = !!draft.isSports
    sportType.value = draft.sportType
    calories.value = draft.calories
    duration.value = draft.duration
    priority.value = draft.priority ?? 'medium'
    reminderEnabled.value = !!draft.reminderEnabled
    remindAt.value = draft.remindAt ?? ''
    tagIds.value = Array.isArray(draft.tagIds) ? draft.tagIds : []
    draftLinks.value = Array.isArray(draft.draftLinks) ? draft.draftLinks : []
    draftRestored.value = hasDraftContent()
  } catch {
    clearDraftStorage()
  }
}

function discardDraft() {
  text.value = ''
  taskDate.value = todayStr
  isSports.value = false
  sportType.value = undefined
  calories.value = undefined
  duration.value = undefined
  priority.value = 'medium'
  reminderEnabled.value = false
  remindAt.value = ''
  tagIds.value = []
  draftLinks.value = []
  showLinkPanel.value = false
  clearDraftStorage()
}

function shortenUrl(url: string) {
  try {
    const u = new URL(url)
    return u.hostname.replace(/^www\./, '') + (u.pathname !== '/' ? u.pathname : '')
  } catch {
    return url
  }
}

function addLink() {
  let url = linkUrl.value.trim()
  if (!url) return
  if (!/^https?:\/\//i.test(url)) url = 'https://' + url
  try {
    new URL(url)
  } catch {
    showToast('链接格式不正确', 'error')
    return
  }
  draftLinks.value.push(url)
  linkUrl.value = ''
}

async function onFileChange(e: Event) {
  const input = e.target as HTMLInputElement
  const files = Array.from(input.files ?? [])
  input.value = ''
  for (const file of files) {
    if (!file.type.startsWith('image/')) continue
    const dataUrl = await readDataUrl(file)
    const tempId = `${Date.now()}-${Math.random()}`
    const item: DraftImage = { tempId, dataUrl, uploading: true }
    draftImages.value.push(item)
    try {
      const result = await fileApi.upload(file)
      const found = draftImages.value.find(i => i.tempId === tempId)
      if (found) {
        found.url = result.url
        found.filename = result.filename
        found.size = result.size
        found.uploading = false
      }
    } catch (err: unknown) {
      draftImages.value = draftImages.value.filter(i => i.tempId !== tempId)
      showToast('图片上传失败: ' + (err instanceof Error ? err.message : '未知错误'), 'error')
    }
  }
}

function removeImage(tempId: string) {
  draftImages.value = draftImages.value.filter(i => i.tempId !== tempId)
}

async function submit() {
  if (submitting.value) return
  const txt = text.value.trim()
  if (!txt && draftImages.value.length === 0 && draftLinks.value.length === 0) return
  if (draftImages.value.some(i => i.uploading)) {
    showToast('图片上传中，请稍候', 'error')
    return
  }
  submitting.value = true
  try {
    const payload: CreateTaskRequest = {
      text: txt || '(无题)',
      taskDate: taskDate.value,
      isSports: isSports.value,
      sportType: isSports.value ? sportType.value : undefined,
      calories: calories.value,
      duration: duration.value,
      priority: priority.value,
      remindAt: reminderEnabled.value && remindAt.value ? remindAt.value : undefined,
      reminderEnabled: reminderEnabled.value && !!remindAt.value,
      images: draftImages.value.filter(i => i.url).map(i => ({ url: i.url!, filename: i.filename, size: i.size })),
      links: draftLinks.value.map(url => ({ url })),
      tagIds: tagIds.value
    }
    await props.submitHandler(payload)
    text.value = ''
    draftImages.value = []
    draftLinks.value = []
    clearDraftStorage()
    showLinkPanel.value = false
    isSports.value = false
    sportType.value = undefined
    calories.value = undefined
    duration.value = undefined
    priority.value = 'medium'
    reminderEnabled.value = false
    remindAt.value = ''
    tagIds.value = []
  } catch (err: unknown) {
    showToast(err instanceof Error ? err.message : '添加失败', 'error')
  } finally {
    submitting.value = false
    await nextTick()
    inputRef.value?.focus()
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

onMounted(restoreDraft)

watch([
  text,
  taskDate,
  isSports,
  sportType,
  calories,
  duration,
  priority,
  reminderEnabled,
  remindAt,
  tagIds,
  draftLinks
], saveDraft, { deep: true })

defineExpose({ focus: () => inputRef.value?.focus(), submit })
</script>

<style scoped>
.task-compose {
  border-color: var(--border-h) !important;
}

.compose-input-group {
  display: flex;
  overflow: hidden;
  background: var(--surface);
  border: 1px solid var(--border-h);
  border-radius: var(--radius-md);
}

.compose-input-group:focus-within {
  border-color: var(--accent);
  box-shadow: 0 0 0 3px var(--accent-glow);
}

.compose-input {
  flex: 1;
  min-width: 0;
  padding: 12px 14px;
  color: var(--ink);
  background: transparent;
  border: 0;
  outline: 0;
}

.compose-submit-btn {
  width: 44px;
  color: #fff;
  background: var(--accent);
  border: 0;
}

.compose-tools {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
}

.tool-field {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  margin: 0;
  color: var(--ink-2);
}

.tool-field.compact input {
  width: 86px;
}

.priority-field select {
  width: 74px;
}

.sport-type-field select {
  width: 108px;
}

.reminder-input {
  max-width: 215px;
}

.link-panel {
  padding: 12px;
  background: var(--surface-2);
  border: 1px solid var(--border);
  border-radius: var(--radius-md);
}

.draft-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 8px 10px;
  color: var(--ink-2);
  background: var(--accent-soft);
  border: 1px solid var(--accent-glow);
  border-radius: var(--radius-sm);
  font-size: 12px;
}

.link-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  max-width: 220px;
  color: var(--ink-2);
  background: var(--bg2);
  font-weight: 500;
}

.link-chip .btn-close {
  width: 8px;
  height: 8px;
  padding: 0;
}

.image-preview {
  position: relative;
  width: 72px;
  height: 72px;
}

.image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border: 1px solid var(--border);
  border-radius: var(--radius-md);
}

.image-remove {
  position: absolute;
  top: -6px;
  right: -6px;
  padding: 5px;
  background-color: var(--surface);
  border: 1px solid var(--border);
  border-radius: 999px;
}

@media (max-width: 640px) {
  .task-compose {
    margin-bottom: 12px !important;
  }

  .task-compose .card-body {
    padding: 12px !important;
  }

  .compose-input-group {
    margin-bottom: 10px !important;
  }

  .compose-input {
    padding: 11px 12px;
    font-size: 16px;
  }

  .compose-submit-btn {
    width: 42px;
    flex: 0 0 42px;
  }

  .compose-tools {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 8px;
  }

  .compose-tools > *,
  .tool-field,
  .tool-field.compact input,
  .reminder-input {
    width: 100% !important;
    max-width: none;
  }

  .tool-field {
    min-width: 0;
  }

  .tool-field i {
    flex: 0 0 auto;
  }

  .form-check {
    display: flex;
    align-items: center;
    min-height: 32px;
    padding-left: 2.5em;
  }

  .link-panel {
    padding: 10px;
  }

  .link-chip {
    max-width: 100%;
  }
}

@media (max-width: 390px) {
  .compose-tools {
    grid-template-columns: 1fr;
  }
}
</style>
