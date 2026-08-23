<template>
  <div class="modal fade" id="dataModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered" style="max-width:480px;">
      <div class="modal-content border-0 shadow">
        <div class="modal-header border-0 pb-0">
          <h5 class="modal-title fw-bold" style="font-size:15px;">
            <i class="bi bi-database me-2" style="color:var(--accent);"></i>数据备份
          </h5>
          <button type="button" class="btn-close" data-bs-dismiss="modal" />
        </div>

        <div class="modal-body pt-3">

          <!-- 导出 -->
          <div class="mb-4">
            <p class="font-mono mb-2" style="font-size:10px;letter-spacing:.1em;color:var(--ink-3);">导出</p>
            <div class="d-flex gap-2">
              <button class="btn btn-sm btn-outline-dark flex-fill" :disabled="exporting" @click="doExportJson">
                <span v-if="exporting" class="spinner-border spinner-border-sm me-1"></span>
                <i v-else class="bi bi-filetype-json me-1"></i>
                导出 JSON
              </button>
              <button class="btn btn-sm btn-outline-dark flex-fill" :disabled="exporting" @click="doExportCsv">
                <span v-if="exporting" class="spinner-border spinner-border-sm me-1"></span>
                <i v-else class="bi bi-filetype-csv me-1"></i>
                导出 CSV
              </button>
            </div>
            <div v-if="exportMsg" class="mt-2 text-success" style="font-size:12px;">
              <i class="bi bi-check-circle me-1"></i>{{ exportMsg }}
            </div>
          </div>

          <hr style="border-color:var(--border);" />

          <!-- 导入 -->
          <div class="mt-3">
            <p class="font-mono mb-2" style="font-size:10px;letter-spacing:.1em;color:var(--ink-3);">导入（JSON）</p>
            <div v-if="!pendingImport">
              <input ref="importFileRef" type="file" accept=".json,application/json" class="d-none" @change="onFileSelect" />
              <button class="btn btn-sm btn-outline-dark w-100" @click="importFileRef?.click()">
                <i class="bi bi-upload me-1"></i>选择 JSON 文件
              </button>
              <p class="mt-2 mb-0" style="font-size:11px;color:var(--ink-3);">
                仅支持本应用导出的 JSON 格式。导入不会覆盖已有任务，只追加新任务。
              </p>
            </div>

            <!-- 预览确认 -->
            <div v-else class="p-3 rounded-2" style="background:rgba(37,99,235,.05);border:1px solid rgba(37,99,235,.2);">
              <div style="font-size:13px;font-weight:600;color:var(--ink);">
                <i class="bi bi-file-earmark-check me-1" style="color:var(--accent);"></i>
                {{ pendingImport.tasks.length }} 条任务待导入
              </div>
              <div style="font-size:11px;color:var(--ink-2);margin-top:4px;">
                导出时间：{{ formatDate(pendingImport.exportedAt) }}
              </div>
              <div class="d-flex gap-2 mt-3">
                <button class="btn btn-sm btn-outline-secondary flex-fill" @click="cancelImport">取消</button>
                <button class="btn btn-sm flex-fill"
                        style="background:var(--accent);color:#000;font-weight:600;"
                        :disabled="importing"
                        @click="confirmImport">
                  <span v-if="importing" class="spinner-border spinner-border-sm me-1"></span>
                  <i v-else class="bi bi-check-lg me-1"></i>
                  确认导入
                </button>
              </div>
            </div>

            <div v-if="importMsg" class="mt-2" :class="importError ? 'text-danger' : 'text-success'" style="font-size:12px;">
              <i :class="importError ? 'bi bi-exclamation-circle' : 'bi bi-check-circle'" class="me-1"></i>
              {{ importMsg }}
            </div>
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
import { ref } from 'vue'
import { dataApi } from '@/api/data'
import { appToday } from '@/utils/date'
import type { JsonExport } from '@/types'

const emit = defineEmits<{ imported: [] }>()

const exporting       = ref(false)
const exportMsg       = ref('')
const importing       = ref(false)
const importMsg       = ref('')
const importError     = ref(false)
const pendingImport   = ref<JsonExport | null>(null)
const importFileRef   = ref<HTMLInputElement>()

// ── 导出 ──────────────────────────────────────────────
async function doExportJson() {
  exporting.value = true
  exportMsg.value = ''
  try {
    const data = await dataApi.exportJson()
    downloadText(JSON.stringify(data, null, 2), `tasks-export-${today()}.json`, 'application/json')
    exportMsg.value = `已导出 ${data.tasks.length} 条任务`
  } finally {
    exporting.value = false
  }
}

async function doExportCsv() {
  exporting.value = true
  exportMsg.value = ''
  try {
    const data = await dataApi.exportJson()
    const csv = toCsv(data)
    downloadText(csv, `tasks-export-${today()}.csv`, 'text/csv;charset=utf-8')
    exportMsg.value = `已导出 ${data.tasks.length} 条任务`
  } finally {
    exporting.value = false
  }
}

// ── 导入 ──────────────────────────────────────────────
function onFileSelect(e: Event) {
  const file = (e.target as HTMLInputElement).files?.[0]
  if (!file) return
  const reader = new FileReader()
  reader.onload = (ev) => {
    try {
      const parsed = JSON.parse(ev.target?.result as string) as JsonExport
      if (!Array.isArray(parsed.tasks)) throw new Error('格式不正确')
      pendingImport.value = parsed
      importMsg.value = ''
      importError.value = false
    } catch {
      importMsg.value = '文件格式不正确，请使用本应用导出的 JSON 文件'
      importError.value = true
    }
  }
  reader.readAsText(file)
  ;(e.target as HTMLInputElement).value = ''
}

function cancelImport() {
  pendingImport.value = null
  importMsg.value = ''
}

async function confirmImport() {
  if (!pendingImport.value) return
  importing.value = true
  importMsg.value = ''
  importError.value = false
  try {
    const result = await dataApi.importJson(pendingImport.value)
    importMsg.value = `已导入 ${result.imported} 条任务${result.tagsCreated > 0 ? `，新建 ${result.tagsCreated} 个标签` : ''}`
    pendingImport.value = null
    emit('imported')
  } catch (err: unknown) {
    importMsg.value = err instanceof Error ? err.message : '导入失败'
    importError.value = true
  } finally {
    importing.value = false
  }
}

// ── 工具函数 ──────────────────────────────────────────
function today() {
  return appToday()
}

function formatDate(iso: string) {
  return new Date(iso).toLocaleString('zh-CN')
}

function downloadText(content: string, filename: string, mime: string) {
  const blob = new Blob([content], { type: mime })
  const url  = URL.createObjectURL(blob)
  const a    = document.createElement('a')
  a.href = url; a.download = filename; a.click()
  URL.revokeObjectURL(url)
}

function toCsv(data: JsonExport): string {
  const header = 'text,taskDate,done,isSports,sportType,calories,duration,tags,createdAt'
  const rows = data.tasks.map(t => [
    csvCell(t.text),
    t.taskDate ?? '',
    t.done ? 'true' : 'false',
    t.isSports ? 'true' : 'false',
    t.sportType ?? '',
    t.calories ?? '',
    t.duration ?? '',
    csvCell(t.tags.join(';')),
    t.createdAt ?? '',
  ].join(','))
  return [header, ...rows].join('\n')
}

function csvCell(s: string): string {
  if (s.includes(',') || s.includes('"') || s.includes('\n')) {
    return '"' + s.replace(/"/g, '""') + '"'
  }
  return s
}
</script>
