<template>
  <div class="ln-root">

    <!-- 环境装饰（不可交互） -->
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

      <!-- 标题 -->
      <h1 class="heading">
        {{ mode === 'login' ? '欢迎' : '创建' }}<em>{{ mode === 'login' ? '回来' : '账户' }}</em>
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
          @click="onBtnClick"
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
import { ref, computed, onMounted } from 'vue'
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

// 水波纹效果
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

/* 环境光晕 */
.ln-root::before {
  content: '';
  position: fixed; inset: 0;
  background:
    radial-gradient(ellipse 60% 50% at 20% 80%, var(--accent-glow) 0%, transparent 60%),
    radial-gradient(ellipse 50% 60% at 80% 20%, rgba(99,102,241,0.04) 0%, transparent 60%);
  pointer-events: none;
}

/* 噪点纹理 */
.ln-root::after {
  content: '';
  position: fixed; inset: 0;
  background-image: url("data:image/svg+xml,%3Csvg viewBox='0 0 256 256' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='n'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='0.9' numOctaves='4' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23n)' opacity='0.04'/%3E%3C/svg%3E");
  pointer-events: none;
  opacity: 0.25;
}

/* ── 角落装饰 ─────────────────────────────────── */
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

/* 顶部金线 */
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

/* ── 错误提示 ─────────────────────────────────── */
.error-banner {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 10px 14px;
  background: rgba(224,85,85,0.1);
  border: 1px solid rgba(224,85,85,0.35);
  color: #f08080;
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
  margin-bottom: 28px;
  border-bottom: 1px solid var(--border2);
}
.tab {
  flex: 1;
  background: none;
  border: none;
  border-bottom: 2px solid transparent;
  margin-bottom: -1px;
  padding: 8px 0 10px;
  font-family: var(--font-sans);
  font-size: 12px;
  font-weight: 400;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  color: var(--muted);
  cursor: pointer;
  transition: color 0.2s, border-color 0.2s;
}
.tab:hover { color: var(--text); }
.tab.active {
  color: var(--gold);
  border-bottom-color: var(--gold);
}

/* ── 表单字段 ─────────────────────────────────── */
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
.forgot:hover { color: var(--gold); }

/* 密码框 */
.pwd-wrap {
  position: relative;
}
.pwd-input {
  width: 100%;
  background: var(--surface);
  border: 1px solid var(--border2);
  border-radius: 0;
  padding: 12px 40px 12px 14px;
  font-family: var(--font-sans);
  font-size: 14px;
  font-weight: 300;
  color: var(--text);
  outline: none;
  transition: border-color 0.2s, background 0.2s;
  -webkit-appearance: none;
}
.pwd-input::placeholder { color: rgba(30,27,46,0.25); }
.pwd-input:focus {
  border-color: var(--gold);
  background: var(--gold-dim);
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
.eye-toggle:hover { color: var(--gold); }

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
  background: var(--border2);
  transition: background 0.2s;
}
.bar-red    { background: var(--error); }
.bar-orange { background: #d29922; }
.bar-yellow { background: #e3b341; }
.bar-green  { background: var(--gold); }
.strength-text-red    { font-size: 11px; color: var(--error); }
.strength-text-orange { font-size: 11px; color: #d29922; }
.strength-text-yellow { font-size: 11px; color: #e3b341; }
.strength-text-green  { font-size: 11px; color: var(--gold); }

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
  margin-left: 4px;
  transition: color 0.2s;
}
.card-footer a:hover { color: var(--gold2); }

/* ── 微信登录 ─────────────────────────────────── */
.wx-section { margin-bottom: 24px; }

.btn-wx {
  width: 100%;
  padding: 12px;
  background: #07C160;
  border: none;
  border-radius: 0;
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
  background: var(--border2);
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
  .corner, .line-left, .line-right { display: none; }
}
</style>
