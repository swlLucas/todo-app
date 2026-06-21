<template>
  <div style="min-height:100vh;">
    <div class="container-fluid py-4 px-4" style="max-width:880px;">
      <nav class="settings-head">
        <div>
          <div class="font-mono eyebrow">ACCOUNT</div>
          <h1>设置</h1>
        </div>
        <RouterLink to="/" class="btn btn-sm btn-outline-dark">
          <i class="bi bi-arrow-left me-1"></i>返回
        </RouterLink>
      </nav>

      <div class="settings-grid">
        <section class="panel">
          <div class="panel-title">
            <i class="bi bi-person-circle"></i>
            <span>账户信息</span>
          </div>
          <div class="identity-row">
            <div class="avatar">{{ initials }}</div>
            <div>
              <div class="username">{{ authStore.currentUser?.username }}</div>
              <div class="muted">{{ authStore.currentUser?.email || '未设置邮箱' }}</div>
            </div>
          </div>
        </section>

        <section class="panel">
          <div class="panel-title">
            <i class="bi bi-key"></i>
            <span>修改密码</span>
          </div>
          <form class="stack" @submit.prevent="submitPassword">
            <label>
              <span>原密码</span>
              <input v-model="oldPassword" type="password" class="form-control" autocomplete="current-password" />
            </label>
            <label>
              <span>新密码</span>
              <input v-model="newPassword" type="password" class="form-control" autocomplete="new-password" />
            </label>
            <label>
              <span>确认新密码</span>
              <input v-model="confirmPassword" type="password" class="form-control" autocomplete="new-password" />
            </label>
            <p v-if="passwordMsg" class="message" :class="{ error: passwordError }">{{ passwordMsg }}</p>
            <button class="btn btn-dark" :disabled="passwordSaving">
              <span v-if="passwordSaving" class="spinner-border spinner-border-sm me-1"></span>
              更新密码
            </button>
          </form>
        </section>

      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { authApi } from '@/api/auth'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const oldPassword = ref('')
const newPassword = ref('')
const confirmPassword = ref('')
const passwordSaving = ref(false)
const passwordMsg = ref('')
const passwordError = ref(false)

const initials = computed(() => (authStore.currentUser?.username || '?').charAt(0).toUpperCase())

async function submitPassword() {
  passwordMsg.value = ''
  passwordError.value = false
  if (!oldPassword.value || !newPassword.value) {
    passwordError.value = true
    passwordMsg.value = '请填写原密码和新密码'
    return
  }
  if (newPassword.value.length < 6) {
    passwordError.value = true
    passwordMsg.value = '新密码至少 6 位'
    return
  }
  if (newPassword.value !== confirmPassword.value) {
    passwordError.value = true
    passwordMsg.value = '两次输入的新密码不一致'
    return
  }
  passwordSaving.value = true
  try {
    await authApi.changePassword(oldPassword.value, newPassword.value)
    passwordMsg.value = '密码已更新，请重新登录'
    setTimeout(async () => {
      await authStore.logout()
      router.push('/login')
    }, 500)
  } catch (e) {
    passwordError.value = true
    passwordMsg.value = e instanceof Error ? e.message : '密码更新失败'
  } finally {
    passwordSaving.value = false
  }
}

</script>

<style scoped>
.font-mono { font-family: var(--font-mono) !important; }

.settings-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.eyebrow {
  color: var(--ink-3);
  font-size: 11px;
  letter-spacing: .14em;
}

h1 {
  margin: 0;
  color: var(--ink);
  font-family: var(--font-head);
  font-size: 28px;
  font-weight: 800;
}

.settings-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr);
  gap: 14px;
}

.panel {
  padding: 18px;
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
}

.panel-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
  color: var(--ink);
  font-weight: 700;
}

.panel-title i {
  color: var(--accent);
}

.identity-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  color: #fff;
  background: var(--ink-2);
  border-radius: 999px;
  font-weight: 800;
}

.username {
  color: var(--ink);
  font-weight: 700;
}

.muted {
  color: var(--ink-3);
  font-size: 13px;
}

.stack {
  display: grid;
  gap: 12px;
}

label span {
  display: block;
  margin-bottom: 6px;
  color: var(--ink-2);
  font-size: 12px;
}

.message {
  margin: 0;
  color: var(--accent);
  font-size: 13px;
}

.message.error {
  color: var(--red);
}
</style>
