<template>
  <div class="tag-selector position-relative" ref="rootRef">
    <!-- 已选 chip 列表 + 添加按钮 -->
    <div class="d-inline-flex flex-wrap gap-1 align-items-center">
      <TagChip v-for="tag in selectedTags" :key="tag.id"
               :name="tag.name" :color="tag.color"
               removable
               @remove="toggle(tag.id)" />
      <button type="button" class="btn btn-sm btn-outline-secondary py-0 px-2"
              style="font-size:11px;"
              @click="open = !open">
        <i class="bi bi-plus"></i> 标签
      </button>
    </div>

    <!-- 弹出层 -->
    <div v-if="open" class="tag-popover shadow border rounded-2 p-2"
         @click.stop>
      <div v-if="tagStore.tags.length === 0" class="text-muted text-center py-2"
           style="font-size:12px;">
        还没有标签
      </div>
      <div v-else class="d-flex flex-column gap-1" style="max-height:200px;overflow-y:auto;">
        <label v-for="t in tagStore.tags" :key="t.id"
               class="d-flex align-items-center gap-2 px-2 py-1 rounded-1 tag-row">
          <input type="checkbox" :checked="modelValue.includes(t.id)"
                 @change="toggle(t.id)" />
          <TagChip :name="t.name" :color="t.color" />
        </label>
      </div>
      <div class="border-top mt-2 pt-1 d-flex justify-content-end">
        <button type="button" class="btn btn-link btn-sm py-0 px-1"
                style="font-size:11px;"
                @click="open = false">关闭</button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useTagStore } from '@/stores/tag'
import TagChip from './TagChip.vue'

const props = defineProps<{ modelValue: number[] }>()
const emit = defineEmits<{ 'update:modelValue': [ids: number[]] }>()

const tagStore = useTagStore()
const open = ref(false)
const rootRef = ref<HTMLElement | null>(null)

const selectedTags = computed(() =>
  tagStore.tags.filter(t => props.modelValue.includes(t.id))
)

function toggle(id: number) {
  const next = props.modelValue.includes(id)
    ? props.modelValue.filter(x => x !== id)
    : [...props.modelValue, id]
  emit('update:modelValue', next)
}

function onClickOutside(e: MouseEvent) {
  if (open.value && rootRef.value && !rootRef.value.contains(e.target as Node)) {
    open.value = false
  }
}

onMounted(() => {
  if (tagStore.tags.length === 0) tagStore.fetchAll()
  document.addEventListener('click', onClickOutside)
})
onUnmounted(() => document.removeEventListener('click', onClickOutside))
</script>

<style scoped>
.tag-popover {
  position: absolute;
  top: 100%;
  left: 0;
  margin-top: 4px;
  background: #fff;
  z-index: 1050;
  min-width: 200px;
}
.tag-row { cursor: pointer; }
.tag-row:hover { background: #f6f8fa; }
</style>
