<template>
  <div style="min-height:100vh;background:var(--bg);">
    <div class="container-fluid py-4 px-4 random-page">
      <nav class="random-head">
        <div>
          <div class="font-mono eyebrow">RANDOM POOL</div>
          <h1>随机池子</h1>
        </div>
        <RouterLink to="/" class="btn btn-sm btn-outline-secondary">
          <i class="bi bi-arrow-left me-1"></i>任务
        </RouterLink>
      </nav>

      <section class="panel stack">
        <div class="toolbar">
          <div class="stat">
            <span>总数</span>
            <strong>{{ pool.total }}</strong>
          </div>
          <div class="stat">
            <span>剩余</span>
            <strong>{{ pool.remaining }}</strong>
          </div>
          <button class="btn btn-outline-secondary btn-sm ms-auto" :disabled="loading || pool.total === 0" @click="refreshPool">
            <i class="bi bi-arrow-clockwise me-1"></i>刷新池子
          </button>
        </div>

        <label class="input-block">
          <span>番号列表</span>
          <textarea
            v-model="input"
            class="form-control"
            rows="5"
            placeholder="SSNI-671、ABP-123、IPX-456"
          ></textarea>
        </label>

        <div class="actions-row">
          <button class="btn btn-dark" :disabled="loading" @click="savePool">
            <span v-if="saving" class="spinner-border spinner-border-sm me-1"></span>
            保存池子
          </button>
          <button class="btn btn-primary" :disabled="loading || pool.remaining === 0" @click="pickOne">
            <span v-if="picking" class="spinner-border spinner-border-sm me-1"></span>
            <i v-else class="bi bi-shuffle me-1"></i>
            随机一个
          </button>
        </div>

        <p v-if="message" class="message" :class="{ error: isError }">{{ message }}</p>
      </section>

      <section v-if="selected" class="result-panel">
        <span>本次结果</span>
        <strong>{{ selected.code }}</strong>
      </section>

      <section class="panel">
        <div class="panel-title">
          <i class="bi bi-list-ul"></i>
          <span>池子内容</span>
        </div>
        <div v-if="loadingInitial" class="empty">
          <div class="spinner-border spinner-border-sm me-2"></div>
          加载中
        </div>
        <div v-else-if="pool.items.length === 0" class="empty">
          暂无数据
        </div>
        <div v-else class="code-grid">
          <div v-for="item in pool.items" :key="item.id" class="code-chip" :class="{ picked: item.picked }">
            <span>{{ item.code }}</span>
            <i :class="item.picked ? 'bi bi-check-circle-fill' : 'bi bi-circle'"></i>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { randomPickApi, type RandomPickItem, type RandomPickPool } from '@/api/randomPick'

const emptyPool: RandomPickPool = { items: [], total: 0, remaining: 0 }

const input = ref('')
const pool = ref<RandomPickPool>({ ...emptyPool })
const selected = ref<RandomPickItem | null>(null)
const saving = ref(false)
const picking = ref(false)
const loadingInitial = ref(true)
const message = ref('')
const isError = ref(false)

const loading = computed(() => saving.value || picking.value || loadingInitial.value)

onMounted(loadPool)

async function loadPool() {
  loadingInitial.value = true
  try {
    pool.value = await randomPickApi.list()
    input.value = pool.value.items.map((item) => item.code).join('、')
  } catch (e) {
    showError(e, '加载随机池失败')
  } finally {
    loadingInitial.value = false
  }
}

async function savePool() {
  saving.value = true
  selected.value = null
  try {
    pool.value = await randomPickApi.save(input.value)
    input.value = pool.value.items.map((item) => item.code).join('、')
    showMessage(`已保存 ${pool.value.total} 个番号`)
  } catch (e) {
    showError(e, '保存失败')
  } finally {
    saving.value = false
  }
}

async function pickOne() {
  picking.value = true
  try {
    const result = await randomPickApi.pick()
    selected.value = result.item
    pool.value = {
      ...pool.value,
      remaining: result.remaining,
      items: pool.value.items.map((item) =>
        item.id === result.item.id ? { ...item, picked: true } : item
      ),
    }
    showMessage(`抽中了 ${result.item.code}`)
  } catch (e) {
    showError(e, '随机失败')
  } finally {
    picking.value = false
  }
}

async function refreshPool() {
  try {
    pool.value = await randomPickApi.refresh()
    selected.value = null
    showMessage('随机池子已刷新')
  } catch (e) {
    showError(e, '刷新失败')
  }
}

function showMessage(text: string) {
  message.value = text
  isError.value = false
}

function showError(e: unknown, fallback: string) {
  message.value = e instanceof Error ? e.message : fallback
  isError.value = true
}
</script>

<style scoped>
.random-page {
  max-width: 860px;
}

.font-mono {
  font-family: var(--font-mono) !important;
}

.random-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.eyebrow {
  color: var(--ink-3);
  font-size: 11px;
  letter-spacing: .12em;
}

h1 {
  margin: 0;
  color: var(--ink);
  font-family: var(--font-head);
  font-size: 28px;
  font-weight: 800;
}

.panel,
.result-panel {
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
}

.panel {
  padding: 18px;
  margin-bottom: 14px;
}

.stack {
  display: grid;
  gap: 14px;
}

.toolbar,
.actions-row,
.panel-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.stat {
  min-width: 82px;
  padding: 8px 10px;
  border: 1px solid var(--border);
  border-radius: var(--radius-sm);
}

.stat span,
.input-block span {
  display: block;
  color: var(--ink-3);
  font-size: 12px;
}

.stat strong {
  display: block;
  color: var(--ink);
  font-family: var(--font-mono);
  font-size: 18px;
}

.input-block span {
  margin-bottom: 6px;
}

textarea {
  resize: vertical;
  min-height: 120px;
}

.message {
  margin: 0;
  color: var(--accent);
  font-size: 13px;
}

.message.error {
  color: var(--red);
}

.result-panel {
  display: grid;
  gap: 4px;
  padding: 20px;
  margin-bottom: 14px;
  border-color: color-mix(in srgb, var(--accent) 40%, var(--border));
}

.result-panel span {
  color: var(--ink-3);
  font-size: 12px;
}

.result-panel strong {
  color: var(--accent);
  font-family: var(--font-mono);
  font-size: 34px;
  line-height: 1.1;
}

.panel-title {
  margin-bottom: 14px;
  color: var(--ink);
  font-weight: 700;
}

.panel-title i {
  color: var(--accent);
}

.empty {
  padding: 26px 0;
  color: var(--ink-3);
  text-align: center;
}

.code-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(130px, 1fr));
  gap: 8px;
}

.code-chip {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  min-height: 38px;
  padding: 8px 10px;
  color: var(--ink);
  border: 1px solid var(--border);
  border-radius: var(--radius-sm);
  font-family: var(--font-mono);
  font-size: 13px;
}

.code-chip.picked {
  color: var(--ink-3);
  background: var(--muted);
  text-decoration: line-through;
}

.code-chip i {
  color: var(--accent);
  text-decoration: none;
}

@media (max-width: 640px) {
  .random-page {
    padding: 16px 12px !important;
  }

  .toolbar,
  .actions-row {
    align-items: stretch;
    flex-wrap: wrap;
  }

  .toolbar .btn,
  .actions-row .btn {
    flex: 1 1 140px;
  }

  .stat {
    flex: 1 1 90px;
  }
}
</style>
