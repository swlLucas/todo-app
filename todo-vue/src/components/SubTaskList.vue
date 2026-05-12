<template>
  <div class="subtask-wrap">
    <!-- 子任务列表 -->
    <div v-if="subTasks.length" class="subtask-list">
      <div v-for="st in subTasks" :key="st.id" class="subtask-item d-flex align-items-center gap-2 py-1">
        <input type="checkbox" class="form-check-input"
               style="width:15px;height:15px;cursor:pointer;margin:0;flex-shrink:0;"
               :checked="st.done"
               :disabled="readonly"
               @change="onToggle(st.id)" />
        <span class="flex-fill subtask-text" :class="{ 'subtask-done': st.done }"
              @dblclick="!readonly && startEdit(st)">
          {{ st.text }}
        </span>
        <button v-if="!readonly"
                class="btn btn-sm border-0 p-0 subtask-del"
                title="删除子任务"
                @click="onDelete(st.id)">
          <i class="bi bi-x" style="font-size:14px;"></i>
        </button>
      </div>
    </div>
    <!-- 添加子任务 -->
    <div v-if="!readonly" class="subtask-add d-flex align-items-center gap-2 mt-1">
      <i class="bi bi-plus-circle" style="font-size:12px;color:var(--ink-3);flex-shrink:0;"></i>
      <input v-model="newText"
             type="text"
             class="subtask-input"
             placeholder="添加子任务..."
             @keydown.enter="onAdd"
             @blur="onAdd" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { subTaskApi } from '@/api/subTask'
import type { SubTask } from '@/types'
import { useToast } from '@/components/useToast'

const props = defineProps<{
  taskId: number
  readonly?: boolean
}>()

const emit = defineEmits<{
  change: []
}>()

const { show: showToast } = useToast()
const subTasks = ref<SubTask[]>([])
const newText = ref('')

async function load() {
  try {
    subTasks.value = await subTaskApi.listByTask(props.taskId)
  } catch {
    subTasks.value = []
  }
}

async function onAdd() {
  const text = newText.value.trim()
  if (!text) return
  newText.value = ''
  try {
    await subTaskApi.create(props.taskId, text)
    await load()
    emit('change')
  } catch (e: unknown) {
    showToast(e instanceof Error ? e.message : '添加失败', 'error')
  }
}

async function onToggle(id: number) {
  try {
    await subTaskApi.toggle(id)
    await load()
    emit('change')
  } catch (e: unknown) {
    showToast(e instanceof Error ? e.message : '更新失败', 'error')
  }
}

async function onDelete(id: number) {
  try {
    await subTaskApi.delete(id)
    await load()
    emit('change')
  } catch (e: unknown) {
    showToast(e instanceof Error ? e.message : '删除失败', 'error')
  }
}

function startEdit(st: SubTask) {
  // 简单实现：在输入框预填文字，删除旧条目
  newText.value = st.text
  subTaskApi.delete(st.id).then(() => {
    load()
    emit('change')
  })
}

watch(() => props.taskId, () => { load() }, { immediate: true })
</script>

<style scoped>
.subtask-wrap {
  margin-top: 8px;
  padding-top: 6px;
  border-top: 1px solid var(--border);
}
.subtask-list {
  display: flex;
  flex-direction: column;
}
.subtask-item {
  padding: 1px 0;
}
.subtask-item:hover .subtask-del {
  opacity: 1;
}
.subtask-text {
  font-size: 13px;
  color: var(--ink-2);
  cursor: text;
  word-break: break-word;
  line-height: 1.5;
}
.subtask-done {
  text-decoration: line-through;
  color: var(--ink-3) !important;
}
.subtask-del {
  opacity: 0;
  transition: opacity .15s;
  color: var(--ink-3);
  cursor: pointer;
  background: transparent;
}
.subtask-del:hover {
  color: var(--red) !important;
}
.subtask-add {
  margin-top: 2px;
}
.subtask-input {
  flex: 1;
  border: none;
  outline: none;
  background: transparent;
  font-size: 13px;
  color: var(--ink);
  font-family: var(--font-ui);
  padding: 2px 0;
}
.subtask-input::placeholder {
  color: var(--ink-3);
  font-size: 12px;
}
</style>
