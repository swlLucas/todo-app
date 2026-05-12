<template>
  <!-- Atmospheric gradient mesh -->
  <div class="ambient-glow" aria-hidden="true"></div>
  <canvas id="star-canvas" ref="canvasRef" aria-hidden="true"></canvas>
  <RouterView />
  <Teleport to="body">
    <ToastManager />
  </Teleport>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { RouterView } from 'vue-router'
import ToastManager from '@/components/ToastManager.vue'
import { useAuthStore } from '@/stores/auth'
import { useThemeStore } from '@/stores/theme'
import { startSync, stopSync } from '@/composables/useSync'

const canvasRef = ref<HTMLCanvasElement>()

let animationCleanup: (() => void) | null = null

function initAtmosphere() {
  const canvas = canvasRef.value!
  if (!canvas) return
  const ctx = canvas.getContext('2d')!
  let w = canvas.width  = window.innerWidth
  let h = canvas.height = window.innerHeight

  // ── Star field ──────────────────────────────
  interface Star { x: number; y: number; r: number; a: number; da: number; color: string }
  const COLORS = ['#c7d2fe', '#a5b4fc', '#818cf8', '#6366f1']
  const stars: Star[] = Array.from({ length: 180 }, () => ({
    x:  Math.random() * w,
    y:  Math.random() * h,
    r:  Math.random() * 1.2 + 0.1,
    a:  Math.random(),
    da: (Math.random() - 0.5) * 0.003,
    color: COLORS[Math.floor(Math.random() * COLORS.length)]
  }))

  // a few larger accent stars
  for (let i = 0; i < 6; i++) {
    stars.push({
      x: Math.random() * w, y: Math.random() * h,
      r: Math.random() * 2 + 1.5,
      a: Math.random(), da: (Math.random() - 0.5) * 0.002,
      color: '#4338ca'
    })
  }

  // ── Floating particles ──────────────────────
  interface Particle { x: number; y: number; r: number; dx: number; dy: number; a: number }
  const particles: Particle[] = Array.from({ length: 30 }, () => ({
    x: Math.random() * w,
    y: Math.random() * h,
    r: Math.random() * 1.5 + 0.5,
    dx: (Math.random() - 0.5) * 0.15,
    dy: (Math.random() - 0.5) * 0.15,
    a: Math.random() * 0.15 + 0.05
  }))

  let raf: number
  function draw() {
    ctx.clearRect(0, 0, w, h)

    // Draw stars
    for (const s of stars) {
      s.a += s.da
      if (s.a <= 0 || s.a >= 1) s.da *= -1
      ctx.globalAlpha = Math.max(0, Math.min(1, s.a)) * 0.7
      ctx.fillStyle = s.color
      ctx.beginPath()
      ctx.arc(s.x, s.y, s.r, 0, Math.PI * 2)
      ctx.fill()
    }

    // Draw floating particles
    ctx.globalAlpha = 1
    for (const p of particles) {
      p.x += p.dx
      p.y += p.dy
      if (p.x < 0 || p.x > w) p.dx *= -1
      if (p.y < 0 || p.y > h) p.dy *= -1

      ctx.globalAlpha = p.a
      ctx.fillStyle = '#818cf8'
      ctx.beginPath()
      ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2)
      ctx.fill()
    }

    // Connection lines between nearby particles
    for (let i = 0; i < particles.length; i++) {
      for (let j = i + 1; j < particles.length; j++) {
        const dx = particles[i].x - particles[j].x
        const dy = particles[i].y - particles[j].y
        const dist = Math.sqrt(dx * dx + dy * dy)
        if (dist < 120) {
          ctx.globalAlpha = (1 - dist / 120) * 0.08
          ctx.strokeStyle = '#6366f1'
          ctx.lineWidth = 0.5
          ctx.beginPath()
          ctx.moveTo(particles[i].x, particles[i].y)
          ctx.lineTo(particles[j].x, particles[j].y)
          ctx.stroke()
        }
      }
    }

    ctx.globalAlpha = 1
    raf = requestAnimationFrame(draw)
  }
  draw()

  function onResize() {
    w = canvas.width  = window.innerWidth
    h = canvas.height = window.innerHeight
    stars.forEach(s => { s.x = Math.random() * w; s.y = Math.random() * h })
    particles.forEach(p => { p.x = Math.random() * w; p.y = Math.random() * h })
  }
  window.addEventListener('resize', onResize)
  return () => { cancelAnimationFrame(raf); window.removeEventListener('resize', onResize) }
}

const authStore = useAuthStore()
const themeStore = useThemeStore()

onMounted(() => {
  themeStore.init()
  animationCleanup = initAtmosphere()
  if (authStore.isLoggedIn) startSync()
})

onUnmounted(() => {
  animationCleanup?.()
  stopSync()
})

watch(() => authStore.isLoggedIn, (loggedIn) => {
  if (loggedIn) startSync()
  else stopSync()
})
</script>

<style>
/* ── Ambient glow gradient mesh ──────────────── */
.ambient-glow {
  position: fixed;
  inset: 0;
  z-index: -1;
  pointer-events: none;
  background:
    radial-gradient(ellipse 50% 40% at 15% 20%, rgba(99,102,241,0.04) 0%, transparent 60%),
    radial-gradient(ellipse 40% 45% at 85% 80%, rgba(67,56,202,0.04) 0%, transparent 60%),
    radial-gradient(ellipse 30% 30% at 50% 100%, rgba(129,140,248,0.03) 0%, transparent 50%);
}

/* ── Page transition ─────────────────────────── */
@keyframes page-enter {
  from { opacity: 0; transform: translateY(12px); }
  to   { opacity: 1; transform: translateY(0); }
}
#app > div {
  animation: page-enter 0.5s cubic-bezier(0.22, 1, 0.36, 1) both;
}
</style>
