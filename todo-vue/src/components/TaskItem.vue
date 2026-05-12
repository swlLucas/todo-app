<template>
  <div class="task-item card border-0 shadow-sm mb-2" :class="{ 'task-done': task.done }">
    <div class="card-body py-3 px-4">

      <!-- 主体行：序号 + 勾选 + 文字 + 操作 -->
      <div class="d-flex align-items-start gap-3">

        <!-- 多选模式下的选择框 -->
        <div v-if="selectMode" class="form-check flex-shrink-0 mt-1" @click.stop>
          <input type="checkbox" class="form-check-input"
                 style="width:18px;height:18px;cursor:pointer;"
                 :checked="selected"
                 @change="$emit('select-toggle', task.id)" />
        </div>

        <span class="text-muted font-mono flex-shrink-0 mt-1" style="font-size:12px;min-width:28px;">
          {{ String(index + 1).padStart(2, '0') }}
        </span>

        <div class="form-check flex-shrink-0 mt-1">
          <input type="checkbox" class="form-check-input"
                 style="width:18px;height:18px;cursor:pointer;"
                 :checked="task.done" :disabled="editing || props.readonly"
                 @change="!props.readonly && $emit('toggle', task.id)" />
        </div>

        <div class="flex-fill min-w-0">
          <!-- 正常显示模式 -->
          <template v-if="!editing">
            <div class="task-main-row d-flex align-items-start justify-content-between gap-2">
              <span class="task-text fw-medium" :class="task.done ? 'text-muted' : ''"
                    :style="task.animeId ? '' : 'cursor:text'"
                    @dblclick="task.animeId ? undefined : startEdit()">
                {{ task.text }}
              </span>
              <div class="task-meta-row d-flex align-items-center gap-2 flex-wrap justify-content-end">
                <!-- 耗时：所有任务都显示 -->
                <span v-if="task.duration"
                      class="d-flex align-items-center gap-1"
                      style="font-size:12px;"
                      :title="`耗时 ${task.duration} 分钟 ≈ ${task.iceCream} 个冰淇淋`">
                  <i class="bi bi-clock text-muted" style="font-size:11px;"></i>
                  <span class="text-muted">{{ task.duration }}min</span>
                  <span class="text-muted mx-1">·</span>
                  <span v-for="n in Math.min(task.iceCream ?? 0, 5)" :key="n">🍦</span>
                  <span v-if="(task.iceCream ?? 0) > 5" class="text-muted fw-semibold">×{{ task.iceCream }}</span>
                </span>
                <!-- 运动/卡路里标签 -->
                <span v-if="task.isSports"
                      class="badge d-flex align-items-center gap-1"
                      style="background:#dc3545;font-size:10px;">
                  <i class="bi bi-fire"></i>
                  <span v-if="task.calories">{{ task.calories }} 千卡</span>
                  <span v-else>运动</span>
                </span>
                <span class="text-muted font-mono d-none d-md-inline" style="font-size:11px;">
                  {{ formatTime(task.createdAt) }}
                </span>
                <template v-if="!props.readonly">
                  <button v-if="!task.animeId"
                          class="btn btn-sm btn-outline-dark border-0 p-1" title="编辑任务"
                          @click="startEdit">
                    <i class="bi bi-pencil" style="font-size:13px;"></i>
                  </button>
                  <button class="btn btn-sm btn-outline-secondary border-0 p-1" title="复制任务"
                          @click="$emit('copy', task.id)">
                    <i class="bi bi-files" style="font-size:13px;"></i>
                  </button>
                  <button class="btn btn-sm btn-outline-danger border-0 p-1" title="删除任务"
                          @click="$emit('delete', task.id)">
                    <i class="bi bi-trash3" style="font-size:13px;"></i>
                  </button>
                </template>
              </div>
            </div>

            <!-- 附件 -->
            <div v-if="task.images.length || task.links.length"
                 class="mt-2 d-flex flex-wrap gap-2">
              <OssImage
                v-for="img in task.images" :key="img.id"
                :src="img.url" :alt="img.filename ?? '附件'"
                img-class="rounded-2 border object-fit-cover"
                img-style="width:72px;height:72px;cursor:pointer;transition:transform .15s;"
                @click="$emit('lightbox', $event)"
              />
              <a v-for="link in task.links" :key="link.id"
                 :href="link.url" target="_blank" rel="noopener noreferrer"
                 class="badge d-flex align-items-center gap-1 px-2 py-1 text-decoration-none"
                 style="background:rgba(255,255,255,.06);color:var(--ink-2);font-size:11px;font-weight:400;max-width:200px;align-self:flex-start;border:1px solid var(--border);">
                <i class="bi bi-box-arrow-up-right flex-shrink-0" style="font-size:10px;"></i>
                <span class="text-truncate">{{ shorten(link.url) }}</span>
              </a>
            </div>

            <!-- 标签 chip 行 -->
            <div v-if="task.tags && task.tags.length" class="mt-2 d-flex flex-wrap gap-1">
              <TagChip v-for="t in task.tags" :key="t.id"
                       :name="t.name" :color="t.color"
                       clickable
                       @click="$emit('tag-click', t.id)" />
            </div>

            <!-- 子任务 -->
            <SubTaskList v-if="!editing" :task-id="task.id" :readonly="props.readonly" />
          </template>

          <!-- 编辑模式 -->
          <template v-else>
            <div class="edit-box p-3 rounded-2" style="background:rgba(255,255,255,.03);border:1px solid var(--border);">
              <div class="mb-3">
                <label class="form-label text-muted mb-1"
                       style="font-size:11px;text-transform:uppercase;letter-spacing:.08em;">任务内容</label>
                <textarea ref="editInputRef" v-model="editText"
                          class="form-control form-control-sm" rows="2" style="resize:none;"
                          @keydown.enter.ctrl="saveEdit" @keydown.esc="cancelEdit"></textarea>
                <div class="text-muted mt-1" style="font-size:11px;">
                  <i class="bi bi-info-circle me-1"></i>Ctrl+Enter 保存，Esc 取消
                </div>
              </div>

              <!-- 耗时 + 运动选项 -->
              <div class="mb-3 d-flex align-items-center gap-3 flex-wrap">
                <!-- 耗时计时（所有任务） -->
                <div class="d-flex align-items-center gap-2">
                  <i class="bi bi-clock text-muted" style="font-size:13px;"></i>
                  <input v-model.number="editDuration" type="number" min="0"
                         class="form-control form-control-sm text-center"
                         style="width:72px;font-size:12px;" placeholder="分钟" />
                  <span class="text-muted" style="font-size:12px;">分钟</span>
                  <span v-if="editDuration" class="text-muted" style="font-size:12px;">
                    ≈ {{ Math.ceil(editDuration / 45) }} 🍦
                  </span>
                </div>
                <!-- Sports 标记 + 卡路里 -->
                <div class="d-flex align-items-center gap-2">
                  <button type="button"
                          class="btn btn-sm"
                          :class="editIsSports ? 'btn-danger' : 'btn-outline-secondary'"
                          @click="editIsSports = !editIsSports">
                    <i class="bi bi-fire me-1"></i>运动
                  </button>
                  <template v-if="editIsSports">
                    <input v-model.number="editCalories" type="number" min="0"
                           class="form-control form-control-sm text-center"
                           style="width:72px;font-size:12px;" placeholder="千卡" />
                    <span class="text-muted" style="font-size:12px;">千卡</span>
                  </template>
                </div>
              </div>

              <div class="mb-3">
                <label class="form-label text-muted mb-1"
                       style="font-size:11px;text-transform:uppercase;letter-spacing:.08em;">
                  <i class="bi bi-image me-1"></i>图片
                </label>
                <div class="d-flex flex-wrap gap-2 mb-2">
                  <div v-for="img in editImages" :key="img.id ?? img.tempId"
                       class="position-relative" style="width:72px;height:72px;">
                    <OssImage v-if="img.url && !img.dataUrl" :src="img.url"
                              img-class="w-100 h-100 rounded-2 border object-fit-cover" />
                    <img v-else :src="img.dataUrl ?? img.url"
                         class="w-100 h-100 rounded-2 border object-fit-cover"
                         :style="img.uploading ? 'opacity:.5' : ''" alt="" />
                    <div v-if="img.uploading"
                         class="position-absolute top-50 start-50 translate-middle">
                      <div class="spinner-border spinner-border-sm text-dark"></div>
                    </div>
                    <button v-else type="button"
                            class="btn-close position-absolute top-0 end-0 bg-dark rounded-circle p-1"
                            style="font-size:8px;transform:translate(40%,-40%);"
                            @click="removeEditImage(img.id ?? img.tempId ?? '')"></button>
                  </div>
                  <button type="button"
                          class="btn btn-outline-dark btn-sm d-flex align-items-center justify-content-center rounded-2"
                          style="width:72px;height:72px;border-style:dashed !important;"
                          @click="editFileRef?.click()">
                    <i class="bi bi-plus-lg"></i>
                  </button>
                </div>
                <input ref="editFileRef" type="file" accept="image/*" multiple class="d-none"
                       @change="onEditFileChange" />
              </div>

              <div class="mb-3">
                <label class="form-label text-muted mb-1"
                       style="font-size:11px;text-transform:uppercase;letter-spacing:.08em;">
                  <i class="bi bi-link-45deg me-1"></i>链接
                </label>
                <div class="d-flex flex-wrap gap-2 mb-2">
                  <span v-for="(link, i) in editLinks" :key="link.id ?? i"
                        class="badge d-flex align-items-center gap-1 px-2 py-1"
                        style="background:#e8e8e8;color:#333;font-size:11px;font-weight:400;max-width:220px;">
                    <i class="bi bi-link-45deg flex-shrink-0"></i>
                    <span class="text-truncate">{{ shorten(link.url) }}</span>
                    <button type="button" class="btn-close ms-1" style="font-size:8px;"
                            @click="editLinks.splice(i, 1)"></button>
                  </span>
                </div>
                <div class="input-group input-group-sm">
                  <span class="input-group-text bg-white">
                    <i class="bi bi-link text-muted"></i>
                  </span>
                  <input v-model="newLinkUrl" type="url" class="form-control"
                         placeholder="https://example.com"
                         @keydown.enter.prevent="addEditLink" />
                  <button class="btn btn-outline-dark btn-sm" type="button" @click="addEditLink">
                    添加
                  </button>
                </div>
              </div>

              <!-- 标签选择 -->
              <div class="mb-3">
                <label class="form-label text-muted mb-1"
                       style="font-size:11px;text-transform:uppercase;letter-spacing:.08em;">
                  <i class="bi bi-tags me-1"></i>标签
                </label>
                <div>
                  <TagSelector v-model="editTagIds" />
                </div>
              </div>

              <div class="d-flex gap-2 justify-content-end">
                <button class="btn btn-sm btn-outline-secondary" :disabled="saving"
                        @click="cancelEdit">
                  <i class="bi bi-x me-1"></i>取消
                </button>
                <button class="btn btn-sm btn-primary"
                        :disabled="saving || editImages.some(i => i.uploading)"
                        @click="saveEdit">
                  <span v-if="saving" class="spinner-border spinner-border-sm me-1"></span>
                  <i v-else class="bi bi-check-lg me-1"></i>保存
                </button>
              </div>
            </div>
          </template>
        </div>
      </div>

      <!-- ===== 关联番剧区块（完全独立于主体行，不受 flex 布局影响）===== -->
      <!-- ===== 番剧封面区块 ===== -->
      <div v-if="task.anime && !editing" class="anime-block mt-3">

        <!-- 封面大图 + 悬停信息叠加 -->
        <div class="anime-cover-wrap" @click="animeExpanded = !animeExpanded">

          <!-- 封面图 -->
          <img v-if="task.anime.coverUrl"
               :src="task.anime.coverUrl"
               :alt="task.anime.name"
               class="anime-cover-img" />
          <div v-else class="anime-cover-placeholder">
            <i class="bi bi-image" style="font-size:2rem;color:#666;"></i>
          </div>

          <!-- 底部渐变信息条（始终可见） -->
          <div class="anime-info-bar">
            <div class="anime-info-title">{{ task.anime.name }}</div>
            <div class="anime-info-sub">
              <span class="anime-ep-badge">
                第 {{ task.anime.currentEp }} / {{ task.anime.totalEp ?? '?' }} 话
              </span>
              <!-- 进度条 -->
              <div class="anime-progress-track">
                <div class="anime-progress-fill"
                     :style="{
                       width: progressPct(task.anime) + '%',
                       background: task.anime.status === 'completed' ? '#28c840' : '#ffc107'
                     }"></div>
              </div>
            </div>
          </div>

          <!-- 展开提示角标 -->
          <div class="anime-expand-hint">
            <i :class="animeExpanded ? 'bi bi-chevron-up' : 'bi bi-pencil-square'"></i>
          </div>

          <!-- 去看番按钮（悬停出现） -->
          <a v-if="task.anime.siteUrl"
             :href="task.anime.siteUrl"
             target="_blank" rel="noopener noreferrer"
             class="anime-play-btn"
             @click.stop>
            <i class="bi bi-play-fill me-1"></i>去看番
          </a>
        </div>

        <!-- 展开编辑区（折叠） -->
        <Transition name="anime-edit">
          <div v-if="animeExpanded" class="anime-edit-panel" @click.stop>

            <!-- 进度编辑 -->
            <div class="d-flex align-items-center gap-2 mb-2">
              <span class="edit-label"><i class="bi bi-collection-play me-1"></i>观看进度</span>
              <button class="btn btn-sm btn-outline-secondary py-0 px-2"
                      style="font-size:13px;line-height:1.8;"
                      :disabled="animeEp <= 0"
                      @click="animeEp = Math.max(0, animeEp - 1)">−</button>
              <input v-model.number="animeEp" type="number" min="0"
                     :max="task.anime.totalEp ?? 9999"
                     class="form-control form-control-sm text-center"
                     style="width:64px;font-size:13px;" />
              <span class="edit-label">/ {{ task.anime.totalEp ?? '?' }} 话</span>
              <button class="btn btn-sm btn-outline-warning py-0 px-2"
                      style="font-size:13px;line-height:1.8;"
                      :disabled="task.anime.totalEp != null && animeEp >= task.anime.totalEp"
                      @click="animeEp = animeEp + 1">+</button>
            </div>

            <!-- 链接编辑 -->
            <div class="d-flex align-items-center gap-2 mb-3">
              <span class="edit-label"><i class="bi bi-link-45deg me-1"></i>网页链接</span>
              <input v-model.trim="animeSiteUrl" type="url"
                     class="form-control form-control-sm flex-fill"
                     style="font-size:12px;" placeholder="https://..." />
              <a v-if="animeSiteUrl" :href="animeSiteUrl" target="_blank"
                 rel="noopener noreferrer"
                 class="btn btn-sm btn-outline-secondary py-0 px-2" @click.stop>
                <i class="bi bi-box-arrow-up-right" style="font-size:12px;"></i>
              </a>
            </div>

            <!-- 操作按钮 -->
            <div class="d-flex justify-content-end gap-2">
              <button class="btn btn-sm btn-outline-secondary py-1 px-3"
                      style="font-size:12px;" @click="resetAnimeEdit">
                <i class="bi bi-arrow-counterclockwise me-1"></i>重置
              </button>
              <button class="btn btn-sm btn-dark py-1 px-3"
                      style="font-size:12px;" :disabled="animeSaving"
                      @click="saveAnimeEdit">
                <span v-if="animeSaving" class="spinner-border spinner-border-sm me-1"
                      style="width:11px;height:11px;"></span>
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
import { ref, watch, nextTick } from 'vue'
import { fileApi } from '@/api/file'
import OssImage from './OssImage.vue'
import TagChip from './TagChip.vue'
import TagSelector from './TagSelector.vue'
import SubTaskList from './SubTaskList.vue'
import { useToast } from './useToast'
import { useTaskStore } from '@/stores/task'
import type { Task, AnimeInfo } from '@/types'

interface EditImage {
  id?: number; tempId?: string; url?: string; dataUrl?: string
  filename?: string; size?: number; uploading?: boolean
}
interface EditLink { id?: number; url: string; title?: string }

const props = defineProps<{
  task: Task
  index: number
  selectMode?: boolean
  selected?: boolean
  readonly?: boolean
}>()
const emit  = defineEmits<{
  toggle:   [id: number]
  delete:   [id: number]
  lightbox: [url: string]
  copy:     [id: number]
  'select-toggle': [id: number]
  'tag-click':     [tagId: number]
  update:   [id: number, payload: {
    text: string
    isSports: boolean
    calories?: number
    duration?: number
    images: { url: string; filename?: string; size?: number }[]
    links:  { url: string }[]
    tagIds: number[]
  }]
}>()

const { show: showToast } = useToast()
const taskStore = useTaskStore()

// -------- 任务编辑 --------
const editing      = ref(false)
const saving       = ref(false)
const editText     = ref('')
const editImages   = ref<EditImage[]>([])
const editLinks    = ref<EditLink[]>([])
const newLinkUrl   = ref('')
const editInputRef  = ref<HTMLTextAreaElement>()
const editFileRef   = ref<HTMLInputElement>()
const editIsSports  = ref(false)
const editCalories  = ref<number | undefined>(undefined)
const editDuration  = ref<number | undefined>(undefined)
const editTagIds    = ref<number[]>([])

function startEdit() {
  editText.value     = props.task.text
  editImages.value   = props.task.images.map(i => ({ id: i.id, url: i.url, filename: i.filename, size: i.size }))
  editLinks.value    = props.task.links.map(l => ({ id: l.id, url: l.url, title: l.title }))
  editIsSports.value = props.task.isSports ?? false
  editCalories.value = props.task.calories ?? undefined
  editDuration.value = props.task.duration ?? undefined
  editTagIds.value   = (props.task.tags ?? []).map(t => t.id)
  editing.value      = true
  nextTick(() => { editInputRef.value?.focus(); editInputRef.value?.select() })
}

function cancelEdit() {
  editing.value = false; newLinkUrl.value = ''
  editIsSports.value = false; editCalories.value = undefined; editDuration.value = undefined
  editTagIds.value = []
}

async function saveEdit() {
  if (!editText.value.trim() && editImages.value.length === 0) {
    showToast('任务内容不能为空', 'error'); return
  }
  if (editImages.value.some(i => i.uploading)) {
    showToast('图片上传中，请稍候', 'error'); return
  }
  saving.value = true
  try {
    emit('update', props.task.id, {
      text:     editText.value.trim() || '(无题)',
      isSports: editIsSports.value,
      calories: editCalories.value,
      duration: editDuration.value,
      images:   editImages.value.filter(i => i.url).map(i => ({ url: i.url!, filename: i.filename, size: i.size })),
      links:    editLinks.value.map(l => ({ url: l.url })),
      tagIds:   editTagIds.value
    })
    editing.value = false; newLinkUrl.value = ''
  } finally { saving.value = false }
}

function addEditLink() {
  let url = newLinkUrl.value.trim()
  if (!url) return
  if (!/^https?:\/\//i.test(url)) url = 'https://' + url
  try { new URL(url) } catch { showToast('链接格式不正确', 'error'); return }
  editLinks.value.push({ url }); newLinkUrl.value = ''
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
    const tempId  = `edit-${Date.now()}-${Math.random()}`
    editImages.value.push({ tempId, dataUrl, uploading: true })
    try {
      const result = await fileApi.upload(file)
      const found  = editImages.value.find(i => i.tempId === tempId)
      if (found) {
        found.url = result.url; found.filename = result.filename
        found.size = result.size; found.uploading = false
      }
    } catch (err: unknown) {
      editImages.value = editImages.value.filter(i => i.tempId !== tempId)
      showToast('图片上传失败: ' + (err instanceof Error ? err.message : '未知错误'), 'error')
    }
  }
}

function readDataUrl(file: File): Promise<string> {
  return new Promise((resolve, reject) => {
    const r = new FileReader()
    r.onload = () => resolve(r.result as string)
    r.onerror = reject
    r.readAsDataURL(file)
  })
}

// -------- 番剧内联编辑 --------
const animeExpanded = ref(false)
const animeEp       = ref(0)
const animeSiteUrl  = ref('')
const animeSaving   = ref(false)

watch(() => props.task.anime, (a) => {
  if (!animeExpanded.value) {
    animeEp.value      = a?.currentEp ?? 0
    animeSiteUrl.value = a?.siteUrl   ?? ''
  }
}, { immediate: true, deep: true })

function resetAnimeEdit() {
  animeEp.value      = props.task.anime?.currentEp ?? 0
  animeSiteUrl.value = props.task.anime?.siteUrl   ?? ''
}

async function saveAnimeEdit() {
  animeSaving.value = true
  try {
    await taskStore.updateLinkedAnime(props.task.id, {
      currentEp: animeEp.value,
      siteUrl:   animeSiteUrl.value || undefined
    })
    showToast('已同步到番剧')
    animeExpanded.value = false
  } catch (e: unknown) {
    showToast(e instanceof Error ? e.message : '同步失败', 'error')
  } finally { animeSaving.value = false }
}

// -------- 工具函数 --------
function progressPct(anime: AnimeInfo): number {
  if (!anime.totalEp || anime.totalEp === 0) return 0
  return Math.min(100, Math.round((anime.currentEp / anime.totalEp) * 100))
}

function statusLabel(s: string) {
  return ({ watching:'在看', plan:'想看', completed:'看完', dropped:'弃坑' } as Record<string,string>)[s] ?? ''
}

function statusBadgeClass(s: string) {
  return ({
    watching: 'bg-success', plan: 'bg-primary',
    completed: 'bg-secondary', dropped: 'bg-danger'
  } as Record<string,string>)[s] ?? 'bg-secondary'
}

function shorten(url: string) {
  try {
    const u = new URL(url)
    return u.hostname.replace(/^www\./, '') + (u.pathname !== '/' ? u.pathname : '')
  } catch { return url }
}

function formatTime(d: string) {
  return new Date(d).toLocaleTimeString('zh-CN', {
    hour: '2-digit', minute: '2-digit', hour12: false
  })
}
</script>

<style scoped>
.task-text {
  font-family: var(--font-ui);
  font-size: 14px;
  line-height: 1.6;
  word-break: break-word;
  letter-spacing: 0.01em;
}
.task-text:not(.text-muted) {
  color: var(--ink);
}
.font-mono  { font-family: var(--font-mono) !important; }
.edit-box   { animation: editOpen 0.2s ease; }
@keyframes editOpen {
  from { opacity: 0; transform: translateY(-6px); }
  to   { opacity: 1; transform: translateY(0); }
}

/* ── 番剧封面区块 ─────────────────────────────── */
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
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  transition: transform .5s cubic-bezier(.25,.46,.45,.94);
}
.anime-cover-wrap:hover .anime-cover-img { transform: scale(1.06); }
.anime-cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg2);
}
/* 底部渐变信息条 */
.anime-info-bar {
  position: absolute;
  bottom: 0; left: 0; right: 0;
  padding: 20px 14px 12px;
  background: linear-gradient(to top, rgba(0,0,0,.85) 0%, rgba(0,0,0,.4) 55%, transparent 100%);
  pointer-events: none;
}
.anime-info-title {
  color: #fff;
  font-weight: 700;
  font-size: 14px;
  line-height: 1.3;
  margin-bottom: 6px;
  text-shadow: 0 1px 4px rgba(0,0,0,.6);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.anime-info-sub { display: flex; align-items: center; gap: 10px; }
.anime-ep-badge {
  font-size: 10px;
  color: rgba(255,255,255,.9);
  background: rgba(255,255,255,.12);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  border-radius: 99px;
  padding: 2px 10px;
  white-space: nowrap;
  flex-shrink: 0;
  font-family: var(--font-mono);
}
.anime-progress-track {
  flex: 1;
  height: 3px;
  background: rgba(255,255,255,.2);
  border-radius: 99px;
  overflow: hidden;
}
.anime-progress-fill { height: 100%; border-radius: 99px; transition: width .4s ease; }
/* 展开提示角标 */
.anime-expand-hint {
  position: absolute;
  top: 8px; right: 8px;
  width: 28px; height: 28px;
  border-radius: 50%;
  background: rgba(0,0,0,.4);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(255,255,255,.8);
  font-size: 12px;
  opacity: 0;
  transition: all .2s ease;
}
.anime-cover-wrap:hover .anime-expand-hint { opacity: 1; background: rgba(0,0,0,.6); }
/* 去看番按钮 */
.anime-play-btn {
  position: absolute;
  bottom: 14px; right: 14px;
  padding: 5px 14px;
  border-radius: 99px;
  background: rgba(255,193,7,.92);
  color: #000;
  font-size: 11px;
  font-weight: 600;
  text-decoration: none;
  opacity: 0;
  transform: translateY(6px);
  transition: opacity .25s ease, transform .25s ease;
  pointer-events: none;
  backdrop-filter: blur(4px);
}
.anime-cover-wrap:hover .anime-play-btn {
  opacity: 1;
  transform: translateY(0);
  pointer-events: auto;
}
/* 展开编辑面板 */
.anime-edit-panel {
  padding: 14px;
  background: var(--surface-2);
  border-top: 1px solid var(--border);
}
.edit-label {
  font-size: 11px;
  color: var(--ink-2);
  white-space: nowrap;
  flex-shrink: 0;
  font-family: var(--font-mono);
}
/* 展开动画 */
.anime-edit-enter-active, .anime-edit-leave-active {
  transition: all .22s ease;
  overflow: hidden;
}
.anime-edit-enter-from, .anime-edit-leave-to { opacity: 0; max-height: 0; }
.anime-edit-enter-to, .anime-edit-leave-from { opacity: 1; max-height: 200px; }

/* ── 移动端适配 ────────────────────────────── */
@media (max-width: 640px) {
  .task-item .card-body { padding: 10px 12px !important; }
  .task-main-row { flex-direction: column; gap: 6px; }
  .task-meta-row { width: 100%; justify-content: flex-start; gap: 6px; }
  .task-text { font-size: 13px; }
  .task-meta-row .badge { font-size: 9px !important; padding: 2px 6px !important; }
  .task-meta-row button { padding: 2px 4px !important; }
  .task-meta-row button i { font-size: 11px !important; }
  .anime-cover-wrap { aspect-ratio: 16 / 9; }
}
</style>
