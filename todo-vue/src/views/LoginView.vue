<template>
  <main class="login-page">
    <picture v-if="!backgroundFailed" class="scene" aria-hidden="true">
      <source :srcset="backgroundAvif" type="image/avif">
      <img
        :src="backgroundWebp"
        alt=""
        fetchpriority="high"
        decoding="async"
        @error="backgroundFailed = true"
      >
    </picture>
    <div class="scene-shade" aria-hidden="true"></div>

    <header class="topbar">
      <a class="brand" href="https://5vvvl.top" aria-label="5V 门户">
        <span class="brand-mark">5V</span>
        <span>5V / toDo</span>
      </a>
      <a class="portal-link" href="https://5vvvl.top">
        返回门户 <span aria-hidden="true">›</span>
      </a>
    </header>

    <section class="hero-copy" aria-labelledby="login-slogan">
      <span class="spark" aria-hidden="true"></span>
      <h1 id="login-slogan">今天，也向前一步。</h1>
      <span class="hero-stroke" aria-hidden="true"></span>
    </section>

    <section class="account-panel-shell" aria-label="账号入口">
      <div class="scroll-seal" aria-hidden="true">
        <span class="scroll-paper"></span>
        <span class="seal-knot">修</span>
      </div>

      <div class="account-panel">
        <div class="panel-progress" aria-hidden="true">
          <span class="progress-bolt">ϟ</span>
          <span class="progress-track"><i></i><i></i><i></i></span>
        </div>

        <div class="panel-content">
        <header class="panel-heading">
          <p>{{ mode === 'login' ? 'WELCOME BACK' : 'BEGIN YOUR JOURNEY' }}</p>
          <h2>{{ mode === 'login' ? '登录你的修行计划' : '建立你的修行计划' }}</h2>
          <span aria-hidden="true"></span>
        </header>

        <Transition name="notice">
          <div v-if="error" class="error-banner" role="alert">
            <span aria-hidden="true">!</span>{{ error }}
          </div>
        </Transition>

        <form novalidate @submit.prevent="submit">
          <div class="field">
            <label for="login-username">账号</label>
            <div class="input-shell" :class="{ invalid: fieldErrors.username }">
              <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M20 21a8 8 0 0 0-16 0M12 13a5 5 0 1 0 0-10 5 5 0 0 0 0 10Z"/></svg>
              <input
                id="login-username"
                v-model.trim="username"
                type="text"
                autocomplete="username"
                autocorrect="off"
                autocapitalize="off"
                spellcheck="false"
                placeholder="请输入账号"
                @blur="touchField('username')"
              >
            </div>
            <p v-if="fieldErrors.username" class="field-error">{{ fieldErrors.username }}</p>
          </div>

          <Transition name="field-slide">
            <div v-if="mode === 'register'" class="field">
              <label for="login-email">电子邮箱</label>
              <div class="input-shell" :class="{ invalid: fieldErrors.email }">
                <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 5h18v14H3zM3 7l9 7 9-7"/></svg>
                <input
                  id="login-email"
                  v-model.trim="email"
                  type="email"
                  autocomplete="email"
                  spellcheck="false"
                  placeholder="name@example.com"
                  @blur="touchField('email')"
                >
              </div>
              <p v-if="fieldErrors.email" class="field-error">{{ fieldErrors.email }}</p>
            </div>
          </Transition>

          <div class="field">
            <label for="login-password">密码</label>
            <div class="input-shell password-shell" :class="{ invalid: fieldErrors.password }">
              <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M6 10h12v11H6zM8 10V7a4 4 0 0 1 8 0v3M12 14v3"/></svg>
              <input
                id="login-password"
                v-model="password"
                :type="showPwd ? 'text' : 'password'"
                :autocomplete="mode === 'login' ? 'current-password' : 'new-password'"
                placeholder="请输入密码"
                @blur="touchField('password')"
              >
              <button
                type="button"
                class="eye-toggle"
                :aria-label="showPwd ? '隐藏密码' : '显示密码'"
                :aria-pressed="showPwd"
                @click="showPwd = !showPwd"
              >
                <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M2 12s3.5-6 10-6 10 6 10 6-3.5 6-10 6S2 12 2 12Z"/><circle cx="12" cy="12" r="3"/></svg>
              </button>
              <span class="focus-bolt" aria-hidden="true">ϟ</span>
            </div>
            <p v-if="fieldErrors.password" class="field-error">{{ fieldErrors.password }}</p>
            <Transition name="field-slide">
              <div v-if="mode === 'register' && password" class="strength-row">
                <span class="strength-bars">
                  <i v-for="i in 4" :key="i" :class="{ active: strengthLevel >= i }"></i>
                </span>
                {{ strengthLabel }}
              </div>
            </Transition>
          </div>

          <Transition name="field-slide">
            <div v-if="mode === 'register'" class="field">
              <label for="login-invite">邀请码 <small>选填</small></label>
              <div class="input-shell">
                <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 8h16v12H4zM12 8v12M4 13h16M8 8c-3 0-3-4-1-4 3 0 5 4 5 4s2-4 5-4c2 0 2 4-1 4"/></svg>
                <input
                  id="login-invite"
                  v-model.trim="inviteCode"
                  type="text"
                  autocomplete="off"
                  autocapitalize="characters"
                  spellcheck="false"
                  placeholder="管理员提供的邀请码"
                >
              </div>
            </div>
          </Transition>

          <div v-if="mode === 'login'" class="form-options">
            <label class="remember-option" title="账号会保持登录，直到令牌到期或主动退出">
              <input type="checkbox" checked disabled>
              <span aria-hidden="true"></span>记住我
            </label>
            <RouterLink to="/forgot-password">忘记密码？</RouterLink>
          </div>

          <button type="submit" class="submit-button" :disabled="loading">
            <span>{{ loading ? '正在验证…' : mode === 'login' ? '开始今天的修行' : '建立修行档案' }}</span>
          </button>
        </form>

        <div class="security-note">
          <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 2 4 5v6c0 5 3.4 9 8 11 4.6-2 8-6 8-11V5l-8-3Zm0 5v10m-3-4 3 3 3-3"/></svg>
          安全登录 · 账号由 5VVVL 统一守护
        </div>

        <p class="mode-switch">
          {{ mode === 'login' ? '还没有账号？' : '已经有账号？' }}
          <button type="button" @click="switchMode(mode === 'login' ? 'register' : 'login')">
            {{ mode === 'login' ? '创建修行档案' : '返回登录' }}
          </button>
        </p>
        </div>
      </div>
    </section>
  </main>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const backgroundAvif = 'https://img.5vvvl.top/todo/static/login/login-training-bg-v1.avif'
const backgroundWebp = 'https://img.5vvvl.top/todo/static/login/login-training-bg-v1.webp'

const router = useRouter()
const authStore = useAuthStore()
const mode = ref<'login' | 'register'>('login')
const loading = ref(false)
const error = ref('')
const showPwd = ref(false)
const backgroundFailed = ref(false)
const username = ref('')
const email = ref('')
const password = ref('')
const inviteCode = ref('')
const touched = ref({ username: false, email: false, password: false })

const strengthLevel = computed(() => {
  const value = password.value
  if (!value) return 0
  let score = 0
  if (value.length >= 8) score++
  if (/[A-Z]/.test(value)) score++
  if (/[0-9]/.test(value)) score++
  if (/[^A-Za-z0-9]/.test(value)) score++
  return score
})
const strengthLabel = computed(() => ['', '较弱', '一般', '较强', '强'][strengthLevel.value] || '较弱')

const fieldErrors = computed(() => {
  const errors: Record<string, string> = {}
  if (touched.value.username) {
    if (!username.value) errors.username = '账号不能为空'
    else if (username.value.length < 3) errors.username = '账号至少需要 3 个字符'
  }
  if (mode.value === 'register' && touched.value.email) {
    if (!email.value) errors.email = '电子邮箱不能为空'
    else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.value)) errors.email = '邮箱格式不正确'
  }
  if (touched.value.password) {
    if (!password.value) errors.password = '密码不能为空'
    else if (password.value.length < 6) errors.password = '密码至少需要 6 位'
  }
  return errors
})

function touchField(field: 'username' | 'email' | 'password') {
  touched.value[field] = true
}

function switchMode(nextMode: 'login' | 'register') {
  mode.value = nextMode
  error.value = ''
  inviteCode.value = ''
  touched.value = { username: false, email: false, password: false }
}

function validate(): string {
  touched.value = { username: true, email: true, password: true }
  if (!username.value || username.value.length < 3) return '账号至少需要 3 个字符'
  if (mode.value === 'register' && (!email.value || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.value))) return '请输入有效的电子邮箱'
  if (!password.value || password.value.length < 6) return '密码至少需要 6 位'
  return ''
}

function submit() {
  error.value = validate()
  if (error.value) return
  loading.value = true
  const request = mode.value === 'login'
    ? authStore.login({ username: username.value, password: password.value })
    : authStore.register({
        username: username.value,
        email: email.value,
        password: password.value,
        inviteCode: inviteCode.value || undefined,
      })
  request.then(() => router.push('/'))
    .catch((cause: unknown) => { error.value = cause instanceof Error ? cause.message : '网络错误，请稍后重试' })
    .finally(() => { loading.value = false })
}
</script>

<style scoped>
.login-page {
  --blue: #0758c9;
  --navy: #082b61;
  --paper: #fff8e6;
  --gold: #f6b52e;
  --red: #d84b35;
  position: relative;
  min-height: 100svh;
  overflow: hidden;
  color: var(--navy);
  background-color: #0758c9;
  font-family: "Noto Sans SC", "PingFang SC", "Microsoft YaHei", sans-serif;
}

.scene, .scene img, .scene-shade { position: absolute; inset: 0; width: 100%; height: 100%; }
.scene img { object-fit: cover; object-position: 50% 50%; }
.scene-shade { pointer-events: none; background: linear-gradient(90deg, rgba(2,34,91,.12), transparent 45%, rgba(2,34,91,.08)); }

.topbar {
  position: absolute;
  z-index: 3;
  top: clamp(24px, 4.1vw, 64px);
  left: clamp(25px, 3.2vw, 58px);
  right: clamp(25px, 4.1vw, 72px);
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.brand, .portal-link { color: white; text-decoration: none; text-shadow: 0 2px 8px rgba(0,31,87,.26); }
.brand { display: inline-flex; align-items: center; gap: 14px; font-size: clamp(19px, 1.55vw, 28px); font-weight: 900; letter-spacing: -.025em; }
.brand-mark { display: grid; place-items: center; width: 46px; height: 46px; border-radius: 50%; color: #1458b7; background: white; font-size: 19px; font-style: italic; letter-spacing: -.12em; box-shadow: 0 8px 24px rgba(2,41,102,.18); }
.portal-link { display: inline-flex; align-items: center; gap: 12px; font-size: 16px; font-weight: 750; }
.portal-link span { font-size: 32px; font-weight: 300; line-height: .6; transition: transform .18s ease; }
.portal-link:hover span { transform: translateX(4px); }

.hero-copy { position: absolute; z-index: 2; left: clamp(72px, 10vw, 184px); top: 22.5%; color: white; text-shadow: 0 7px 10px rgba(4,38,89,.34); }
.hero-copy h1 { margin: 0; font-size: clamp(42px, 4.5vw, 80px); font-weight: 950; line-height: 1.1; letter-spacing: .025em; white-space: nowrap; }
.spark { position: absolute; left: -28px; top: -58px; width: 20px; height: 44px; background: #ffd93e; clip-path: polygon(50% 0, 68% 36%, 100% 50%, 68% 64%, 50% 100%, 32% 64%, 0 50%, 32% 36%); filter: drop-shadow(0 3px 4px rgba(74,67,0,.2)); }
.hero-stroke { display: block; width: 145px; height: 13px; margin: 13px 0 0 3px; background: #ffd938; clip-path: polygon(0 38%, 100% 0, 96% 55%, 6% 100%); transform: rotate(-2deg); }

.account-panel-shell {
  position: absolute;
  z-index: 2;
  top: 18.3%;
  right: clamp(4.5%, 7.8vw, 150px);
  width: min(36.5vw, 590px);
  min-width: 490px;
  height: 76vh;
  min-height: 630px;
  max-height: 76vh;
}
.account-panel {
  position: relative;
  box-sizing: border-box;
  width: 100%;
  height: 100%;
  min-height: 0;
  max-height: none;
  background: var(--paper);
  border: 4px solid var(--navy);
  border-radius: 15px 15px 22px 15px;
  box-shadow: 0 18px 44px rgba(3,33,89,.22), inset 0 0 70px rgba(237,193,96,.11);
  clip-path: polygon(4% 0, 96% 0, 96% 1.5%, 100% 1.5%, 100% 96%, 97% 96%, 97% 100%, 3% 100%, 3% 98.5%, 0 98.5%, 0 3%, 2% 3%, 2% 1%);
}
.account-panel::before { content: ""; position: absolute; inset: 11px; pointer-events: none; border: 1px solid rgba(8,43,97,.36); clip-path: inherit; }
.panel-content { position: relative; z-index: 2; box-sizing: border-box; height: 100%; overflow-y: auto; padding: 100px 64px 26px; scrollbar-width: none; }
.panel-content::-webkit-scrollbar { display: none; }
.scroll-seal { position: absolute; z-index: 4; left: 50%; top: -64px; width: 142px; height: 142px; transform: translateX(-50%); border: 4px solid var(--navy); border-radius: 50%; background: rgba(255,248,230,.96); box-shadow: 0 7px 0 rgba(8,43,97,.12); }
.scroll-paper { position: absolute; left: 43px; top: 16px; width: 55px; height: 106px; border: 4px solid var(--navy); border-radius: 8px; background: linear-gradient(90deg, #e8c884, #fff1c3 50%, #dba861); transform: rotate(34deg); box-shadow: inset 0 0 0 5px rgba(166,76,37,.22); }
.seal-knot { position: absolute; z-index: 2; left: 43px; top: 62px; display: grid; place-items: center; width: 53px; height: 53px; border: 4px solid #a92e22; border-radius: 50%; color: #a92e22; background: #f3d87f; font: 900 25px/1 serif; transform: rotate(-9deg); }
.panel-progress { position: absolute; z-index: 3; top: 38px; right: 17px; bottom: 35px; width: 20px; }
.progress-bolt { display: block; color: var(--navy); font-size: 28px; font-weight: 900; transform: rotate(7deg); }
.progress-track { position: absolute; top: 46px; bottom: 0; left: 4px; width: 14px; border-radius: 9px; background: var(--gold); box-shadow: inset 0 0 0 2px rgba(255,255,255,.45); }
.progress-track i { display: block; height: 27%; margin-top: 7px; border-bottom: 1px solid rgba(255,255,255,.9); }

.panel-heading { text-align: center; }
.panel-heading p { margin: 0 0 5px; color: #9b7c4d; font: 800 9px/1.2 ui-monospace, monospace; letter-spacing: .2em; }
.panel-heading h2 { margin: 0; font-size: clamp(27px, 2vw, 37px); font-weight: 950; letter-spacing: -.035em; }
.panel-heading > span { display: block; width: 145px; height: 9px; margin: 14px auto 30px; background: var(--red); clip-path: polygon(8% 36%, 100% 0, 91% 62%, 0 100%); transform: rotate(-1deg); }
.field { margin-bottom: 20px; }
.field label { display: block; margin: 0 0 8px 2px; font-size: 15px; font-weight: 850; }
.field label small { color: #7b7468; font-weight: 600; }
.input-shell { position: relative; display: flex; align-items: center; height: 56px; border: 1.5px solid #536173; border-radius: 7px; background: rgba(255,255,255,.34); transition: border-color .16s, box-shadow .16s; }
.input-shell:focus-within { border: 3px solid var(--blue); box-shadow: 4px 5px 0 var(--navy); }
.input-shell.invalid { border-color: #be382c; }
.input-shell > svg { flex: 0 0 auto; width: 24px; height: 24px; margin-left: 17px; fill: none; stroke: #374454; stroke-width: 1.6; stroke-linecap: round; stroke-linejoin: round; }
.input-shell input { min-width: 0; width: 100%; height: 100%; padding: 0 16px; border: 0; outline: 0; color: var(--navy); background: transparent; font: 650 15px/1 inherit; }
.input-shell input::placeholder { color: #85858a; }
.password-shell input { padding-right: 50px; }
.eye-toggle { position: absolute; right: 12px; display: grid; place-items: center; width: 35px; height: 35px; padding: 0; border: 0; border-radius: 50%; background: transparent; cursor: pointer; }
.eye-toggle:hover { background: rgba(7,88,201,.08); }
.eye-toggle svg { width: 23px; fill: none; stroke: #46505e; stroke-width: 1.7; }
.focus-bolt { display: none; position: absolute; right: -11px; top: -27px; color: var(--blue); font-size: 30px; font-weight: 950; transform: rotate(14deg); }
.password-shell:focus-within .focus-bolt { display: block; }
.field-error { margin: 7px 2px 0; color: #b83329; font-size: 12px; font-weight: 700; }
.strength-row { display: flex; align-items: center; gap: 10px; margin-top: 9px; color: #6e6b63; font-size: 11px; }
.strength-bars { display: flex; gap: 4px; }
.strength-bars i { width: 29px; height: 4px; background: #d8cfba; }
.strength-bars i.active { background: var(--gold); }
.form-options { display: flex; align-items: center; justify-content: space-between; margin: -1px 0 27px; color: #535d69; font-size: 14px; }
.form-options a { color: var(--blue); font-weight: 800; text-decoration: none; }
.remember-option { display: inline-flex !important; align-items: center; gap: 8px; margin: 0 !important; font-weight: 600 !important; cursor: default; }
.remember-option input { position: absolute; opacity: 0; }
.remember-option span { position: relative; width: 20px; height: 20px; border: 1.5px solid #6c7580; border-radius: 2px; }
.remember-option span::after { content: ""; position: absolute; left: 6px; top: 2px; width: 6px; height: 11px; border: solid var(--blue); border-width: 0 2px 2px 0; transform: rotate(45deg); }
.submit-button { width: 100%; min-height: 63px; border: 3px solid var(--navy); border-radius: 4px; color: white; background: linear-gradient(180deg, #2876ed, #1262d4); box-shadow: 6px 7px 0 var(--navy); font: 900 20px/1 inherit; letter-spacing: .04em; cursor: pointer; transition: transform .15s, box-shadow .15s, filter .15s; clip-path: polygon(2% 0, 98% 0, 100% 13%, 100% 87%, 98% 100%, 2% 100%, 0 87%, 0 13%); }
.submit-button:hover:not(:disabled) { filter: brightness(1.08); transform: translateY(-2px); box-shadow: 6px 9px 0 var(--navy); }
.submit-button:active:not(:disabled) { transform: translate(3px,4px); box-shadow: 3px 3px 0 var(--navy); }
.submit-button:disabled { cursor: wait; opacity: .72; }
.security-note { display: flex; align-items: center; justify-content: center; gap: 11px; margin-top: 31px; color: #586371; font-size: 13px; font-weight: 700; }
.security-note svg { width: 25px; fill: none; stroke: #4c5b6d; stroke-width: 1.8; stroke-linejoin: round; }
.mode-switch { margin: 19px 0 0; text-align: center; color: #747166; font-size: 12px; }
.mode-switch button { padding: 0; border: 0; color: var(--blue); background: transparent; font: 800 12px/1 inherit; cursor: pointer; text-decoration: underline; text-underline-offset: 3px; }
.error-banner { display: flex; align-items: center; gap: 8px; margin: -15px 0 18px; padding: 9px 12px; border: 1px solid #c95245; border-radius: 5px; color: #9d2b21; background: #ffe1d4; font-size: 12px; font-weight: 750; }
.error-banner span { display: grid; place-items: center; width: 18px; height: 18px; border-radius: 50%; color: white; background: #b83b2e; }
.notice-enter-active, .notice-leave-active, .field-slide-enter-active, .field-slide-leave-active { transition: all .18s ease; }
.notice-enter-from, .notice-leave-to, .field-slide-enter-from, .field-slide-leave-to { opacity: 0; transform: translateY(-7px); }
button:focus-visible, a:focus-visible, input:focus-visible { outline: 3px solid #ffd83d; outline-offset: 3px; }

@media (max-width: 1050px) {
  .scene img { object-position: 37% 50%; }
  .scene-shade { background: rgba(3,42,104,.17); }
  .hero-copy { left: 6vw; top: 18%; }
  .hero-copy h1 { font-size: clamp(37px, 5.4vw, 58px); }
  .account-panel-shell { right: 4vw; min-width: 430px; width: 46vw; }
  .panel-content { padding-left: 48px; padding-right: 48px; }
}

@media (max-width: 760px) {
  .login-page { min-height: 100svh; overflow-y: auto; padding: 126px 18px 36px; }
  .scene, .scene-shade { position: fixed; }
  .scene img { object-position: 27% center; }
  .scene-shade { background: rgba(3,47,119,.34); }
  .topbar { position: fixed; top: 20px; left: 20px; right: 20px; }
  .brand { font-size: 19px; }
  .brand-mark { width: 40px; height: 40px; font-size: 16px; }
  .portal-link { font-size: 13px; }
  .portal-link span { font-size: 26px; }
  .hero-copy { position: relative; left: auto; top: auto; margin: 0 auto 88px; width: min(100%, 520px); text-align: center; }
  .hero-copy h1 { font-size: clamp(34px, 10vw, 52px); white-space: normal; }
  .hero-stroke { width: 120px; margin-left: auto; margin-right: auto; }
  .spark { left: 2%; top: -40px; transform: scale(.75); }
  .account-panel-shell { position: relative; top: auto; right: auto; width: min(100%, 520px); min-width: 0; height: auto; min-height: 0; max-height: none; margin: 0 auto; }
  .account-panel { height: auto; }
  .panel-content { height: auto; overflow: visible; padding: 94px 42px 30px clamp(24px, 7vw, 48px); }
  .panel-progress { bottom: 30px; }
}

@media (max-width: 420px) {
  .login-page { padding-left: 10px; padding-right: 10px; }
  .topbar { left: 15px; right: 15px; }
  .portal-link { gap: 5px; }
  .account-panel { border-width: 3px; }
  .scroll-seal { width: 122px; height: 122px; top: -56px; }
  .scroll-paper { left: 37px; top: 14px; width: 48px; height: 91px; }
  .seal-knot { left: 36px; top: 52px; width: 48px; height: 48px; }
  .panel-content { padding: 78px 42px 28px 24px; }
  .panel-heading h2 { font-size: 26px; }
  .panel-heading > span { margin-bottom: 25px; }
  .input-shell { height: 53px; }
  .submit-button { min-height: 58px; font-size: 18px; }
  .security-note { align-items: flex-start; font-size: 12px; text-align: center; }
}

@media (prefers-reduced-motion: reduce) {
  *, *::before, *::after { scroll-behavior: auto !important; transition-duration: .01ms !important; }
}
</style>
