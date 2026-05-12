<template>
  <div class="swagger-container" ref="containerRef"></div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { SwaggerUIBundle } from 'swagger-ui-dist'
import 'swagger-ui-dist/swagger-ui.css'

const containerRef = ref<HTMLElement>()

let instance: any = null

onMounted(() => {
  instance = SwaggerUIBundle({
    domNode: containerRef.value,
    url: '/api/v3/api-docs',
    layout: 'BaseLayout',
    defaultModelsExpandDepth: -1,
    docExpansion: 'list',
    filter: true,
    tryItOutEnabled: true,
    persistAuthorization: true,
    requestInterceptor: (req: any) => {
      // 自动注入 JWT token
      const raw = localStorage.getItem('todo_tokens')
      if (raw) {
        const tokens = JSON.parse(raw)
        if (tokens.accessToken) {
          req.headers.Authorization = `Bearer ${tokens.accessToken}`
        }
      }
      return req
    },
  })
})

onUnmounted(() => {
  instance = null
})
</script>

<style>
.swagger-container {
  height: calc(100vh - 20px);
}
.swagger-container > div {
  height: 100%;
}

/* 调整 Swagger UI 顶部栏与项目风格匹配 */
.swagger-ui .topbar { display: none; }
.swagger-ui .information-container.wrapper {
  background: transparent;
  padding: 8px 0 0;
}
.swagger-ui .info .title {
  font-family: var(--font-head, 'Inter');
}
.swagger-ui .scheme-container {
  background: transparent;
  box-shadow: none;
  padding: 8px 0;
}
</style>
