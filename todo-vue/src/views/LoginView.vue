<template>
  <div class="ln-root">

    <canvas ref="starCanvas" class="ln-stars" aria-hidden="true"></canvas>
    <div class="ln-nebula" aria-hidden="true"></div>

    <!-- 卡片 -->
    <div class="card" role="main">

      <!-- Logo：轨道环 -->
      <div class="logo-area">
        <div class="orbit" aria-hidden="true">
          <span class="orbit-ring r1"><i></i></span>
          <span class="orbit-ring r2"><i></i></span>
          <span class="orbit-core"></span>
        </div>
        <span class="logo-text">TASKS</span>
      </div>

      <p class="eyebrow">5vvvl · digital cosmos</p>

      <!-- 标题 -->
      <h1 class="heading">
        {{ mode === 'login' ? '欢迎回来' : '创建账户' }}
      </h1>
      <p class="subheading">
        {{ mode === 'login' ? '请输入您的凭据以继续' : '填写以下信息完成注册' }}
      </p>

      <!-- 全局错误 -->
      <Transition name="err">
        <div v-if="error" class="error-banner" role="alert">
          <svg width="14" height="14" viewBox="0 0 16 16" fill="currentColor" style="flex-shrink:0;margin-top:1px;">
            <path d="M8 1a7 7 0 1 0 0 14A7 7 0 0 0 8 1ZM0 8a8 8 0 1 1 16 0A8 8 0 0 1 0 8Zm7.28-3.03a.75.75 0 0 1 1.5.06l-.3 4.5a.45.45 0 0 1-.9 0ZM8 11a1 1 0 1 1 0 2 1 1 0 0 1 0-2Z"/>
          </svg>
          <span>{{ error }}</span>
        </div>
      </Transition>

      <!-- 微信登录（仅微信浏览器） -->
      <div v-if="isWeChat && wxAppId && !route.query.code" class="wx-section">
        <button
          type="button"
          class="btn-wx"
          :class="{ loading: wxLoading }"
          :disabled="wxLoading"
          @click="handleWechatLogin"
        >
          <svg class="wx-icon" viewBox="0 0 24 24" width="18" height="18" fill="currentColor">
            <path d="M8.691 2.188C3.891 2.188 0 5.476 0 9.53c0 2.212 1.17 4.203 3.002 5.55a.59.59 0 0 1 .213.665l-.39 1.48c-.019.07-.048.141-.048.213 0 .163.13.295.29.295a.326.326 0 0 0 .167-.054l1.903-1.114a.864.864 0 0 1 .717-.098 10.16 10.16 0 0 0 2.837.403c.276 0 .543-.027.811-.05-.857-2.578.157-4.972 1.932-6.446 1.703-1.415 3.882-1.98 5.853-1.838-.576-3.583-4.196-6.348-8.596-6.348zM5.785 5.991c.642 0 1.162.529 1.162 1.18a1.17 1.17 0 0 1-1.162 1.178A1.17 1.17 0 0 1 4.623 7.17c0-.651.52-1.18 1.162-1.18zm5.813 0c.642 0 1.162.529 1.162 1.18a1.17 1.17 0 0 1-1.162 1.178 1.17 1.17 0 0 1-1.162-1.178c0-.651.52-1.18 1.162-1.18zm5.34 2.867c-1.797-.052-3.746.512-5.28 1.786-1.72 1.428-2.687 3.72-1.78 6.22.742 2.043 2.89 3.323 4.884 3.323.384 0 .825-.05 1.214-.145a.656.656 0 0 1 .544.074l1.424.833a.242.242 0 0 0 .125.041c.121 0 .218-.1.218-.221 0-.054-.022-.107-.036-.16l-.292-1.106a.443.443 0 0 1 .16-.497C20.38 17.787 22 16.21 22 14.2c0-2.663-2.008-4.97-5.062-5.342zm-2.76 3.128c.477 0 .864.39.864.87a.867.867 0 0 1-.864.87.867.867 0 0 1-.864-.87c0-.48.387-.87.864-.87zm4.32 0c.478 0 .865.39.865.87a.867.867 0 0 1-.865.87.867.867 0 0 1-.864-.87c0-.48.387-.87.864-.87z"/>
          </svg>
          <span class="btn-wx-text">微信一键登录</span>
          <span class="btn-wx-spinner"><span class="spinner-ring-wx"></span></span>
        </button>
        <div class="wx-divider"><span>或使用账号密码</span></div>
      </div>

      <!-- OAuth 回调加载 -->
      <div v-if="isWeChat && route.query.code && wxLoading" class="wx-loading-msg">
        微信登录中...
      </div>

      <!-- 登录/注册 Tab -->
      <div class="tabs">
        <button
          :class="['tab', { active: mode === 'login' }]"
          type="button"
          @click="switchMode('login')"
        >登录</button>
        <button
          :class="['tab', { active: mode === 'register' }]"
          type="button"
          @click="switchMode('register')"
        >注册账号</button>
      </div>

      <form novalidate @submit.prevent="submit">

        <!-- 用户名 -->
        <div class="field" :class="{ focused: focusedField === 'username' }">
          <label for="ln-username">用户名</label>
          <input
            id="ln-username"
            v-model.trim="username"
            type="text"
            :class="{ 'input-err': fieldErrors.username }"
            autocomplete="username"
            autocorrect="off"
            autocapitalize="off"
            spellcheck="false"
            placeholder="至少 3 个字符"
            @focus="focusedField = 'username'"
            @blur="focusedField = ''; touchField('username')"
          />
          <p v-if="fieldErrors.username" class="field-err">{{ fieldErrors.username }}</p>
        </div>

        <!-- Email（仅注册） -->
        <Transition name="field-slide">
          <div v-if="mode === 'register'" class="field" :class="{ focused: focusedField === 'email' }">
            <label for="ln-email">电子邮箱</label>
            <input
              id="ln-email"
              v-model.trim="email"
              type="email"
              :class="{ 'input-err': fieldErrors.email }"
              autocomplete="email"
              spellcheck="false"
              placeholder="name@example.com"
              @focus="focusedField = 'email'"
              @blur="focusedField = ''; touchField('email')"
            />
            <p v-if="fieldErrors.email" class="field-err">{{ fieldErrors.email }}</p>
          </div>
        </Transition>

        <!-- 密码 -->
        <div class="field" :class="{ focused: focusedField === 'password' }">
          <div class="label-row">
            <label for="ln-password">密码</label>
            <RouterLink v-if="mode === 'login'" to="/forgot-password" class="forgot" tabindex="-1">忘记密码?</RouterLink>
          </div>
          <div class="pwd-wrap" :class="{ 'input-err': fieldErrors.password }">
            <input
              id="ln-password"
              v-model="password"
              :type="showPwd ? 'text' : 'password'"
              class="pwd-input"
              autocomplete="current-password"
              placeholder="••••••••"
              @focus="focusedField = 'password'"
              @blur="focusedField = ''; touchField('password')"
            />
            <span class="eye-toggle" @click="showPwd = !showPwd" :title="showPwd ? '隐藏密码' : '显示密码'">
              <svg v-if="!showPwd" viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.5">
                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/>
              </svg>
              <svg v-else viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.5">
                <path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19m-6.72-1.07a3 3 0 11-4.24-4.24"/>
                <line x1="1" y1="1" x2="23" y2="23"/>
              </svg>
            </span>
          </div>
          <p v-if="fieldErrors.password" class="field-err">{{ fieldErrors.password }}</p>

          <!-- 密码强度（仅注册） -->
          <Transition name="field-slide">
            <div v-if="mode === 'register' && password.length > 0" class="strength-row">
              <div class="strength-bars">
                <span v-for="i in 4" :key="i"
                      :class="['bar', strengthLevel >= i ? `bar-${strengthColor}` : '']"></span>
              </div>
              <span :class="`strength-text-${strengthColor}`">{{ strengthLabel }}</span>
            </div>
          </Transition>
        </div>

        <!-- 邀请码（仅注册） -->
        <Transition name="field-slide">
          <div v-if="mode === 'register'" class="field" :class="{ focused: focusedField === 'inviteCode' }">
            <label for="ln-invite">邀请码 <span style="opacity:.5;font-size:11px;">（若需要）</span></label>
            <input
              id="ln-invite"
              v-model.trim="inviteCode"
              type="text"
              autocomplete="off"
              autocapitalize="characters"
              spellcheck="false"
              placeholder="管理员提供的邀请码"
              @focus="focusedField = 'inviteCode'"
              @blur="focusedField = ''"
            />
          </div>
        </Transition>

        <!-- 提交 -->
        <button
          type="submit"
          class="btn-submit"
          :class="{ loading }"
          :disabled="loading"
        >
          <span class="btn-text">{{ mode === 'login' ? '登 录' : '注 册' }}</span>
          <span class="btn-spinner">
            <span class="spinner-ring"></span>
          </span>
        </button>

      </form>

      <!-- 切换模式 -->
      <p class="card-footer">
        {{ mode === 'login' ? '还没有账户?' : '已有账户?' }}
        <a href="#" @click.prevent="switchMode(mode === 'login' ? 'register' : 'login')">
          {{ mode === 'login' ? '立即注册' : '去登录' }}
        </a>
      </p>

    </div>
    <!-- /card -->

  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRouter, RouterLink, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router    = useRouter()
const route     = useRoute()
const authStore = useAuthStore()

const isWeChat  = /micromessenger/i.test(navigator.userAgent)
const wxAppId   = import.meta.env.VITE_WX_APP_ID as string | undefined
const wxLoading = ref(false)

const mode         = ref<'login' | 'register'>('login')
const loading      = ref(false)
const error        = ref('')
const showPwd      = ref(false)
const focusedField = ref('')

const username   = ref('')
const email      = ref('')
const password   = ref('')
const inviteCode = ref('')

const touched = ref({ username: false, email: false, password: false })

// ── 星空背景 ─────────────────────────────────────────
const starCanvas = ref<HTMLCanvasElement | null>(null)
let stopStars: (() => void) | null = null

function startStarfield(canvas: HTMLCanvasElement) {
  const ctx = canvas.getContext('2d')
  if (!ctx) return () => {}
  const dpr = Math.min(window.devicePixelRatio || 1, 2)
  let w = 0, h = 0, raf = 0
  const resize = () => {
    w = window.innerWidth
    h = window.innerHeight
    canvas.width = w * dpr
    canvas.height = h * dpr
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0)
  }
  resize()
  const colors = ['226, 236, 255', '226, 236, 255', '178, 204, 255', '255, 226, 186']
  const stars = Array.from({ length: 160 }, () => {
    const depth = [0.3, 0.6, 1][Math.floor(Math.random() * 3)]
    return {
      x: Math.random() * w,
      y: Math.random() * h,
      depth,
      size: (0.35 + Math.random() * 0.9) * (0.5 + depth),
      phase: Math.random() * Math.PI * 2,
      speed: 0.5 + Math.random() * 1.3,
      color: colors[Math.floor(Math.random() * colors.length)]
    }
  })
  const reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches
  let t = Math.random() * 4000
  const draw = () => {
    ctx.clearRect(0, 0, w, h)
    for (const s of stars) {
      s.x += s.depth * 0.016
      if (s.x > w + 3) s.x -= w + 6
      const tw = reduced ? 0.8 : 0.55 + 0.45 * Math.sin(t * 0.02 * s.speed + s.phase)
      const alpha = tw * (0.3 + 0.7 * s.depth)
      if (s.size > 1.1) {
        ctx.fillStyle = `rgba(${s.color}, ${alpha * 0.14})`
        ctx.beginPath()
        ctx.arc(s.x, s.y, s.size * 2.6, 0, Math.PI * 2)
        ctx.fill()
      }
      ctx.fillStyle = `rgba(${s.color}, ${alpha})`
      ctx.beginPath()
      ctx.arc(s.x, s.y, s.size, 0, Math.PI * 2)
      ctx.fill()
    }
  }
  const loop = () => { t++; draw(); raf = requestAnimationFrame(loop) }
  if (reduced) { draw() } else { loop() }
  const onResize = () => { resize(); if (reduced) draw() }
  window.addEventListener('resize', onResize)
  return () => {
    cancelAnimationFrame(raf)
    window.removeEventListener('resize', onResize)
  }
}

watch(starCanvas, (el) => {
  stopStars?.()
  stopStars = el ? startStarfield(el) : null
})
onUnmounted(() => { stopStars?.(); stopStars = null })

// ── 密码强度 ─────────────────────────────────────────
const strengthLevel = computed(() => {
  const p = password.value
  if (!p.length) return 0
  let s = 0
  if (p.length >= 8)           s++
  if (/[A-Z]/.test(p))        s++
  if (/[0-9]/.test(p))        s++
  if (/[^A-Za-z0-9]/.test(p)) s++
  return s
})
const strengthColor = computed(() => ['', 'red', 'orange', 'yellow', 'green'][strengthLevel.value] || 'red')
const strengthLabel = computed(() => ['', '太弱', '一般', '较强', '强'][strengthLevel.value] || '')

// ── 字段验证 ──────────────────────────────────────────
const fieldErrors = computed(() => {
  const e: Record<string, string> = {}
  if (touched.value.username) {
    if (!username.value)                e.username = '用户名不能为空'
    else if (username.value.length < 3) e.username = '用户名至少需要 3 个字符'
  }
  if (mode.value === 'register' && touched.value.email) {
    if (!email.value)                   e.email = '电子邮箱不能为空'
    else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.value)) e.email = '邮箱格式不正确'
  }
  if (touched.value.password) {
    if (!password.value)                e.password = '密码不能为空'
    else if (password.value.length < 6) e.password = '密码至少需要 6 位'
  }
  return e
})

function touchField(f: 'username' | 'email' | 'password') {
  touched.value[f] = true
}

function switchMode(m: 'login' | 'register') {
  mode.value   = m
  error.value  = ''
  inviteCode.value = ''
  touched.value = { username: false, email: false, password: false }
}

function validate(): string {
  touched.value = { username: true, email: true, password: true }
  if (!username.value || username.value.length < 3) return '用户名至少需要 3 个字符'
  if (mode.value === 'register') {
    if (!email.value || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.value)) return '请输入有效的电子邮箱'
  }
  if (!password.value || password.value.length < 6) return '密码至少需要 6 位'
  return ''
}

function submit() {
  error.value = validate()
  if (error.value) return
  loading.value = true
  const p = mode.value === 'login'
    ? authStore.login({ username: username.value, password: password.value })
    : authStore.register({
        username: username.value, email: email.value, password: password.value,
        inviteCode: inviteCode.value || undefined,
      })
  p.then(() => router.push('/'))
   .catch((e: unknown) => { error.value = e instanceof Error ? e.message : '网络错误，请稍后重试' })
   .finally(() => { loading.value = false })
}

// ── 微信 OAuth ──────────────────────────────────────────
function handleWechatLogin() {
  if (!wxAppId) {
    error.value = '未配置微信 AppId'
    return
  }
  wxLoading.value = true
  const redirectUri = encodeURIComponent(window.location.href.split('?')[0])
  window.location.href = `https://open.weixin.qq.com/connect/oauth2/authorize?appid=${wxAppId}&redirect_uri=${redirectUri}&response_type=code&scope=snsapi_userinfo&state=STATE#wechat_redirect`
}

onMounted(async () => {
  const code = route.query.code as string | undefined
  if (!code) return
  wxLoading.value = true
  try {
    await authStore.loginByWechatMp(code)
    router.replace({ path: '/', query: {} })
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : '微信登录失败'
  } finally {
    wxLoading.value = false
  }
})
</script>

<style scoped>
/* ── 深空观测站 · 青 ─────────────────────────────── */
.ln-root {
  --ac:       #67e8f9;
  --ac-deep:  #22d3ee;
  --ac-soft:  rgba(103, 232, 249, 0.13);
  --ac-line:  rgba(103, 232, 249, 0.45);
  --txt:      #eef2ff;
  --muted:    rgba(226, 232, 255, 0.45);
  --faint:    rgba(226, 232, 255, 0.25);
  --bd:       rgba(255, 255, 255, 0.08);
  --bd2:      rgba(255, 255, 255, 0.14);
  --error:    #f87171;
  --font-sans: var(--font-ui, system-ui, sans-serif);

  min-height: 100vh;
  background: radial-gradient(ellipse 90% 65% at 50% -12%, #131c38 0%, #080c1c 48%, #02030a 100%);
  color: var(--txt);
  font-family: var(--font-sans);
  font-weight: 400;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.ln-stars {
  position: fixed;
  inset: 0;
  z-index: 0;
  pointer-events: none;
}

.ln-nebula {
  position: fixed;
  inset: 0;
  z-index: 0;
  pointer-events: none;
  background:
    radial-gradient(ellipse 55% 45% at 16% 24%, rgba(74, 98, 192, 0.14) 0%, transparent 65%),
    radial-gradient(ellipse 45% 40% at 86% 14%, rgba(56, 150, 200, 0.1) 0%, transparent 65%),
    radial-gradient(ellipse 60% 45% at 55% 95%, rgba(38, 132, 168, 0.09) 0%, transparent 65%);
}

/* ── 卡片 ─────────────────────────────────────── */
.card {
  position: relative;
  z-index: 1;
  width: 420px;
  background: rgba(10, 14, 30, 0.66);
  backdrop-filter: blur(18px);
  -webkit-backdrop-filter: blur(18px);
  border: 1px solid var(--bd);
  border-radius: 16px;
  padding: 48px 44px 40px;
  box-shadow: 0 32px 80px -24px rgba(0, 0, 0, 0.7);
  animation: fadeUp 0.7s cubic-bezier(0.22, 1, 0.36, 1) both;
}

.card::before {
  content: '';
  position: absolute;
  top: 0; left: 36px; right: 36px;
  height: 1px;
  background: linear-gradient(90deg, transparent, var(--ac-line), transparent);
  opacity: 0.6;
}

@keyframes fadeUp {
  from { opacity: 0; transform: translateY(20px); }
  to   { opacity: 1; transform: translateY(0); }
}

/* ── Logo：轨道环 ─────────────────────────────── */
.logo-area {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 28px;
}

.orbit {
  position: relative;
  width: 42px;
  height: 42px;
  flex-shrink: 0;
}
.orbit-ring {
  position: absolute;
  inset: 0;
  border: 1px solid rgba(255, 255, 255, 0.13);
  border-radius: 50%;
  animation: orbit-spin 16s linear infinite;
}
.orbit-ring i {
  position: absolute;
  top: -2.5px;
  left: 50%;
  width: 5px;
  height: 5px;
  margin-left: -2.5px;
  border-radius: 50%;
  background: var(--ac);
  box-shadow: 0 0 8px 2px rgba(103, 232, 249, 0.7);
}
.orbit-ring.r2 {
  inset: 8px;
  border-style: dashed;
  border-color: rgba(255, 255, 255, 0.18);
  animation: orbit-spin-rev 26s linear infinite;
}
.orbit-ring.r2 i {
  width: 4px;
  height: 4px;
  margin-left: -2px;
  top: auto;
  bottom: -2px;
  background: #c4a0ff;
  box-shadow: 0 0 6px 2px rgba(196, 160, 255, 0.6);
}
.orbit-core {
  position: absolute;
  inset: 0;
  margin: auto;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #e0f2fe;
  box-shadow: 0 0 14px 4px rgba(140, 190, 255, 0.5);
  animation: core-pulse 3.5s ease-in-out infinite;
}
@keyframes orbit-spin     { to { transform: rotate(360deg); } }
@keyframes orbit-spin-rev { to { transform: rotate(-360deg); } }
@keyframes core-pulse     { 0%, 100% { opacity: 0.7; } 50% { opacity: 1; } }

.logo-text {
  font-size: 16px;
  letter-spacing: 0.3em;
  font-weight: 500;
  color: var(--txt);
  text-transform: uppercase;
}

.eyebrow {
  margin: 0 0 14px;
  font-size: 10px;
  letter-spacing: 0.5em;
  text-transform: uppercase;
  color: rgba(125, 211, 252, 0.45);
}

/* ── 标题 ─────────────────────────────────────── */
.heading {
  font-size: 32px;
  font-weight: 700;
  line-height: 1.15;
  letter-spacing: -0.01em;
  margin-bottom: 8px;
  background: linear-gradient(to bottom, #ffffff, #e0f2fe 55%, rgba(125, 211, 252, 0.75));
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}
.subheading {
  font-size: 13px;
  color: var(--muted);
  letter-spacing: 0.02em;
  margin-bottom: 26px;
}

/* ── 错误提示 ─────────────────────────────────── */
.error-banner {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 10px 14px;
  background: rgba(248, 113, 113, 0.08);
  border: 1px solid rgba(248, 113, 113, 0.3);
  border-radius: 10px;
  color: #fca5a5;
  font-size: 12px;
  letter-spacing: 0.02em;
  margin-bottom: 20px;
  line-height: 1.5;
}
.err-enter-active, .err-leave-active { transition: all .2s ease; max-height: 80px; overflow: hidden; }
.err-enter-from, .err-leave-to { opacity: 0; max-height: 0; margin-bottom: 0; }

/* ── Tabs ─────────────────────────────────────── */
.tabs {
  display: flex;
  gap: 0;
  margin-bottom: 26px;
  border-bottom: 1px solid var(--bd);
}
.tab {
  flex: 1;
  background: none;
  border: none;
  border-bottom: 1px solid transparent;
  margin-bottom: -1px;
  padding: 8px 0 10px;
  font-family: var(--font-sans);
  font-size: 12px;
  font-weight: 500;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: var(--muted);
  cursor: pointer;
  transition: color 0.2s, border-color 0.2s;
}
.tab:hover { color: var(--txt); }
.tab.active {
  color: var(--ac);
  border-bottom-color: var(--ac);
}

/* ── 表单字段 ─────────────────────────────────── */
.field { margin-bottom: 18px; }

.field label {
  display: block;
  font-size: 11px;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: var(--muted);
  margin-bottom: 8px;
  transition: color 0.2s;
}
.field.focused label { color: var(--ac); }

.field input {
  width: 100%;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid var(--bd2);
  border-radius: 10px;
  padding: 12px 14px;
  font-family: var(--font-sans);
  font-size: 14px;
  font-weight: 300;
  color: var(--txt);
  outline: none;
  transition: border-color 0.2s, background 0.2s, box-shadow 0.2s;
  -webkit-appearance: none;
}
.field input::placeholder { color: var(--faint); }
.field input:focus {
  border-color: var(--ac-line);
  background: var(--ac-soft);
  box-shadow: 0 0 0 3px rgba(103, 232, 249, 0.08);
}
.field input.input-err { border-color: var(--error); }

.label-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}
.label-row label { margin-bottom: 0; }

.forgot {
  font-size: 11px;
  color: var(--muted);
  text-decoration: none;
  letter-spacing: 0.04em;
  transition: color 0.2s;
}
.forgot:hover { color: var(--ac); }

/* 密码框 */
.pwd-wrap {
  position: relative;
}
.pwd-input {
  width: 100%;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid var(--bd2);
  border-radius: 10px;
  padding: 12px 40px 12px 14px;
  font-family: var(--font-sans);
  font-size: 14px;
  font-weight: 300;
  color: var(--txt);
  outline: none;
  transition: border-color 0.2s, background 0.2s, box-shadow 0.2s;
  -webkit-appearance: none;
}
.pwd-input::placeholder { color: var(--faint); }
.pwd-input:focus {
  border-color: var(--ac-line);
  background: var(--ac-soft);
  box-shadow: 0 0 0 3px rgba(103, 232, 249, 0.08);
}
.pwd-wrap.input-err .pwd-input { border-color: var(--error); }

.eye-toggle {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--muted);
  cursor: pointer;
  transition: color 0.2s;
  display: flex;
  align-items: center;
  user-select: none;
}
.eye-toggle:hover { color: var(--ac); }

.field-err {
  margin: 5px 0 0;
  font-size: 11px;
  color: var(--error);
  letter-spacing: 0.02em;
}

/* 密码强度 */
.strength-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 8px;
}
.strength-bars { display: flex; gap: 4px; }
.bar {
  width: 34px; height: 2px;
  border-radius: 1px;
  background: var(--bd2);
  transition: background 0.2s;
}
.bar-red    { background: var(--error); }
.bar-orange { background: #fbbf24; }
.bar-yellow { background: #fde047; }
.bar-green  { background: var(--ac); }
.strength-text-red    { font-size: 11px; color: var(--error); }
.strength-text-orange { font-size: 11px; color: #fbbf24; }
.strength-text-yellow { font-size: 11px; color: #fde047; }
.strength-text-green  { font-size: 11px; color: var(--ac); }

/* 字段滑入动画 */
.field-slide-enter-active, .field-slide-leave-active {
  transition: all .22s ease;
  overflow: hidden;
}
.field-slide-enter-from, .field-slide-leave-to {
  opacity: 0; max-height: 0; margin-bottom: 0;
}
.field-slide-enter-to, .field-slide-leave-from {
  max-height: 90px;
}

/* ── 提交按钮 ─────────────────────────────────── */
.btn-submit {
  width: 100%;
  padding: 14px;
  background: linear-gradient(135deg, var(--ac-deep), #3b82f6);
  border: none;
  border-radius: 10px;
  font-family: var(--font-sans);
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.2em;
  text-transform: uppercase;
  color: #03121d;
  cursor: pointer;
  transition: box-shadow 0.25s, filter 0.2s, transform 0.1s;
  position: relative;
  overflow: hidden;
  margin-top: 4px;
}
.btn-submit:hover:not(:disabled) {
  filter: brightness(1.08);
  box-shadow: 0 8px 28px -6px rgba(34, 211, 238, 0.45);
}
.btn-submit:active:not(:disabled) { transform: scale(0.99); }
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
  border: 2px solid rgba(3, 18, 29, 0.25);
  border-top-color: #03121d;
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }

/* ── 卡片底部 ─────────────────────────────────── */
.card-footer {
  margin-top: 26px;
  text-align: center;
  font-size: 12px;
  color: var(--muted);
}
.card-footer a {
  color: var(--ac);
  text-decoration: none;
  margin-left: 4px;
  transition: color 0.2s;
}
.card-footer a:hover { color: #a5f3fc; }

/* ── 微信登录 ─────────────────────────────────── */
.wx-section { margin-bottom: 24px; }

.btn-wx {
  width: 100%;
  padding: 12px;
  background: #07C160;
  border: none;
  border-radius: 10px;
  font-family: var(--font-sans);
  font-size: 13px;
  font-weight: 400;
  color: #fff;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: background 0.2s, opacity 0.2s;
  position: relative;
  overflow: hidden;
}
.btn-wx:hover:not(:disabled) { background: #06AD56; }
.btn-wx:disabled { opacity: 0.7; cursor: not-allowed; }
.btn-wx.loading .btn-wx-text, .btn-wx.loading .wx-icon { opacity: 0; }
.btn-wx.loading .btn-wx-spinner { display: flex; }
.btn-wx-spinner {
  display: none;
  position: absolute; inset: 0;
  align-items: center; justify-content: center;
}
.spinner-ring-wx {
  width: 18px; height: 18px;
  border: 2px solid rgba(255,255,255,0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}

.wx-divider {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 16px;
}
.wx-divider::before, .wx-divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: var(--bd);
}
.wx-divider span {
  font-size: 11px;
  color: var(--muted);
  letter-spacing: 0.06em;
}

.wx-loading-msg {
  text-align: center;
  padding: 20px 0;
  font-size: 14px;
  color: var(--muted);
}

/* ── 响应式 ───────────────────────────────────── */
@media (max-width: 480px) {
  .card { width: 100%; padding: 40px 24px 32px; margin: 16px; }
}
</style>
