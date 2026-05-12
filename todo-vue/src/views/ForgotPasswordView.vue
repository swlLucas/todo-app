<template>
  <div class="ln-root">

    <!-- 环境装饰 -->
    <div class="corner corner-tl"></div>
    <div class="corner corner-br"></div>
    <div class="line-left"></div>
    <div class="line-right"></div>
    <svg class="dot-grid dot-grid-tr" viewBox="0 0 200 200" aria-hidden="true">
      <defs><pattern id="dotsA" x="0" y="0" width="20" height="20" patternUnits="userSpaceOnUse">
        <circle cx="1" cy="1" r="1" fill="var(--accent)"/>
      </pattern></defs>
      <rect width="200" height="200" fill="url(#dotsA)"/>
    </svg>
    <svg class="dot-grid dot-grid-bl" viewBox="0 0 200 200" aria-hidden="true">
      <defs><pattern id="dotsB" x="0" y="0" width="20" height="20" patternUnits="userSpaceOnUse">
        <circle cx="1" cy="1" r="1" fill="var(--accent)"/>
      </pattern></defs>
      <rect width="200" height="200" fill="url(#dotsB)"/>
    </svg>

    <!-- 卡片 -->
    <div class="card" role="main">

      <!-- Logo -->
      <div class="logo-area">
        <div class="logo-mark"><div class="logo-inner"></div></div>
        <span class="logo-text">TASKS</span>
      </div>

      <!-- 步骤指示器 -->
      <div class="steps">
        <span class="step active">1</span>
        <span class="step-line"></span>
        <span class="step" :class="{ active: !submitted }">2</span>
      </div>

      <!-- 标题 -->
      <template v-if="!submitted">
        <h1 class="heading">找回<em>密码</em></h1>
        <p class="subheading">输入注册时使用的邮箱，我们将发送重置链接</p>
      </template>
      <template v-else>
        <h1 class="heading">邮件已<em>发送</em></h1>
        <p class="subheading">请检查您的邮箱</p>
      </template>

      <!-- 全局错误 -->
      <Transition name="err">
        <div v-if="error" class="error-banner" role="alert">
          <svg width="14" height="14" viewBox="0 0 16 16" fill="currentColor" style="flex-shrink:0;margin-top:1px;">
            <path d="M8 1a7 7 0 1 0 0 14A7 7 0 0 0 8 1ZM0 8a8 8 0 1 1 16 0A8 8 0 0 1 0 8Zm7.28-3.03a.75.75 0 0 1 1.5.06l-.3 4.5a.45.45 0 0 1-.9 0ZM8 11a1 1 0 1 1 0 2 1 1 0 0 1 0-2Z"/>
          </svg>
          <span>{{ error }}</span>
        </div>
      </Transition>

      <!-- 成功提示 -->
      <Transition name="err">
        <div v-if="submitted && !error" class="success-banner" role="status">
          <svg width="14" height="14" viewBox="0 0 16 16" fill="currentColor" style="flex-shrink:0;margin-top:1px;">
            <path d="M8 1a7 7 0 1 0 0 14A7 7 0 0 0 8 1ZM0 8a8 8 0 1 1 16 0A8 8 0 0 1 0 8Zm10.97-2.53a.75.75 0 0 1 0 1.06l-4 4a.75.75 0 0 1-1.06 0l-2-2a.75.75 0 0 1 1.06-1.06L6.5 9.94l3.47-3.47a.75.75 0 0 1 1.06 0Z"/>
          </svg>
          <div>
            <p class="mb-1">重置链接已生成。</p>
            <p v-if="devResetUrl" class="dev-url mb-0">
              <span class="dev-label">开发模式：</span>
              <a :href="devResetUrl" class="dev-link" @click.prevent="copyToClipboard(devResetUrl)">{{ devResetUrl }}</a>
              <button class="btn-copy" @click="copyToClipboard(devResetUrl)">复制</button>
            </p>
          </div>
        </div>
      </Transition>

      <!-- 表单 -->
      <form v-if="!submitted" novalidate @submit.prevent="submit">

        <div class="field" :class="{ focused: focusedField === 'email' }">
          <label for="fp-email">电子邮箱</label>
          <input
            id="fp-email"
            v-model.trim="email"
            type="email"
            :class="{ 'input-err': error && !email }"
            autocomplete="email"
            spellcheck="false"
            placeholder="name@example.com"
            @focus="focusedField = 'email'"
            @blur="focusedField = ''"
          />
        </div>

        <button
          type="submit"
          class="btn-submit"
          :class="{ loading }"
          :disabled="loading"
          @click="onBtnClick"
        >
          <span class="btn-text">发送重置链接</span>
          <span class="btn-spinner">
            <span class="spinner-ring"></span>
          </span>
        </button>

      </form>

      <!-- 已发送状态 -->
      <template v-if="submitted">
        <button class="btn-submit" @click="submitted = false; error = ''">
          <span class="btn-text">重新发送</span>
        </button>
      </template>

      <!-- 返回登录 -->
      <p class="card-footer">
        <RouterLink to="/login">
          <svg width="14" height="14" viewBox="0 0 16 16" fill="currentColor" style="vertical-align:-2px;margin-right:4px;">
            <path fill-rule="evenodd" d="M15 8a.5.5 0 0 0-.5-.5H2.707l3.147-3.146a.5.5 0 1 0-.708-.708l-4 4a.5.5 0 0 0 0 .708l4 4a.5.5 0 0 0 .708-.708L2.707 8.5H14.5A.5.5 0 0 0 15 8z"/>
          </svg>
          返回登录
        </RouterLink>
      </p>

    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { RouterLink } from 'vue-router'
import { authApi } from '@/api/auth'

const loading      = ref(false)
const error        = ref('')
const focusedField = ref('')
const email        = ref('')
const submitted    = ref(false)
const devResetUrl  = ref('')

async function submit() {
  if (!email.value || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.value)) {
    error.value = '请输入有效的电子邮箱'
    return
  }
  error.value = ''
  loading.value = true
  try {
    const resp = await authApi.forgotPassword(email.value)
    submitted.value = true
    // 开发环境返回重置链接
    if (resp.resetUrl) {
      devResetUrl.value = resp.resetUrl
    }
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : '网络错误，请稍后重试'
  } finally {
    loading.value = false
  }
}

function copyToClipboard(text: string) {
  navigator.clipboard.writeText(text).catch(() => {})
}

function onBtnClick(e: MouseEvent) {
  const btn  = e.currentTarget as HTMLElement
  const r    = document.createElement('span')
  r.className = 'btn-ripple'
  const rect = btn.getBoundingClientRect()
  const size = Math.max(rect.width, rect.height)
  r.style.cssText = `width:${size}px;height:${size}px;left:${e.clientX - rect.left - size / 2}px;top:${e.clientY - rect.top - size / 2}px`
  btn.appendChild(r)
  r.addEventListener('animationend', () => r.remove())
}
</script>

<style scoped>
/* ── 变量 ─────────────────────────────────────── */
.ln-root {
  --black:    var(--bg);
  --surface:  #ffffff;
  --panel:    var(--surface-2);
  --border:   var(--border);
  --border2:  var(--border-h);
  --gold:     var(--accent);
  --gold2:    var(--accent-d);
  --gold-dim: var(--accent-glow);
  --text:     var(--ink);
  --muted:    rgba(30,27,46,0.4);
  --error:    #E05555;
  --font-sans: var(--font-ui);
  --font-serif: var(--font-head);

  min-height: 100vh;
  background: var(--black);
  color: var(--text);
  font-family: var(--font-sans);
  font-weight: 400;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.ln-root::before {
  content: '';
  position: fixed; inset: 0;
  background:
    radial-gradient(ellipse 60% 50% at 20% 80%, var(--accent-glow) 0%, transparent 60%),
    radial-gradient(ellipse 50% 60% at 80% 20%, rgba(99,102,241,0.04) 0%, transparent 60%);
  pointer-events: none;
}
.ln-root::after {
  content: '';
  position: fixed; inset: 0;
  background-image: url("data:image/svg+xml,%3Csvg viewBox='0 0 256 256' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='n'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='0.9' numOctaves='4' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23n)' opacity='0.04'/%3E%3C/svg%3E");
  pointer-events: none;
  opacity: 0.25;
}

.corner {
  position: fixed;
  width: 100px; height: 100px;
  pointer-events: none;
  opacity: 0.15;
  z-index: 0;
}
.corner-tl { top: 28px; left: 28px; border-top: 1px solid var(--gold); border-left: 1px solid var(--gold); }
.corner-br { bottom: 28px; right: 28px; border-bottom: 1px solid var(--gold); border-right: 1px solid var(--gold); }

.dot-grid {
  position: fixed;
  width: 180px; height: 180px;
  pointer-events: none;
  opacity: 0.08;
  z-index: 0;
}
.dot-grid-tr { top: 20px; right: 20px; }
.dot-grid-bl { bottom: 20px; left: 20px; }

.line-left, .line-right {
  position: fixed;
  top: 50%; width: 1px; height: 180px;
  transform: translateY(-50%);
  background: linear-gradient(to bottom, transparent, var(--gold), transparent);
  opacity: 0.12;
  pointer-events: none;
  z-index: 0;
}
.line-left  { left: 0; }
.line-right { right: 0; }

/* ── 卡片 ─────────────────────────────────────── */
.card {
  position: relative;
  z-index: 1;
  width: 420px;
  background: var(--glass-edge);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid var(--border2);
  border-radius: var(--radius-lg, 16px);
  padding: 52px 44px 44px;
  box-shadow: var(--shadow-xl);
  animation: fadeUp 0.65s cubic-bezier(0.22,1,0.36,1) both;
}
.card::before {
  content: '';
  position: absolute;
  top: 0; left: 36px; right: 36px;
  height: 1px;
  background: linear-gradient(90deg, transparent, var(--gold), transparent);
  opacity: 0.4;
}

@keyframes fadeUp {
  from { opacity: 0; transform: translateY(20px); }
  to   { opacity: 1; transform: translateY(0); }
}

/* ── 步骤指示器 ──────────────────────────────── */
.steps {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 28px;
}
.step {
  width: 24px; height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: 600;
  background: var(--border2);
  color: var(--muted);
  transition: all 0.2s;
}
.step.active {
  background: var(--gold);
  color: #fff;
}
.step-line {
  flex: 1;
  height: 1px;
  background: var(--border2);
}

/* ── Logo ─────────────────────────────────────── */
.logo-area {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 36px;
}
.logo-mark {
  width: 34px; height: 34px;
  border: 1px solid var(--gold);
  display: flex; align-items: center; justify-content: center;
  position: relative;
  flex-shrink: 0;
}
.logo-mark::after {
  content: '';
  position: absolute;
  width: 16px; height: 16px;
  border: 1px solid var(--gold-dim);
  transform: rotate(45deg);
}
.logo-inner {
  width: 8px; height: 8px;
  background: var(--gold);
  transform: rotate(45deg);
}
.logo-text {
  font-family: var(--font-serif);
  font-size: 17px;
  letter-spacing: 0.2em;
  font-weight: 400;
  color: var(--text);
  text-transform: uppercase;
}

/* ── 标题 ─────────────────────────────────────── */
.heading {
  font-family: var(--font-serif);
  font-size: 34px;
  font-weight: 300;
  line-height: 1.1;
  margin-bottom: 8px;
  letter-spacing: -0.01em;
}
.heading em {
  font-style: italic;
  color: var(--gold2);
}
.subheading {
  font-size: 13px;
  color: var(--muted);
  letter-spacing: 0.02em;
  margin-bottom: 28px;
}

/* ── 提示条 ─────────────────────────────────── */
.error-banner, .success-banner {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 12px 14px;
  font-size: 12px;
  letter-spacing: 0.02em;
  margin-bottom: 20px;
  line-height: 1.5;
}
.error-banner {
  background: rgba(224,85,85,0.1);
  border: 1px solid rgba(224,85,85,0.35);
  color: #f08080;
}
.success-banner {
  background: rgba(52,211,153,0.1);
  border: 1px solid rgba(52,211,153,0.35);
  color: #34d399;
}
.dev-url {
  margin-top: 6px;
  font-size: 11px;
  word-break: break-all;
}
.dev-label {
  opacity: 0.7;
}
.dev-link {
  color: var(--gold);
  text-decoration: underline;
}
.btn-copy {
  display: inline-block;
  margin-left: 6px;
  padding: 1px 8px;
  font-size: 10px;
  background: rgba(255,255,255,0.15);
  border: 1px solid rgba(255,255,255,0.3);
  border-radius: 3px;
  color: inherit;
  cursor: pointer;
  vertical-align: middle;
}
.btn-copy:hover {
  background: rgba(255,255,255,0.25);
}

.err-enter-active, .err-leave-active { transition: all .2s ease; max-height: 200px; overflow: hidden; }
.err-enter-from, .err-leave-to { opacity: 0; max-height: 0; margin-bottom: 0; }

/* ── 表单 ─────────────────────────────────────── */
.field { margin-bottom: 20px; }

.field label {
  display: block;
  font-size: 11px;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: var(--muted);
  margin-bottom: 8px;
  transition: color 0.2s;
}
.field.focused label { color: var(--gold); }

.field input {
  width: 100%;
  background: var(--surface);
  border: 1px solid var(--border2);
  border-radius: 0;
  padding: 12px 14px;
  font-family: var(--font-sans);
  font-size: 14px;
  font-weight: 300;
  color: var(--text);
  outline: none;
  transition: border-color 0.2s, background 0.2s;
  -webkit-appearance: none;
}
.field input::placeholder { color: rgba(30,27,46,0.25); }
.field input:focus {
  border-color: var(--gold);
  background: var(--gold-dim);
}
.field input.input-err { border-color: var(--error); }

/* ── 提交按钮 ─────────────────────────────────── */
.btn-submit {
  width: 100%;
  padding: 14px;
  background: var(--gold);
  border: none;
  border-radius: 0;
  font-family: var(--font-sans);
  font-size: 12px;
  font-weight: 500;
  letter-spacing: 0.2em;
  text-transform: uppercase;
  color: #fff;
  cursor: pointer;
  transition: background 0.2s, opacity 0.2s, transform 0.1s;
  position: relative;
  overflow: hidden;
  margin-top: 4px;
}
.btn-submit:hover:not(:disabled) { background: var(--gold2); }
.btn-submit:active:not(:disabled) { transform: scale(0.99); opacity: 0.9; }
.btn-submit:disabled { opacity: 0.7; cursor: not-allowed; }

.btn-spinner {
  display: none;
  position: absolute;
  inset: 0;
  align-items: center;
  justify-content: center;
}
.btn-submit.loading .btn-text { opacity: 0; }
.btn-submit.loading .btn-spinner { display: flex; }
.btn-submit.loading { pointer-events: none; }

.spinner-ring {
  width: 18px; height: 18px;
  border: 2px solid rgba(0,0,0,0.2);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }

/* 水波纹 */
:deep(.btn-ripple) {
  position: absolute;
  border-radius: 50%;
  background: rgba(255,255,255,0.25);
  transform: scale(0);
  animation: ripple 0.5s linear;
  pointer-events: none;
}
@keyframes ripple { to { transform: scale(4); opacity: 0; } }

/* ── 卡片底部 ─────────────────────────────────── */
.card-footer {
  margin-top: 28px;
  text-align: center;
  font-size: 12px;
  color: var(--muted);
}
.card-footer a {
  color: var(--gold);
  text-decoration: none;
  transition: color 0.2s;
}
.card-footer a:hover { color: var(--gold2); }

/* ── 响应式 ───────────────────────────────────── */
@media (max-width: 480px) {
  .card { width: 100%; padding: 40px 24px 32px; margin: 16px; }
  .corner, .line-left, .line-right { display: none; }
}
</style>
