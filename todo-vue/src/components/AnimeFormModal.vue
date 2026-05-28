<template>
  <!-- Bootstrap Modal -->
  <div class="modal fade" :id="modalId" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content border-0 shadow">
        <div class="modal-header border-0 pb-0">
          <h5 class="modal-title fw-bold">
            <i class="bi bi-stars me-2 text-warning"></i>
            {{ editing ? '编辑番剧' : '添加番剧' }}
          </h5>
          <button type="button" class="btn-close" data-bs-dismiss="modal" />
        </div>

        <div class="modal-body pt-3">
          <!-- 错误提示 -->
          <div v-if="error" class="alert alert-danger py-2 mb-3" style="font-size:13px;">
            <i class="bi bi-exclamation-circle me-1"></i>{{ error }}
          </div>

          <form novalidate @submit.prevent="submit">
            <!-- 名称 -->
            <div class="mb-3">
              <label class="form-label fw-medium" style="font-size:13px;">番剧名称 *</label>
              <input v-model.trim="form.name" type="text" class="form-control form-control-sm"
                     placeholder="请输入番剧名称" />
            </div>

            <!-- 封面图片 -->
            <div class="mb-3">
              <label class="form-label fw-medium" style="font-size:13px;">封面图片</label>
              <div class="d-flex gap-2 align-items-start">
                <div class="flex-fill">
                  <input v-model="form.coverUrl" type="text" class="form-control form-control-sm"
                         placeholder="图片 URL 或上传图片" />
                </div>
                <button type="button" class="btn btn-outline-dark btn-sm flex-shrink-0"
                        @click="coverFileRef?.click()">
                  <i class="bi bi-upload"></i>
                </button>
                <input ref="coverFileRef" type="file" accept="image/*" class="d-none"
                       @change="onCoverUpload" />
              </div>
              <!-- 封面预览 -->
              <div v-if="form.coverUrl" class="mt-2">
                <OssImage :src="coverPreviewUrl || form.coverUrl" img-class="rounded-2 border"
                     style="height:80px;object-fit:cover;" alt="封面预览" />
              </div>
              <div v-if="uploading" class="mt-1 text-muted" style="font-size:12px;">
                <span class="spinner-border spinner-border-sm me-1"></span>上传中...
              </div>
            </div>

            <!-- 网页链接 -->
            <div class="mb-3">
              <label class="form-label fw-medium" style="font-size:13px;">网页链接</label>
              <input v-model.trim="form.siteUrl" type="url" class="form-control form-control-sm"
                     placeholder="https://..." />
            </div>

            <!-- 播出星期 -->
            <div class="mb-3">
              <label class="form-label fw-medium" style="font-size:13px;">播出星期 *</label>
              <div class="d-flex gap-2 flex-wrap">
                <button
                    v-for="d in weekdays" :key="d.value" type="button"
                    class="btn btn-sm"
                    :class="form.weekday === d.value ? 'btn-dark' : 'btn-outline-dark'"
                    @click="form.weekday = d.value"
                >{{ d.label }}</button>
              </div>
            </div>

            <!-- 进度 -->
            <div class="mb-3">
              <label class="form-label fw-medium" style="font-size:13px;">观看进度</label>
              <div class="d-flex align-items-center gap-2">
                <span class="text-muted" style="font-size:13px;">第</span>
                <input v-model.number="form.currentEp" type="number" min="0"
                       class="form-control form-control-sm text-center" style="width:72px;" />
                <span class="text-muted" style="font-size:13px;">话 / 共</span>
                <input v-model.number="form.totalEp" type="number" min="0"
                       class="form-control form-control-sm text-center" style="width:72px;"
                       placeholder="?" />
                <span class="text-muted" style="font-size:13px;">话</span>
              </div>
            </div>

            <!-- 状态 -->
            <div class="mb-3">
              <label class="form-label fw-medium" style="font-size:13px;">状态</label>
              <div class="d-flex gap-2 flex-wrap">
                <button
                    v-for="s in statuses" :key="s.value" type="button"
                    class="btn btn-sm"
                    :class="form.status === s.value ? s.activeClass : 'btn-outline-secondary'"
                    @click="form.status = s.value as AnimeStatus"
                >
                  <i :class="s.icon" class="me-1"></i>{{ s.label }}
                </button>
              </div>
            </div>

            <!-- 备注 -->
            <div class="mb-3">
              <label class="form-label fw-medium" style="font-size:13px;">备注</label>
              <input v-model.trim="form.remark" type="text" class="form-control form-control-sm"
                     placeholder="可选" />
            </div>
          </form>
        </div>

        <div class="modal-footer border-0 pt-0">
          <button type="button" class="btn btn-outline-secondary btn-sm"
                  data-bs-dismiss="modal">取消</button>
          <button type="button" class="btn btn-primary btn-sm px-4"
                  :disabled="saving || uploading" @click="submit">
            <span v-if="saving" class="spinner-border spinner-border-sm me-1"></span>
            <i v-else class="bi bi-check-lg me-1"></i>
            {{ editing ? '保存' : '添加' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch, onUnmounted } from 'vue'
import { fileApi } from '@/api/file'
import { animeApi } from '@/api/anime'
import OssImage from './OssImage.vue'
import { useToast } from './useToast'
import type { Anime, AnimeSaveRequest, AnimeStatus } from '@/types'

const props = defineProps<{
  modalId: string
  editTarget?: Anime | null
}>()

const emit = defineEmits<{
  saved: [data: AnimeSaveRequest, id?: number]
}>()

const { show: showToast } = useToast()
const coverFileRef = ref<HTMLInputElement>()
const uploading    = ref(false)
const saving       = ref(false)
const error        = ref('')
const editing      = ref(false)
const coverPreviewUrl = ref('')

const weekdays = [
  { value: 1, label: '周一' }, { value: 2, label: '周二' },
  { value: 3, label: '周三' }, { value: 4, label: '周四' },
  { value: 5, label: '周五' }, { value: 6, label: '周六' },
  { value: 7, label: '周日' }
]

const statuses = [
  { value: 'watching',   label: '在看',   icon: 'bi bi-play-circle',    activeClass: 'btn-success' },
  { value: 'completed',  label: '看完',   icon: 'bi bi-check-circle',   activeClass: 'btn-dark' },
]

const defaultForm = () => ({
  name: '', coverUrl: '', siteUrl: '',
  weekday: 1, currentEp: 0, totalEp: undefined,
  status: 'watching' as AnimeStatus, remark: '',
  bgmSubjectId: undefined
})

const form = reactive<AnimeSaveRequest>(defaultForm())

// 编辑时填充表单
watch(() => props.editTarget, (anime) => {
  if (anime) {
    editing.value = true
    Object.assign(form, {
      name: anime.name, coverUrl: anime.coverUrl ?? '',
      siteUrl: anime.siteUrl ?? '', weekday: anime.weekday,
      currentEp: anime.currentEp, totalEp: anime.totalEp,
      status: anime.status, remark: anime.remark ?? '',
      bgmSubjectId: anime.bgmSubjectId
    })
  } else {
    editing.value = false
    Object.assign(form, defaultForm())
  }
  clearCoverPreview()
  error.value = ''
})

// 封面上传
async function onCoverUpload(e: Event) {
  const file = (e.target as HTMLInputElement).files?.[0]
  if (!file) return
  uploading.value = true
  setCoverPreview(URL.createObjectURL(file))
  try {
    const result = await fileApi.upload(file)
    form.coverUrl = result.url
  } catch (err: unknown) {
    showToast('封面上传失败', 'error')
  } finally {
    uploading.value = false;
    (e.target as HTMLInputElement).value = ''
  }
}

function validate(): string {
  if (!form.name) return '请填写番剧名称'
  if (!form.weekday) return '请选择播出星期'
  if (form.currentEp != null && form.totalEp != null && form.totalEp > 0 && form.currentEp > form.totalEp)
    return `当前进度（${form.currentEp}话）不能超过总集数（${form.totalEp}话）`
  return ''
}

async function submit() {
  error.value = validate()
  if (error.value) return
  saving.value = true
  try {
    emit('saved', { ...form }, props.editTarget?.id)
  } finally {
    saving.value = false
  }
}

function reset() {
  Object.assign(form, defaultForm())
  editing.value = false
  clearCoverPreview()
  error.value = ''
}

function setCoverPreview(url: string) {
  clearCoverPreview()
  coverPreviewUrl.value = url
}

function clearCoverPreview() {
  if (coverPreviewUrl.value) URL.revokeObjectURL(coverPreviewUrl.value)
  coverPreviewUrl.value = ''
}

defineExpose({ reset })
onUnmounted(clearCoverPreview)
</script>

<style scoped>
</style>
