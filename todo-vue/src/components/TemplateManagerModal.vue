<template>
  <div class="modal fade" id="templateManagerModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-lg">
      <div class="modal-content border-0 shadow">
        <div class="modal-header border-0 pb-0">
          <h5 class="modal-title fw-bold" style="font-size:15px;">
            <i class="bi bi-layout-text-sidebar me-2" style="color:var(--accent);"></i>任务模板
          </h5>
          <button type="button" class="btn-close" data-bs-dismiss="modal" />
        </div>

        <div class="modal-body pt-3">

          <!-- 一键生成今日任务 -->
          <div class="d-flex align-items-center justify-content-between mb-3">
            <span style="font-size:12px;color:var(--ink-2);">
              将今天适用的模板生成为待办任务
            </span>
            <button class="btn btn-sm"
                    style="background:var(--accent);color:#000;font-weight:600;min-width:120px;"
                    :disabled="generating"
                    @click="doGenerateToday">
              <span v-if="generating" class="spinner-border spinner-border-sm me-1"></span>
              <i v-else class="bi bi-lightning-charge me-1"></i>
              生成今日任务
            </button>
          </div>
          <div v-if="generateMsg" class="alert py-2 mb-3"
               :class="generateError ? 'alert-danger' : 'alert-success'"
               style="font-size:12px;">
            {{ generateMsg }}
          </div>

          <hr style="border-color:var(--border);" />

          <!-- 模板列表 -->
          <div v-if="loading" class="text-center py-4">
            <div class="spinner-border" style="color:var(--accent);"></div>
          </div>

          <div v-else>
            <!-- 空状态 -->
            <div v-if="!templates.length && !showForm" class="text-center py-4" style="color:var(--ink-3);font-size:13px;">
              暂无模板，点击下方「新建模板」添加
            </div>

            <!-- 列表 -->
            <div v-for="t in templates" :key="t.id"
                 class="tmpl-row d-flex align-items-start gap-2 mb-2 p-2 rounded-2">
              <div class="flex-fill" style="min-width:0;">
                <div class="fw-semibold" style="font-size:13px;color:var(--ink);">{{ t.name }}</div>
                <div style="font-size:12px;color:var(--ink-2);" class="text-truncate">{{ t.text }}</div>
                <div class="d-flex gap-2 mt-1 flex-wrap">
                  <span class="font-mono" style="font-size:10px;color:var(--accent);">
                    {{ recurrenceLabel(t) }}
                  </span>
                  <span v-if="t.isSports" style="font-size:10px;color:var(--ink-3);">
                    <i class="bi bi-lightning me-1"></i>运动
                    <template v-if="t.sportType"> · {{ sportTypeLabel(t.sportType) }}</template>
                    <template v-if="t.duration">{{ t.duration }}min</template>
                  </span>
                </div>
              </div>
              <div class="d-flex gap-1 flex-shrink-0">
                <button class="btn btn-xs btn-outline-dark" @click="startEdit(t)">
                  <i class="bi bi-pencil"></i>
                </button>
                <button class="btn btn-xs btn-outline-dark"
                        :disabled="generatingId === t.id"
                        @click="doGenerate(t)">
                  <span v-if="generatingId === t.id" class="spinner-border spinner-border-sm" style="width:10px;height:10px;"></span>
                  <i v-else class="bi bi-plus-circle"></i>
                </button>
                <button class="btn btn-xs btn-outline-danger" @click="doDelete(t)">
                  <i class="bi bi-trash"></i>
                </button>
              </div>
            </div>

            <!-- 新建/编辑表单 -->
            <div v-if="showForm" class="mt-3 p-3 rounded-2" style="border:1px solid var(--border);">
              <div class="fw-semibold mb-3" style="font-size:13px;">
                {{ editingId ? '编辑模板' : '新建模板' }}
              </div>

              <div class="mb-2">
                <label class="form-label mb-1" style="font-size:12px;">模板名称 *</label>
                <input v-model.trim="form.name" type="text" class="form-control form-control-sm" placeholder="如：晨跑" />
              </div>
              <div class="mb-2">
                <label class="form-label mb-1" style="font-size:12px;">任务内容 *</label>
                <input v-model.trim="form.text" type="text" class="form-control form-control-sm" placeholder="任务文本" />
              </div>

              <!-- 重复规则 -->
              <div class="mb-2">
                <label class="form-label mb-1" style="font-size:12px;">重复规则</label>
                <div class="d-flex gap-2">
                  <button v-for="r in recurrenceOptions" :key="r.value" type="button"
                          class="btn btn-sm"
                          :class="form.recurrenceType === r.value ? 'btn-dark' : 'btn-outline-dark'"
                          @click="form.recurrenceType = r.value; form.weekdays = []; form.dayOfMonth = undefined">
                    {{ r.label }}
                  </button>
                </div>
              </div>

              <!-- 星期选择（weekly） -->
              <div v-if="form.recurrenceType === 'weekly'" class="mb-2">
                <label class="form-label mb-1" style="font-size:12px;">选择星期</label>
                <div class="d-flex gap-1 flex-wrap">
                  <button v-for="d in weekdayOptions" :key="d.value" type="button"
                          class="btn btn-sm"
                          :class="form.weekdays?.includes(d.value) ? 'btn-dark' : 'btn-outline-dark'"
                          @click="toggleWeekday(d.value)">
                    {{ d.label }}
                  </button>
                </div>
              </div>

              <!-- 日期选择（monthly） -->
              <div v-if="form.recurrenceType === 'monthly'" class="mb-2">
                <label class="form-label mb-1" style="font-size:12px;">每月第几天</label>
                <input v-model.number="form.dayOfMonth" type="number" min="1" max="31"
                       class="form-control form-control-sm" style="width:100px;" />
              </div>

              <!-- 运动 -->
              <div class="mb-2 d-flex align-items-center gap-3">
                <div class="form-check mb-0">
                  <input class="form-check-input" type="checkbox" v-model="form.isSports" id="tmplSports" />
                  <label class="form-check-label" for="tmplSports" style="font-size:12px;">运动任务</label>
                </div>
                <template v-if="form.isSports">
                  <select v-model="form.sportType" class="form-select form-select-sm" style="width:110px;">
                    <option :value="undefined">运动类型</option>
                    <option v-for="option in SPORT_TYPE_OPTIONS" :key="option.value" :value="option.value">
                      {{ option.label }}
                    </option>
                  </select>
                  <input v-model.number="form.duration" type="number" min="0"
                         class="form-control form-control-sm" style="width:90px;" placeholder="时长(min)" />
                  <input v-model.number="form.calories" type="number" min="0"
                         class="form-control form-control-sm" style="width:90px;" placeholder="卡路里" />
                </template>
              </div>

              <div v-if="formError" class="text-danger mb-2" style="font-size:12px;">{{ formError }}</div>

              <div class="d-flex gap-2 mt-3">
                <button class="btn btn-sm btn-outline-secondary" @click="cancelForm">取消</button>
                <button class="btn btn-sm btn-dark" :disabled="saving" @click="saveForm">
                  <span v-if="saving" class="spinner-border spinner-border-sm me-1"></span>
                  {{ editingId ? '保存' : '创建' }}
                </button>
              </div>
            </div>

            <!-- 新建按钮 -->
            <button v-if="!showForm" class="btn btn-sm btn-outline-dark mt-2 w-100" @click="startCreate">
              <i class="bi bi-plus me-1"></i>新建模板
            </button>
          </div>

        </div>

        <div class="modal-footer border-0 pt-0">
          <button type="button" class="btn btn-sm btn-outline-secondary" data-bs-dismiss="modal">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { templateApi } from '@/api/template'
import { useToast } from './useToast'
import { SPORT_TYPE_OPTIONS, sportTypeLabel } from '@/constants/sports'
import type { TaskTemplate, TemplateSaveRequest, RecurrenceType } from '@/types'

const emit = defineEmits<{ tasksGenerated: [] }>()

const { show: showToast } = useToast()

const templates   = ref<TaskTemplate[]>([])
const loading     = ref(false)
const generating  = ref(false)
const generatingId = ref<number | null>(null)
const generateMsg  = ref('')
const generateError = ref(false)
const showForm    = ref(false)
const saving      = ref(false)
const editingId   = ref<number | null>(null)
const formError   = ref('')

const defaultForm = (): TemplateSaveRequest => ({
  name: '', text: '', isSports: false,
  sportType: undefined, calories: undefined, duration: undefined,
  recurrenceType: 'daily', weekdays: [], dayOfMonth: undefined,
})
const form = reactive<TemplateSaveRequest>(defaultForm())

const recurrenceOptions: { value: RecurrenceType; label: string }[] = [
  { value: 'daily',   label: '每天' },
  { value: 'weekly',  label: '每周' },
  { value: 'monthly', label: '每月' },
]
const weekdayOptions = [
  { value: 1, label: '一' }, { value: 2, label: '二' }, { value: 3, label: '三' },
  { value: 4, label: '四' }, { value: 5, label: '五' }, { value: 6, label: '六' },
  { value: 7, label: '日' },
]

watch(() => form.isSports, (enabled) => {
  if (!enabled) form.sportType = undefined
})

onMounted(load)

async function load() {
  loading.value = true
  try {
    templates.value = await templateApi.list()
  } finally {
    loading.value = false
  }
}

function recurrenceLabel(t: TaskTemplate): string {
  if (t.recurrenceType === 'daily') return '每天'
  if (t.recurrenceType === 'weekly') {
    const names = ['一','二','三','四','五','六','日']
    const days = (t.weekdays ?? []).map(d => names[d - 1]).join('、')
    return `每周${days}`
  }
  if (t.recurrenceType === 'monthly') return `每月${t.dayOfMonth}日`
  return t.recurrenceType
}

function toggleWeekday(v: number) {
  if (!form.weekdays) form.weekdays = []
  const i = form.weekdays.indexOf(v)
  if (i >= 0) form.weekdays.splice(i, 1)
  else form.weekdays.push(v)
}

function startCreate() {
  editingId.value = null
  Object.assign(form, defaultForm())
  formError.value = ''
  showForm.value = true
}

function startEdit(t: TaskTemplate) {
  editingId.value = t.id
  Object.assign(form, {
    name: t.name, text: t.text,
    isSports: t.isSports,
    sportType: t.sportType,
    calories: t.calories,
    duration: t.duration,
    recurrenceType: t.recurrenceType as RecurrenceType,
    weekdays: t.weekdays ? [...t.weekdays] : [],
    dayOfMonth: t.dayOfMonth,
  })
  formError.value = ''
  showForm.value = true
}

function cancelForm() {
  showForm.value = false
  editingId.value = null
}

async function saveForm() {
  formError.value = ''
  if (!form.name) { formError.value = '请填写模板名称'; return }
  if (!form.text) { formError.value = '请填写任务内容'; return }
  if (form.recurrenceType === 'weekly' && (!form.weekdays || !form.weekdays.length)) {
    formError.value = '请选择至少一个星期'; return
  }
  if (form.recurrenceType === 'monthly' && !form.dayOfMonth) {
    formError.value = '请填写每月第几天'; return
  }
  saving.value = true
  try {
    if (editingId.value) {
      const updated = await templateApi.update(editingId.value, { ...form })
      const idx = templates.value.findIndex(t => t.id === editingId.value)
      if (idx >= 0) templates.value[idx] = updated
    } else {
      const created = await templateApi.create({ ...form })
      templates.value.push(created)
    }
    showForm.value = false
    editingId.value = null
  } catch (e: unknown) {
    formError.value = e instanceof Error ? e.message : '保存失败'
  } finally {
    saving.value = false
  }
}

async function doDelete(t: TaskTemplate) {
  if (!confirm(`确定删除模板「${t.name}」？`)) return
  await templateApi.delete(t.id)
  templates.value = templates.value.filter(x => x.id !== t.id)
}

async function doGenerate(t: TaskTemplate) {
  generatingId.value = t.id
  try {
    const result = await templateApi.generate(t.id)
    showToast(`已生成 ${result.generated} 条任务`)
    emit('tasksGenerated')
  } catch (e: unknown) {
    showToast(e instanceof Error ? e.message : '生成失败', 'error')
  } finally {
    generatingId.value = null
  }
}

async function doGenerateToday() {
  generating.value  = true
  generateMsg.value = ''
  generateError.value = false
  try {
    const result = await templateApi.generateToday()
    generateMsg.value = result.generated > 0
      ? `已生成 ${result.generated} 条今日任务`
      : '今天适用的模板已全部生成（或暂无适用模板）'
    if (result.generated > 0) emit('tasksGenerated')
  } catch (e: unknown) {
    generateMsg.value = e instanceof Error ? e.message : '生成失败'
    generateError.value = true
  } finally {
    generating.value = false
  }
}
</script>

<style scoped>
.tmpl-row {
  border: 1px solid var(--border);
  background: rgba(255,255,255,.02);
  transition: border-color .15s;
}
.tmpl-row:hover { border-color: rgba(255,255,255,.15); }
.btn-xs { font-size: 11px; padding: 2px 8px; }
.btn-outline-danger {
  color: var(--red, #ef4444);
  border-color: var(--red, #ef4444);
  background: transparent;
  border-radius: 6px;
  cursor: pointer;
  font-family: var(--font-ui);
  transition: background .15s;
}
.btn-outline-danger:hover { background: rgba(239,68,68,.1); }
</style>
