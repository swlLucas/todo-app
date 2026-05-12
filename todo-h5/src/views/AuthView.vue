<script setup lang="ts">
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'
import { ref, onMounted } from 'vue'

const auth = useAuthStore()
const router = useRouter()
const loading = ref(false)
const error = ref('')

const isWeChat = /micromessenger/i.test(navigator.userAgent)
const appId = 'wxd442ff3bf0f03c7b'
const activeTab = ref(isWeChat ? 'wechat' : 'password')

// --- password login ---
const username = ref('')
const password = ref('')

async function handlePasswordLogin() {
  if (!username.value.trim() || !password.value.trim()) {
    error.value = '请输入用户名和密码'
    return
  }
  loading.value = true
  error.value = ''
  try {
    await auth.login(username.value.trim(), password.value)
    router.replace('/')
  } catch (e: any) {
    error.value = e.message || '登录失败'
  } finally {
    loading.value = false
  }
}

// --- WeChat OAuth ---
async function handleWechatLogin() {
  if (!isWeChat) {
    error.value = '请在微信中打开此页面'
    return
  }
  const redirectUri = encodeURIComponent(window.location.href.split('?')[0])
  const scope = 'snsapi_userinfo'
  window.location.href = `https://open.weixin.qq.com/connect/oauth2/authorize?appid=${appId}&redirect_uri=${redirectUri}&response_type=code&scope=${scope}&state=STATE#wechat_redirect`
}

onMounted(async () => {
  const urlParams = new URLSearchParams(window.location.search)
  const code = urlParams.get('code')
  if (code) {
    loading.value = true
    error.value = ''
    try {
      await auth.loginByWechatMp(code)
      router.replace('/')
    } catch (e: any) {
      error.value = e.message || '登录失败'
    } finally {
      loading.value = false
    }
  }
})
</script>

<template>
  <div class="auth-page">
    <div class="auth-card">
      <h2>Todo 助手</h2>

      <van-tabs v-model:active="activeTab" style="margin-bottom:20px;">
        <van-tab title="微信登录" name="wechat" />
        <van-tab title="账号登录" name="password" />
      </van-tabs>

      <!-- 微信登录 -->
      <div v-if="activeTab === 'wechat'">
        <p class="desc">微信公众号授权登录</p>
        <van-button type="primary" block round :loading="loading" @click="handleWechatLogin">
          微信授权登录
        </van-button>
        <p v-if="!isWeChat" style="color:var(--warning);margin-top:8px;font-size:12px;">
          当前不在微信中，请切换到「账号登录」
        </p>
      </div>

      <!-- 账号登录 -->
      <div v-else>
        <van-field v-model="username" placeholder="用户名" />
        <van-field v-model="password" type="password" placeholder="密码" @keyup.enter="handlePasswordLogin" />
        <van-button type="primary" block round :loading="loading" @click="handlePasswordLogin" style="margin-top:16px;">
          登 录
        </van-button>
      </div>

      <p v-if="error" style="color:var(--danger);margin-top:12px;font-size:12px;">{{ error }}</p>
    </div>
  </div>
</template>
