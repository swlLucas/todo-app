// polyfill: Object.hasOwn (ES2022) — WeChat WebView 兼容
if (!(Object as any).hasOwn) {
  (Object as any).hasOwn = (obj: object, prop: PropertyKey) => Object.prototype.hasOwnProperty.call(obj, prop)
}

import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import 'bootstrap/dist/css/bootstrap.min.css'
import 'bootstrap-icons/font/bootstrap-icons.css'
import 'bootstrap'
import './styles/global.css'

createApp(App).use(createPinia()).use(router).mount('#app')
