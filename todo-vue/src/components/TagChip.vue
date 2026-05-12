<template>
  <span class="tag-chip d-inline-flex align-items-center"
        :class="['tag-' + (color ?? 'gray'), { 'tag-removable': removable, 'tag-clickable': clickable }]"
        @click="$emit('click', $event)">
    <span v-if="dot" class="tag-dot"></span>
    <span class="tag-label">{{ name }}</span>
    <button v-if="removable" type="button" class="tag-x" title="移除"
            @click.stop="$emit('remove')">
      <i class="bi bi-x"></i>
    </button>
  </span>
</template>

<script setup lang="ts">
import type { TagColor } from '@/types'

defineProps<{
  name: string
  color?: TagColor
  removable?: boolean
  clickable?: boolean
  dot?: boolean
}>()

defineEmits<{
  click: [e: MouseEvent]
  remove: []
}>()
</script>

<style scoped>
.tag-chip {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 999px;
  border: 1px solid transparent;
  font-weight: 500;
  white-space: nowrap;
  line-height: 1.4;
  user-select: none;
}
.tag-clickable { cursor: pointer; transition: filter .15s; }
.tag-clickable:hover { filter: brightness(1.1); }
.tag-dot { width: 6px; height: 6px; border-radius: 50%; background: currentColor; margin-right: 5px; opacity: .8; }
.tag-x {
  background: none; border: none; padding: 0;
  margin-left: 4px; line-height: 1;
  color: currentColor; opacity: .55;
  cursor: pointer; font-size: 12px;
}
.tag-x:hover { opacity: 1; }

.tag-gray   { background: #e5e7eb; color: #374151; border-color: #d1d5db; }
.tag-red    { background: #fee2e2; color: #991b1b; border-color: #fecaca; }
.tag-orange { background: #ffedd5; color: #9a3412; border-color: #fed7aa; }
.tag-yellow { background: #fef3c7; color: #854d0e; border-color: #fde68a; }
.tag-green  { background: #d1fae5; color: #065f46; border-color: #a7f3d0; }
.tag-blue   { background: #dbeafe; color: #1e40af; border-color: #bfdbfe; }
.tag-purple { background: #ede9fe; color: #5b21b6; border-color: #ddd6fe; }
.tag-pink   { background: #fce7f3; color: #9d174d; border-color: #fbcfe8; }
</style>
