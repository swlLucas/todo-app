import { createRouter, createWebHashHistory } from 'vue-router'
import { getTokens } from '../api/http'

const routes = [
  { path: '/', name: 'home', component: () => import('../views/HomeView.vue'), meta: { requiresAuth: true } },
  { path: '/stats', name: 'stats', component: () => import('../views/StatsView.vue'), meta: { requiresAuth: true } },
  { path: '/notifications', name: 'notifications', component: () => import('../views/NotificationView.vue'), meta: { requiresAuth: true } },
  { path: '/me', name: 'me', component: () => import('../views/MeView.vue'), meta: { requiresAuth: true } },
  { path: '/auth', name: 'auth', component: () => import('../views/AuthView.vue'), meta: { guest: true } },
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
})

router.beforeEach((to, _from, next) => {
  const tokens = getTokens()
  if (to.meta.requiresAuth && !tokens) {
    next('/auth')
  } else if (to.meta.guest && tokens) {
    next('/')
  } else {
    next()
  }
})

export default router
