<template>
  <div class="card glass-strong mb-4" style="border-radius:var(--radius-lg);overflow:hidden;border-color:var(--border-h) !important;">
    <div class="card-body p-4">
      <!-- 装饰顶部线 -->
      <div class="compose-accent-line"></div>

      <h6 class="card-subtitle font-mono mb-3" style="font-size:9px;letter-spacing:.15em;text-transform:uppercase;color:var(--ink-3);">
        <i class="bi bi-plus-circle me-1" style="color:var(--accent);"></i>添加新任务
      </h6>

      <!-- 主输入行 -->
      <div class="compose-input-group mb-3">
        <input
          ref="inputRef"
          v-model="text"
          type="text"
          class="compose-input"
          placeholder="今天打算完成什么？"
          autocomplete="off"
          @keydown.enter="submit"
        />
        <button
          class="compose-submit-btn"
          :disabled="submitting"
          @click="submit"
        >
          <span v-if="submitting" class="spinner-border spinner-border-sm"></span>
          <template v-else>
            <i class="bi bi-arrow-up"></i>
          </template>
        </button>
      </div>

      <!-- 日期选择 -->
      <div class="d-flex align-items-center gap-2 mt-2 mb-1">
        <label class="text-muted" style="font-size:12px;white-space:nowrap;">
          <i class="bi bi-calendar3 me-1"></i>任务日期
        </label>
        <input
          v-model="taskDate"
          type="date"
          class="form-control form-control-sm"
          style="max-width:160px;"
        />
        <button
          v-if="taskDate"
          type="button"
          class="btn btn-sm btn-outline-secondary"
          @click="taskDate = todayStr"
        >今天</button>
      </div>

      <!-- 耗时 + 运动选项（所有任务都可设置耗时） -->
      <div class="d-flex align-items-center gap-3 mt-2 mb-1 flex-wrap">
        <!-- 耗时计时（所有任务） -->
        <div class="d-flex align-items-center gap-2">
          <i class="bi bi-clock text-muted" style="font-size:13px;"></i>
          <input v-model.number="duration" type="number" min="0"
                 class="form-control form-control-sm text-center"
                 style="width:72px;font-size:12px;" placeholder="分钟" />
          <span style="font-size:12px;" class="text-muted">分钟</span>
          <span v-if="duration" class="text-muted" style="font-size:12px;">
            ≈ {{ iceCreamPreview }} 🍦
          </span>
        </div>
        <!-- Sports 标记 + 卡路里 -->
        <div class="d-flex align-items-center gap-2">
          <button type="button"
                  class="btn btn-sm"
                  :class="isSports ? 'btn-danger' : 'btn-outline-secondary'"
                  @click="isSports = !isSports">
            <i class="bi bi-fire me-1"></i>运动
          </button>
          <template v-if="isSports">
            <input v-model.number="calories" type="number" min="0"
                   class="form-control form-control-sm text-center"
                   style="width:72px;font-size:12px;" placeholder="千卡" />
            <span style="font-size:12px;" class="text-muted">千卡</span>
          </template>
        </div>
      </div>

      <!-- 附件工具栏 -->
      <div class="d-flex align-items-center gap-2 flex-wrap">
        <button
          class="btn btn-sm"
          :class="draftImages.length ? 'btn-dark' : 'btn-outline-dark'"
          @click="fileInputRef?.click()"
        >
          <i class="bi bi-image me-1"></i>图片
          <span v-if="draftImages.length" class="badge bg-white text-dark ms-1 rounded-pill">{{ draftImages.length }}</span>
        </button>

        <button
          class="btn btn-sm"
          :class="draftLinks.length ? 'btn-dark' : 'btn-outline-dark'"
          @click="showLinkPanel = !showLinkPanel"
        >
          <i class="bi bi-link-45deg me-1"></i>链接
          <span v-if="draftLinks.length" class="badge bg-white text-dark ms-1 rounded-pill">{{ draftLinks.length }}</span>
        </button>

        <input ref="fileInputRef" type="file" accept="image/*" multiple class="d-none" @change="onFileChange" />

        <span v-if="attachSummary" class="text-muted ms-1" style="font-size:12px;">
          <i class="bi bi-paperclip me-1"></i>{{ attachSummary }}
        </span>
      </div>

      <!-- 链接输入面板 -->
      <Transition name="slide-down">
        <div v-if="showLinkPanel" class="mt-3 p-3 rounded-2" style="background:rgba(255,255,255,.03);border:1px solid var(--border);">
          <div class="input-group input-group-sm mb-2">
            <span class="input-group-text"><i class="bi bi-link text-muted"></i></span>
            <input
              v-model="linkUrl"
              type="url"
              class="form-control"
              placeholder="https://example.com"
              @keydown.enter.prevent="addLink"
            />
            <button class="btn btn-sm btn-primary" @click="addLink">
              <i class="bi bi-plus"></i> 添加
            </button>
          </div>
          <div v-if="draftLinks.length" class="d-flex flex-wrap gap-2 mt-2">
            <span
              v-for="(url, i) in draftLinks"
              :key="i"
              class="badge d-flex align-items-center gap-1 px-2 py-1"
              style="background:rgba(255,255,255,.06);color:var(--ink-2);font-size:11px;font-weight:400;max-width:200px;"
            >
              <i class="bi bi-link-45deg flex-shrink-0"></i>
              <span class="text-truncate">{{ shortenUrl(url) }}</span>
              <button
                type="button"
                class="btn-close ms-1"
                style="font-size:8px;filter:invert(1) opacity(.4);"
                @click="draftLinks.splice(i, 1)"
              ></button>
            </span>
          </div>
        </div>
      </Transition>

      <!-- 标签 -->
      <div class="mt-2">
        <TagSelector v-model="tagIds" />
      </div>

      <!-- 图片预览 -->
      <div v-if="draftImages.length" class="d-flex flex-wrap gap-2 mt-3">
        <div
          v-for="img in draftImages"
          :key="img.tempId"
          class="position-relative"
          style="width:80px;height:80px;"
        >
          <img
            :src="img.dataUrl"
            class="w-100 h-100 rounded-2 object-fit-cover border"
            :style="img.uploading ? 'opacity:.5' : ''"
            alt=""
          />
          <div v-if="img.uploading" class="position-absolute top-50 start-50 translate-middle">
            <div class="spinner-border spinner-border-sm text-dark" role="status"></div>
          </div>
          <button
            v-else
            type="button"
            class="btn-close position-absolute top-0 end-0 bg-dark rounded-circle p-1"
            style="font-size:8px;transform:translate(40%,-40%);"
            @click="removeImage(img.tempId)"
          ></button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { fileApi } from '@/api/file'
import { useToast } from './useToast'
import TagSelector from './TagSelector.vue'
import type { DraftImage } from '@/types'

const emit = defineEmits<{
  submit: [payload: {
    text: string
    taskDate: string
    isSports: boolean
    calories?: number
    duration?: number
    images: { url: string; filename?: string; size?: number }[]
    links: { url: string }[]
    tagIds: number[]
  }]
}>()

const { show: showToast } = useToast()

const text      = ref('')
const todayStr  = new Date().toISOString().slice(0, 10)
const taskDate  = ref(todayStr)
const isSports  = ref(false)
const calories  = ref<number | undefined>(undefined)
const duration  = ref<number | undefined>(undefined)
const tagIds    = ref<number[]>([])

// 实时换算：45分钟 = 1个冰淇淋（向上取整）
const MINUTES_PER_ICECREAM = 45
const iceCreamPreview = computed(() =>
  duration.value ? Math.ceil(duration.value / MINUTES_PER_ICECREAM) : 0
)
const submitting = ref(false)
const showLinkPanel = ref(false)
const linkUrl = ref('')
const draftImages = ref<DraftImage[]>([])
const draftLinks = ref<string[]>([])
const inputRef = ref<HTMLInputElement>()
const fileInputRef = ref<HTMLInputElement>()

const attachSummary = computed(() => {
  const parts: string[] = []
  if (draftImages.value.length) parts.push(`${draftImages.value.length} 张图片`)
  if (draftLinks.value.length) parts.push(`${draftLinks.value.length} 个链接`)
  return parts.join('、')
})

function shortenUrl(url: string) {
  try {
    const u = new URL(url)
    return u.hostname.replace(/^www\./, '') + (u.pathname !== '/' ? u.pathname : '')
  } catch { return url }
}

function addLink() {
  let url = linkUrl.value.trim()
  if (!url) return
  if (!/^https?:\/\//i.test(url)) url = 'https://' + url
  try { new URL(url) } catch { return }
  draftLinks.value.push(url)
  linkUrl.value = ''
}

async function onFileChange(e: Event) {
  const files = Array.from((e.target as HTMLInputElement).files ?? [])
  ;(e.target as HTMLInputElement).value = ''
  for (const file of files) {
    if (!file.type.startsWith('image/')) continue
    const dataUrl = await readDataUrl(file)
    const tempId = `${Date.now()}-${Math.random()}`
    const item: DraftImage = { tempId, dataUrl, uploading: true }
    draftImages.value.push(item)
    try {
      const result = await fileApi.upload(file)
      const found = draftImages.value.find(i => i.tempId === tempId)
      if (found) { found.url = result.url; found.filename = result.filename; found.size = result.size; found.uploading = false }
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
  const txt = text.value.trim()
  if (!txt && draftImages.value.length === 0 && draftLinks.value.length === 0) return
  if (draftImages.value.some(i => i.uploading)) { showToast('图片上传中，请稍候', 'error'); return }
  submitting.value = true
  try {
    emit('submit', {
      text: txt || '(无题)',
      taskDate: taskDate.value,
      isSports: isSports.value,
      calories: calories.value,
      duration: duration.value,
      images: draftImages.value.filter(i => i.url).map(i => ({ url: i.url!, filename: i.filename, size: i.size })),
      links: draftLinks.value.map(url => ({ url })),
      tagIds: tagIds.value
    })
    text.value = ''; draftImages.value = []; draftLinks.value = []; showLinkPanel.value = false
    isSports.value = false; calories.value = undefined; duration.value = undefined
    tagIds.value = []
    inputRef.value?.focus()
  } finally {
    submitting.value = false
  }
}

function readDataUrl(file: File): Promise<string> {
  return new Promise((resolve, reject) => {
    const r = new FileReader(); r.onload = () => resolve(r.result as string); r.onerror = reject; r.readAsDataURL(file)
  })
}

defineExpose({ focus: () => inputRef.value?.focus() })
</script>

<style scoped>
/* ── Accent top line ────────────────────── */
.compose-accent-line {
  position: absolute;
  top: 0;
  left: 15%;
  right: 15%;
  height: 1px;
  background: linear-gradient(90deg, transparent, var(--accent), transparent);
  opacity: 0.3;
}

/* ── Input group ────────────────────────── */
.compose-input-group {
  display: flex;
  align-items: stretch;
  gap: 0;
  border-radius: var(--radius-md, 10px);
  overflow: hidden;
  border: 1px solid var(--border-h);
  background: var(--surface);
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}
.compose-input-group:focus-within {
  border-color: var(--accent);
  box-shadow: 0 0 0 3px var(--accent-glow);
}

.compose-input {
  flex: 1;
  border: none;
  outline: none;
  padding: 14px 16px;
  font-size: 15px;
  font-family: var(--font-ui);
  color: var(--ink);
  background: transparent;
  letter-spacing: 0.01em;
}
.compose-input::placeholder {
  color: var(--ink-3);
  font-family: var(--font-mono);
  font-size: 13px;
  letter-spacing: 0.02em;
}

.compose-submit-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 46px;
  border: none;
  background: var(--accent);
  color: #fff;
  cursor: pointer;
  font-size: 16px;
  transition: background 0.2s ease, transform 0.1s ease;
  flex-shrink: 0;
}
.compose-submit-btn:hover:not(:disabled) {
  background: var(--accent-d);
}
.compose-submit-btn:active:not(:disabled) {
  transform: scale(0.95);
}
.compose-submit-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.slide-down-enter-active, .slide-down-leave-active { transition: all 0.2s ease; }
.slide-down-enter-from, .slide-down-leave-to { opacity: 0; transform: translateY(-8px); }
</style>
