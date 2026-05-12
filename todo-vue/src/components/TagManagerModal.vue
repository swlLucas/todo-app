<template>
  <div class="modal fade" :id="modalId" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content border-0 shadow">
        <div class="modal-header border-0 pb-0">
          <h5 class="modal-title fw-bold">
            <i class="bi bi-tags me-2 text-primary"></i>标签管理
          </h5>
          <button type="button" class="btn-close" data-bs-dismiss="modal" />
        </div>

        <div class="modal-body pt-2">
          <!-- 新建 -->
          <div class="border rounded-2 p-3 mb-3" style="background:#f6f8fa;">
            <div class="fw-medium mb-2" style="font-size:13px;">新建标签</div>
            <div class="d-flex gap-2 align-items-center mb-2">
              <input v-model.trim="form.name" type="text" maxlength="50"
                     class="form-control form-control-sm" placeholder="标签名" />
              <button class="btn btn-primary btn-sm flex-shrink-0"
                      :disabled="!form.name || saving"
                      @click="save()">
                <span v-if="saving" class="spinner-border spinner-border-sm"></span>
                <span v-else>{{ editingId == null ? '创建' : '保存' }}</span>
              </button>
              <button v-if="editingId != null" class="btn btn-outline-secondary btn-sm"
                      @click="resetForm">取消</button>
            </div>
            <div class="d-flex gap-1">
              <button v-for="c in TAG_COLORS" :key="c"
                      type="button"
                      class="color-swatch"
                      :class="['tag-' + c, { active: form.color === c }]"
                      :title="c"
                      @click="form.color = c">
                <i v-if="form.color === c" class="bi bi-check-lg"></i>
              </button>
            </div>
          </div>

          <!-- 列表 -->
          <div v-if="tagStore.tags.length === 0" class="text-center text-muted py-4"
               style="font-size:13px;">
            还没有标签，新建一个吧
          </div>
          <div v-else class="d-flex flex-column gap-2">
            <div v-for="t in tagStore.tags" :key="t.id"
                 class="d-flex align-items-center justify-content-between p-2 border rounded-2">
              <TagChip :name="t.name" :color="t.color" />
              <div class="d-flex gap-1">
                <button class="btn btn-sm btn-outline-secondary py-0 px-2"
                        style="font-size:11px;"
                        @click="startEdit(t)">
                  <i class="bi bi-pencil"></i>
                </button>
                <button class="btn btn-sm btn-outline-danger py-0 px-2"
                        style="font-size:11px;"
                        @click="onDelete(t)">
                  <i class="bi bi-trash3"></i>
                </button>
              </div>
            </div>
          </div>
        </div>

        <div class="modal-footer border-0 pt-0">
          <button type="button" class="btn btn-outline-secondary btn-sm" data-bs-dismiss="modal">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { useTagStore } from '@/stores/tag'
import { useToast } from './useToast'
import TagChip from './TagChip.vue'
import { TAG_COLORS } from '@/types'
import type { Tag, TagColor } from '@/types'

defineProps<{ modalId: string }>()

const tagStore = useTagStore()
const { show: showToast } = useToast()

const form = reactive<{ name: string; color: TagColor }>({
  name: '', color: 'gray'
})
const editingId = ref<number | null>(null)
const saving = ref(false)

function resetForm() {
  form.name = ''
  form.color = 'gray'
  editingId.value = null
}

function startEdit(t: Tag) {
  form.name = t.name
  form.color = t.color
  editingId.value = t.id
}

async function save() {
  if (!form.name) return
  saving.value = true
  try {
    if (editingId.value == null) {
      await tagStore.create({ name: form.name, color: form.color })
      showToast('已创建')
    } else {
      await tagStore.update(editingId.value, { name: form.name, color: form.color })
      showToast('已保存')
    }
    resetForm()
  } catch (e: unknown) {
    showToast(e instanceof Error ? e.message : '保存失败', 'error')
  } finally {
    saving.value = false
  }
}

async function onDelete(t: Tag) {
  if (!confirm(`确定删除标签「${t.name}」？关联任务的此标签也会被解除。`)) return
  try {
    await tagStore.remove(t.id)
    showToast('已删除')
  } catch (e: unknown) {
    showToast(e instanceof Error ? e.message : '删除失败', 'error')
  }
}

onMounted(() => {
  tagStore.fetchAll()
})
</script>

<style scoped>
.color-swatch {
  width: 24px; height: 24px;
  border-radius: 50%;
  border: 2px solid transparent;
  display: inline-flex; align-items: center; justify-content: center;
  cursor: pointer;
  font-size: 12px;
  transition: transform .15s;
}
.color-swatch:hover { transform: scale(1.15); }
.color-swatch.active { border-color: #111; }
.tag-gray   { background: #d1d5db; }
.tag-red    { background: #ef4444; color: white; }
.tag-orange { background: #f97316; color: white; }
.tag-yellow { background: #eab308; color: white; }
.tag-green  { background: #10b981; color: white; }
.tag-blue   { background: #3b82f6; color: white; }
.tag-purple { background: #8b5cf6; color: white; }
.tag-pink   { background: #ec4899; color: white; }
</style>
