<template>
  <main class="training-login">
    <div class="sky" aria-hidden="true">
      <span class="sun"></span>
      <span class="cloud cloud-one"></span>
      <span class="cloud cloud-two"></span>
      <span class="cloud cloud-three"></span>
      <span class="speed-line line-one"></span>
      <span class="speed-line line-two"></span>
      <span class="speed-line line-three"></span>
    </div>

    <section class="island-story" aria-label="今日修行计划">
      <div class="story-copy">
        <p class="story-kicker">TODO · ISLAND TRAINING LOG</p>
        <h1>把今天的事，<br><span>一件件完成。</span></h1>
        <p class="story-lead">整理任务、保持专注，让每一次打勾都成为新的修行进度。</p>
        <div class="training-stats" aria-hidden="true">
          <span><b>01</b> 登上小岛</span>
          <i></i>
          <span><b>02</b> 领取任务</span>
          <i></i>
          <span><b>03</b> 今日达成</span>
        </div>
      </div>

      <div class="floating-island" aria-hidden="true">
        <div class="island-top">
          <span class="palm palm-left"><i></i><b></b></span>
          <span class="palm palm-right"><i></i><b></b></span>
          <div class="training-hut">
            <span class="hut-roof"></span>
            <span class="hut-door"></span>
            <span class="hut-window"></span>
            <strong>TODO</strong>
          </div>
          <span class="flag"><i></i><b>✓</b></span>
        </div>
        <div class="island-rock"></div>
        <span class="island-shadow"></span>
      </div>
    </section>

    <section class="login-zone">
      <div class="paper-card">
        <span class="paper-tape tape-left" aria-hidden="true"></span>
        <span class="paper-tape tape-right" aria-hidden="true"></span>
        <div class="card-stamp" aria-hidden="true">修<br><small>TRAINING</small></div>

        <header class="card-header">
          <p>{{ mode === 'login' ? 'WELCOME BACK, TRAINEE!' : 'NEW TRAINEE RECORD' }}</p>
          <h2>{{ mode === 'login' ? '修行签到处' : '加入修行计划' }}</h2>
          <span>{{ mode === 'login' ? '填写通行凭据，继续今天的任务。' : '建立你的个人档案，开始第一项任务。' }}</span>
        </header>

        <Transition name="err">
          <div v-if="error" class="error-banner" role="alert">
            <strong>!</strong><span>{{ error }}</span>
          </div>
        </Transition>

        <div class="mode-tabs" role="tablist" aria-label="账户操作">
          <button type="button" :class="{ active: mode === 'login' }" @click="switchMode('login')">登录</button>
          <button type="button" :class="{ active: mode === 'register' }" @click="switchMode('register')">注册账号</button>
        </div>

        <form novalidate @submit.prevent="submit">
          <div class="field" :class="{ focused: focusedField === 'username' }">
            <label for="ln-username"><b>01</b> 用户名</label>
            <input
              id="ln-username"
              v-model.trim="username"
              type="text"
              :class="{ 'input-err': fieldErrors.username }"
              autocomplete="username"
              autocorrect="off"
              autocapitalize="off"
              spellcheck="false"
              placeholder="输入你的修行代号"
              @focus="focusedField = 'username'"
              @blur="focusedField = ''; touchField('username')"
            >
            <p v-if="fieldErrors.username" class="field-err">{{ fieldErrors.username }}</p>
          </div>

          <Transition name="field-slide">
            <div v-if="mode === 'register'" class="field" :class="{ focused: focusedField === 'email' }">
              <label for="ln-email"><b>02</b> 电子邮箱</label>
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
              >
              <p v-if="fieldErrors.email" class="field-err">{{ fieldErrors.email }}</p>
            </div>
          </Transition>

          <div class="field" :class="{ focused: focusedField === 'password' }">
            <div class="label-row">
              <label for="ln-password"><b>{{ mode === 'login' ? '02' : '03' }}</b> 密码</label>
              <RouterLink v-if="mode === 'login'" to="/forgot-password" class="forgot">忘记密码？</RouterLink>
            </div>
            <div class="password-wrap" :class="{ 'input-err': fieldErrors.password }">
              <input
                id="ln-password"
                v-model="password"
                :type="showPwd ? 'text' : 'password'"
                :autocomplete="mode === 'login' ? 'current-password' : 'new-password'"
                placeholder="至少 6 位密码"
                @focus="focusedField = 'password'"
                @blur="focusedField = ''; touchField('password')"
              >
              <button type="button" class="eye-toggle" :aria-label="showPwd ? '隐藏密码' : '显示密码'" @click="showPwd = !showPwd">
                {{ showPwd ? '隐藏' : '查看' }}
              </button>
            </div>
            <p v-if="fieldErrors.password" class="field-err">{{ fieldErrors.password }}</p>
            <Transition name="field-slide">
              <div v-if="mode === 'register' && password.length > 0" class="strength-row">
                <div class="strength-bars">
                  <span v-for="i in 4" :key="i" :class="['bar', strengthLevel >= i ? `bar-${strengthColor}` : '']"></span>
                </div>
                <span>{{ strengthLabel }}</span>
              </div>
            </Transition>
          </div>

          <Transition name="field-slide">
            <div v-if="mode === 'register'" class="field" :class="{ focused: focusedField === 'inviteCode' }">
              <label for="ln-invite"><b>04</b> 邀请码 <small>选填</small></label>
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
              >
            </div>
          </Transition>

          <button type="submit" class="submit-button" :class="{ loading }" :disabled="loading">
            <span>{{ mode === 'login' ? '开始今日修行' : '建立修行档案' }}</span>
            <i aria-hidden="true">→</i>
          </button>
        </form>

        <p class="card-footer">
          {{ mode === 'login' ? '还没有账户？' : '已经有账户？' }}
          <button type="button" @click="switchMode(mode === 'login' ? 'register' : 'login')">
            {{ mode === 'login' ? '立即注册' : '返回登录' }}
          </button>
        </p>
      </div>
    </section>
  </main>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter, RouterLink } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()
const mode = ref<'login' | 'register'>('login')
const loading = ref(false)
const error = ref('')
const showPwd = ref(false)
const focusedField = ref('')
const username = ref('')
const email = ref('')
const password = ref('')
const inviteCode = ref('')
const touched = ref({ username: false, email: false, password: false })

const strengthLevel = computed(() => {
  const p = password.value
  if (!p.length) return 0
  let s = 0
  if (p.length >= 8) s++
  if (/[A-Z]/.test(p)) s++
  if (/[0-9]/.test(p)) s++
  if (/[^A-Za-z0-9]/.test(p)) s++
  return s
})
const strengthColor = computed(() => ['', 'red', 'orange', 'yellow', 'green'][strengthLevel.value] || 'red')
const strengthLabel = computed(() => ['', '太弱', '一般', '较强', '强'][strengthLevel.value] || '')

const fieldErrors = computed(() => {
  const e: Record<string, string> = {}
  if (touched.value.username) {
    if (!username.value) e.username = '用户名不能为空'
    else if (username.value.length < 3) e.username = '用户名至少需要 3 个字符'
  }
  if (mode.value === 'register' && touched.value.email) {
    if (!email.value) e.email = '电子邮箱不能为空'
    else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.value)) e.email = '邮箱格式不正确'
  }
  if (touched.value.password) {
    if (!password.value) e.password = '密码不能为空'
    else if (password.value.length < 6) e.password = '密码至少需要 6 位'
  }
  return e
})

function touchField(f: 'username' | 'email' | 'password') {
  touched.value[f] = true
}

function switchMode(m: 'login' | 'register') {
  mode.value = m
  error.value = ''
  inviteCode.value = ''
  touched.value = { username: false, email: false, password: false }
}

function validate(): string {
  touched.value = { username: true, email: true, password: true }
  if (!username.value || username.value.length < 3) return '用户名至少需要 3 个字符'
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
    .catch((e: unknown) => { error.value = e instanceof Error ? e.message : '网络错误，请稍后重试' })
    .finally(() => { loading.value = false })
}
</script>

<style scoped>
.training-login {
  --ink: #25211c;
  --paper: #fff5d9;
  --orange: #f06a2a;
  --orange-dark: #bc3b1f;
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  display: grid;
  grid-template-columns: minmax(0, 1.25fr) minmax(390px, .75fr);
  color: var(--ink);
  background: linear-gradient(180deg, #72c9f4 0%, #a5e2f6 57%, #47afd3 58%, #1782ad 100%);
  font-family: "Noto Sans SC", "Microsoft YaHei", system-ui, sans-serif;
}

.sky { position: absolute; inset: 0; pointer-events: none; overflow: hidden; }
.sky::after {
  content: ""; position: absolute; inset: 58% 0 0;
  background: repeating-radial-gradient(ellipse at 30% 120%, rgba(255,255,255,.25) 0 2px, transparent 3px 21px);
  opacity: .32;
}
.sun { position: absolute; width: 390px; height: 390px; border-radius: 50%; left: 12%; top: -145px; background: rgba(255,237,156,.6); box-shadow: 0 0 90px rgba(255,242,164,.6); }
.cloud { position: absolute; height: 75px; width: 310px; border-radius: 60%; background: rgba(255,255,255,.78); filter: drop-shadow(0 16px 12px rgba(66,120,165,.12)); animation: cloud-drift 18s ease-in-out infinite alternate; }
.cloud::before, .cloud::after { content: ""; position: absolute; background: inherit; border-radius: 50%; }
.cloud::before { width: 130px; height: 130px; left: 45px; bottom: 2px; }
.cloud::after { width: 170px; height: 110px; right: 25px; bottom: 0; }
.cloud-one { left: -6%; top: 17%; transform: scale(.8); }
.cloud-two { left: 39%; top: 9%; transform: scale(.55); animation-delay: -8s; opacity: .75; }
.cloud-three { right: -7%; bottom: 18%; transform: scale(.75); animation-delay: -4s; opacity: .42; }
@keyframes cloud-drift { to { margin-left: 32px; } }

.speed-line { position: absolute; height: 2px; width: 180px; background: linear-gradient(90deg, transparent, rgba(255,255,255,.8), transparent); transform: rotate(-12deg); opacity: .5; }
.line-one { left: 5%; top: 44%; }.line-two { left: 48%; top: 31%; width: 110px; }.line-three { left: 34%; bottom: 24%; width: 140px; }

.island-story, .login-zone { position: relative; z-index: 1; }
.island-story { min-height: 100vh; padding: clamp(52px, 7vw, 100px) 4vw 40px 6vw; display: flex; flex-direction: column; justify-content: space-between; }
.story-copy { max-width: 690px; text-shadow: 0 2px rgba(255,255,255,.35); }
.story-kicker { display: inline-block; margin: 0 0 18px; padding: 7px 12px; border: 2px solid var(--ink); background: #ffd04a; font: 800 12px/1 monospace; letter-spacing: .13em; transform: rotate(-1deg); box-shadow: 4px 4px 0 var(--ink); }
.story-copy h1 { margin: 0; font-size: clamp(46px, 5.2vw, 86px); line-height: .98; letter-spacing: -.055em; font-weight: 950; }
.story-copy h1 span { color: #fff7d8; -webkit-text-stroke: 2px var(--ink); filter: drop-shadow(5px 5px 0 var(--orange)); }
.story-lead { width: min(520px, 80%); margin: 25px 0 0; font-size: 16px; line-height: 1.8; font-weight: 650; }
.training-stats { display: flex; align-items: center; gap: 12px; margin-top: 27px; font-size: 12px; font-weight: 800; }
.training-stats span { display: flex; align-items: center; gap: 6px; }.training-stats b { color: var(--orange-dark); font-family: monospace; }
.training-stats i { width: 34px; border-top: 2px dashed rgba(37,33,28,.5); }

.floating-island { position: relative; width: min(650px, 73vw); height: 300px; margin: -40px 0 -8px max(1vw, 20px); animation: island-float 5s ease-in-out infinite; }
.island-top { position: absolute; z-index: 2; left: 4%; right: 4%; bottom: 90px; height: 105px; border: 4px solid var(--ink); border-radius: 50%; background: radial-gradient(ellipse at 50% 25%, #b8db5e 0 35%, #6da43d 61%, #3f792f 100%); box-shadow: inset 0 -18px 0 rgba(49,102,48,.3); }
.island-rock { position: absolute; left: 12%; right: 12%; bottom: 13px; height: 145px; clip-path: polygon(0 0, 100% 0, 80% 72%, 58% 100%, 31% 82%); background: repeating-linear-gradient(112deg, #bd7a4c 0 18px, #955338 20px 36px); border-top: 3px solid var(--ink); filter: drop-shadow(0 14px 0 rgba(24,72,100,.24)); }
.island-shadow { position: absolute; bottom: 0; left: 24%; width: 52%; height: 20px; border-radius: 50%; background: rgba(10,62,92,.27); filter: blur(5px); }
.training-hut { position: absolute; left: 44%; bottom: 49%; width: 155px; height: 108px; border: 4px solid var(--ink); border-radius: 9px 9px 4px 4px; background: #f49b88; box-shadow: inset 0 -12px rgba(198,71,71,.18); }
.hut-roof { position: absolute; left: -20px; top: -40px; width: 190px; height: 53px; background: repeating-linear-gradient(180deg,#e74b35 0 9px,#a92f27 10px 12px); border: 4px solid var(--ink); clip-path: polygon(10% 100%, 23% 0, 78% 0, 96% 100%); }
.hut-door { position: absolute; width: 36px; height: 58px; right: 21px; bottom: 0; background: #50a8bc; border: 3px solid var(--ink); }
.hut-window { position: absolute; width: 38px; height: 31px; left: 20px; bottom: 28px; background: #fff0a8; border: 3px solid var(--ink); box-shadow: inset 17px 0 0 -15px var(--ink), inset 0 15px 0 -13px var(--ink); }
.training-hut strong { position: absolute; left: 24px; top: 10px; font: 950 13px/1 monospace; transform: rotate(-4deg); }
.palm { position: absolute; width: 8px; height: 112px; bottom: 50%; background: #795232; border: 2px solid var(--ink); border-radius: 50%; transform-origin: bottom; }
.palm-left { left: 28%; transform: rotate(-7deg); }.palm-right { right: 17%; transform: rotate(9deg) scale(.8); }
.palm i, .palm b { position: absolute; left: 50%; top: -5px; width: 82px; height: 32px; background: #3d9d46; border: 3px solid var(--ink); border-radius: 100% 10% 100% 10%; transform-origin: left center; }
.palm i { transform: rotate(-28deg); }.palm b { transform: rotate(145deg); }
.flag { position: absolute; left: 18%; bottom: 62%; height: 120px; border-left: 5px solid var(--ink); }.flag i { position: absolute; left: 0; top: 4px; width: 62px; height: 40px; background: #ffd447; border: 3px solid var(--ink); clip-path: polygon(0 0,100% 0,82% 50%,100% 100%,0 100%); }.flag b { position: absolute; left: 20px; top: 9px; z-index: 1; font-size: 23px; }
@keyframes island-float { 50% { transform: translateY(-9px) rotate(.3deg); } }

.login-zone { display: flex; align-items: center; justify-content: center; padding: 34px clamp(28px, 4vw, 76px) 34px 12px; background: linear-gradient(90deg, transparent, rgba(18,74,110,.16)); }
.paper-card { position: relative; width: min(440px, 100%); max-height: calc(100vh - 44px); overflow: auto; padding: 45px 44px 32px; background-color: var(--paper); background-image: linear-gradient(rgba(89,65,36,.045) 1px,transparent 1px), linear-gradient(90deg,rgba(89,65,36,.025) 1px,transparent 1px); background-size: 5px 5px; border: 3px solid var(--ink); box-shadow: 13px 14px 0 rgba(37,33,28,.9), 0 30px 60px rgba(11,62,94,.28); transform: rotate(.3deg); }
.paper-card::after { content: ""; position: absolute; inset: 9px; pointer-events: none; border: 1px dashed rgba(85,63,38,.24); }
.paper-tape { position: absolute; z-index: 2; top: -16px; width: 88px; height: 34px; background: rgba(255,217,98,.76); border: 1px solid rgba(94,71,31,.25); }
.tape-left { left: -24px; transform: rotate(-7deg); }.tape-right { right: -20px; transform: rotate(8deg); }
.card-stamp { position: absolute; z-index: 1; right: 35px; top: 42px; width: 68px; height: 68px; border: 3px double rgba(190,59,34,.7); color: rgba(190,59,34,.78); border-radius: 50%; text-align: center; font: 900 27px/30px serif; padding-top: 6px; transform: rotate(10deg); }
.card-stamp small { display: block; font: 700 7px/1 monospace; letter-spacing: .08em; }
.card-header { position: relative; z-index: 1; padding-right: 76px; }
.card-header p { margin: 0 0 7px; font: 800 10px/1 monospace; letter-spacing: .1em; color: var(--orange-dark); }
.card-header h2 { margin: 0 0 7px; font-size: 31px; line-height: 1.1; font-weight: 950; letter-spacing: -.04em; }.card-header span { color: #776a55; font-size: 12px; font-weight: 650; }
.mode-tabs { position: relative; z-index: 1; display: flex; gap: 7px; margin: 23px 0 21px; padding-bottom: 8px; border-bottom: 3px solid var(--ink); }
.mode-tabs button { flex: 1; padding: 10px 8px; border: 2px solid transparent; background: transparent; color: #756a57; font-weight: 900; cursor: pointer; }.mode-tabs button.active { color: var(--paper); background: var(--ink); border-color: var(--ink); clip-path: polygon(3% 0,100% 4%,97% 100%,0 95%); }
form, .card-footer, .error-banner { position: relative; z-index: 1; }
.field { margin-bottom: 17px; }.field label { display: block; margin-bottom: 6px; font-size: 12px; font-weight: 900; letter-spacing: .04em; }.field label b { display: inline-grid; place-items: center; width: 23px; height: 20px; margin-right: 5px; background: #ffd44e; border: 2px solid var(--ink); font: 900 9px/1 monospace; transform: rotate(-3deg); }.field label small { color: #82745e; font-weight: 600; }
.field input { box-sizing: border-box; width: 100%; height: 47px; padding: 0 13px; border: 2px solid var(--ink); border-radius: 2px; outline: none; color: var(--ink); background: rgba(255,255,255,.45); font: 650 14px/1 inherit; box-shadow: 4px 4px 0 rgba(37,33,28,.13); transition: transform .15s, box-shadow .15s, background .15s; }.field input::placeholder { color: #a09378; }.field input:focus { background: #fffdf3; box-shadow: 5px 5px 0 #f5ae35; transform: translate(-1px,-1px); }.field input.input-err, .password-wrap.input-err input { border-color: #b93327; }
.label-row { display: flex; align-items: center; justify-content: space-between; }.forgot { color: var(--orange-dark); font-size: 11px; font-weight: 800; text-decoration: underline 2px; text-underline-offset: 3px; }
.password-wrap { position: relative; }.password-wrap input { padding-right: 62px; }.eye-toggle { position: absolute; right: 8px; top: 8px; height: 31px; padding: 0 9px; border: 2px solid var(--ink); background: #fff0b5; color: var(--ink); font-size: 10px; font-weight: 900; cursor: pointer; }
.field-err { margin: 6px 0 0; color: #a92820; font-size: 11px; font-weight: 800; }
.strength-row { display: flex; align-items: center; gap: 8px; margin-top: 8px; color: #726652; font-size: 10px; font-weight: 800; }.strength-bars { display: flex; gap: 4px; }.bar { width: 28px; height: 4px; background: #d7c9aa; }.bar-red { background:#c94336}.bar-orange { background:#e98232}.bar-yellow { background:#e6b72c}.bar-green { background:#4d9a54}
.submit-button { width: 100%; min-height: 50px; margin-top: 5px; padding: 0 17px; display: flex; justify-content: space-between; align-items: center; border: 3px solid var(--ink); color: #fff9dc; background: var(--orange); box-shadow: 6px 6px 0 var(--ink); font: 950 14px/1 inherit; letter-spacing: .08em; cursor: pointer; transition: transform .15s, box-shadow .15s, background .15s; }.submit-button i { font-style: normal; font-size: 23px; }.submit-button:hover:not(:disabled) { background: #ff7b36; transform: translate(-2px,-2px); box-shadow: 8px 8px 0 var(--ink); }.submit-button:active:not(:disabled) { transform: translate(3px,3px); box-shadow: 2px 2px 0 var(--ink); }.submit-button:disabled { cursor: wait; opacity: .75; }.submit-button.loading i { animation: loading-run .7s ease-in-out infinite alternate; } @keyframes loading-run { to { transform: translateX(8px); } }
.card-footer { margin: 24px 0 0; text-align: center; color: #776b57; font-size: 12px; font-weight: 650; }.card-footer button { border: 0; padding: 0; background: transparent; color: var(--orange-dark); font-weight: 900; text-decoration: underline 2px; text-underline-offset: 3px; cursor: pointer; }
.error-banner { display: flex; gap: 9px; align-items: center; margin: 15px 0 -8px; padding: 10px 12px; color: #8f251d; border: 2px solid #a82e24; background: #ffd8c2; font-size: 11px; font-weight: 800; }.error-banner strong { display: grid; place-items: center; width: 20px; height: 20px; border-radius: 50%; color: white; background: #a82e24; }
.err-enter-active,.err-leave-active,.field-slide-enter-active,.field-slide-leave-active { transition: all .2s ease; }.err-enter-from,.err-leave-to,.field-slide-enter-from,.field-slide-leave-to { opacity:0; transform:translateY(-5px); }

@media (max-width: 1050px) {
  .training-login { grid-template-columns: 1fr 430px; }.story-copy h1 { font-size: 55px; }.floating-island { width: 560px; transform: translateX(-50px); }.training-stats { display: none; }
}
@media (max-width: 820px) {
  .training-login { display: block; min-height: 100svh; overflow: auto; }.island-story { position: absolute; inset: 0; min-height: 100%; padding: 30px; }.story-copy { display: none; }.floating-island { width: 520px; opacity: .42; position: absolute; left: -190px; bottom: -25px; }.login-zone { min-height: 100svh; padding: 24px; justify-content: center; background: rgba(61,145,184,.12); }.paper-card { max-height: none; }
}
@media (max-width: 500px) {
  .login-zone { padding: 20px 15px; }.paper-card { padding: 38px 25px 28px; box-shadow: 8px 9px 0 rgba(37,33,28,.9); }.card-stamp { right: 21px; top: 34px; transform: scale(.82) rotate(10deg); }.card-header { padding-right: 65px; }.card-header h2 { font-size: 27px; }
}
@media (prefers-reduced-motion: reduce) { .cloud,.floating-island,.submit-button.loading i { animation: none; } *,*::before,*::after { scroll-behavior: auto !important; } }
</style>
