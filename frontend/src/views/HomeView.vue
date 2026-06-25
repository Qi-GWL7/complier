<template>
  <div class="home-view neon-grid" @mousemove="onMouseMove">
    <!-- 电路纹路水印：LYJ 左下 -->
    <div class="circuit-lyj">
      <svg width="200" height="120" viewBox="0 0 200 120" style="position:absolute;bottom:-10px;left:-30px;">
        <path d="M 0 80 L 40 80 L 55 65 L 120 65" stroke="#ff6b8a" stroke-width="1.5" fill="none" opacity="0.3"/>
        <circle cx="40" cy="80" r="3" fill="#ff6b8a" opacity="0.5"/>
        <circle cx="55" cy="65" r="2" fill="#ff6b8a" opacity="0.4"/>
        <path d="M 120 65 L 140 65 L 140 55" stroke="#ff6b8a" stroke-width="1" fill="none" opacity="0.2" stroke-dasharray="3,3"/>
        <circle cx="120" cy="65" r="2.5" fill="#ff6b8a" opacity="0.35"/>
      </svg>
      <div class="circuit-text circuit-text-coral" style="font-size:72px;">LYJ</div>
      <div class="circuit-label" style="color:rgba(255,107,138,0.4);">CO-DESIGNER</div>
    </div>

    <!-- 电路纹路水印：WYQ 右上 -->
    <div class="circuit-wyq">
      <svg width="200" height="120" viewBox="0 0 200 120" style="position:absolute;top:-10px;right:-30px;">
        <path d="M 200 40 L 160 40 L 145 55 L 80 55" stroke="#4da6ff" stroke-width="1.5" fill="none" opacity="0.3"/>
        <circle cx="160" cy="40" r="3" fill="#4da6ff" opacity="0.5"/>
        <circle cx="145" cy="55" r="2" fill="#4da6ff" opacity="0.4"/>
        <path d="M 80 55 L 60 55 L 60 65" stroke="#4da6ff" stroke-width="1" fill="none" opacity="0.2" stroke-dasharray="3,3"/>
        <circle cx="80" cy="55" r="2.5" fill="#4da6ff" opacity="0.35"/>
      </svg>
      <div class="circuit-text circuit-text-electric" style="font-size:72px;">WYQ</div>
      <div class="circuit-label" style="color:rgba(77,166,255,0.4);">CO-DESIGNER</div>
    </div>

    <!-- 左 55 / 右 45 分屏 -->
    <div class="flex h-screen">
      <!-- 左侧内容区 -->
      <div class="w-[55%] flex items-center pl-[8%]">
        <div class="max-w-[440px]">
          <!-- Logo 区域 -->
          <div class="flex items-center gap-3 mb-6">
            <div class="w-14 h-14 rounded-full flex items-center justify-center"
                 style="background:rgba(255,107,138,0.1);box-shadow:0 0 20px rgba(255,107,138,0.15);">
              <span class="text-3xl">🥔</span>
            </div>
            <h1 class="text-[42px] font-outfit font-semibold tracking-tight text-white">
              薯<span class="text-coral neon-glow-coral">言</span>薯<span class="text-coral neon-glow-coral">语</span>
            </h1>
          </div>

          <!-- 标语 -->
          <p class="text-xl font-outfit font-light mb-4 tracking-wide" style="color:rgba(255,255,255,0.4);">
            让 C 语言开口说汇编
          </p>

          <!-- 项目简介 -->
          <p class="text-sm leading-relaxed mb-3" style="color:rgba(255,255,255,0.3);">
            PotatoCC 是一个教学用途的 C 语言子集编译器，将类 C 源代码编译为 x86 AT&amp;T 汇编。
          </p>
          <p class="text-sm leading-relaxed mb-10" style="color:rgba(255,255,255,0.3);">
            支持表达式求值、变量声明与赋值、if-else 控制流、函数定义与递归调用。
            编译过程分四步可视化：词法分析 → 语法分析 → 语义分析 → 代码生成。
          </p>

          <!-- CTA 按钮 -->
          <router-link
            to="/compiler"
            class="inline-block px-10 py-4 bg-coral text-white font-outfit font-medium text-lg rounded-full
                   hover:-translate-y-[1px] active:scale-[0.98]
                   transition-all duration-200
                   no-underline"
            style="box-shadow:0 0 20px rgba(255,107,138,0.4),0 0 40px rgba(255,107,138,0.1);"
          >
            开始编译
          </router-link>
        </div>
      </div>

      <!-- 右侧视觉区 -->
      <div class="w-[45%] flex items-center justify-center relative overflow-hidden">
        <!-- 四个串联圆环 -->
        <svg viewBox="0 0 300 300" class="w-[280px] h-[280px]" xmlns="http://www.w3.org/2000/svg">
          <!-- 连接线 -->
          <line x1="40" y1="150" x2="260" y2="150"
                stroke="rgba(255,255,255,0.08)" stroke-width="1.5" stroke-dasharray="4 4" />

          <!-- 词法分析环 — 珊瑚粉 -->
          <circle cx="40" cy="150" r="28" fill="none"
            :stroke="ringColors[0]" stroke-width="3"
            :stroke-dasharray="ringDasharray" :stroke-dashoffset="ringOffsets[0]"
            :opacity="ringOpacities[0]" class="transition-all"
            style="filter: drop-shadow(0 0 8px rgba(255,107,138,0.4));" />
          <text x="40" y="155" text-anchor="middle" font-size="10"
                font-family="Outfit, sans-serif" fill="#ff6b8a" opacity="0.9">词法</text>

          <!-- 语法分析环 — 电光蓝 -->
          <circle cx="113" cy="150" r="28" fill="none"
            :stroke="ringColors[1]" stroke-width="3"
            :stroke-dasharray="ringDasharray" :stroke-dashoffset="ringOffsets[1]"
            :opacity="ringOpacities[1]" class="transition-all"
            style="filter: drop-shadow(0 0 8px rgba(77,166,255,0.4));" />
          <text x="113" y="155" text-anchor="middle" font-size="10"
                font-family="Outfit, sans-serif" fill="#4da6ff" opacity="0.9">语法</text>

          <!-- 语义分析环 — 柠檬黄 -->
          <circle cx="187" cy="150" r="28" fill="none"
            :stroke="ringColors[2]" stroke-width="3"
            :stroke-dasharray="ringDasharray" :stroke-dashoffset="ringOffsets[2]"
            :opacity="ringOpacities[2]" class="transition-all"
            style="filter: drop-shadow(0 0 8px rgba(255,212,59,0.4));" />
          <text x="187" y="155" text-anchor="middle" font-size="10"
                font-family="Outfit, sans-serif" fill="#ffd43b" opacity="0.9">语义</text>

          <!-- 代码生成环 — 薄荷绿 -->
          <circle cx="260" cy="150" r="28" fill="none"
            :stroke="ringColors[3]" stroke-width="3"
            :stroke-dasharray="ringDasharray" :stroke-dashoffset="ringOffsets[3]"
            :opacity="ringOpacities[3]" class="transition-all"
            style="filter: drop-shadow(0 0 8px rgba(61,214,168,0.4));" />
          <text x="260" y="155" text-anchor="middle" font-size="10"
                font-family="Outfit, sans-serif" fill="#3dd6a8" opacity="0.9">代码</text>
        </svg>

        <!-- 土豆吉祥物（视差偏移） -->
        <div
          class="absolute bottom-8 right-8 w-48 h-48 rounded-full flex items-center justify-center pointer-events-none"
          style="background:radial-gradient(circle,rgba(255,107,138,0.08),rgba(77,166,255,0.06),rgba(61,214,168,0.08));"
          :style="{ transform: `translate(${potatoX}px, ${potatoY}px)` }"
        >
          <span class="text-7xl select-none">🥔</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

// ---- 圆环动画状态 ----
const ringDasharray = 176
const ringOffsets = ref([176, 176, 176, 176])
const ringOpacities = ref([0.3, 0.3, 0.3, 0.3])
const ringColors = ref(['rgba(255,255,255,0.08)', 'rgba(255,255,255,0.08)', 'rgba(255,255,255,0.08)', 'rgba(255,255,255,0.08)'])
const candyColors = ['#ff6b8a', '#4da6ff', '#ffd43b', '#3dd6a8']

let breatheTimer = null
let sequenceTimer = null

function startRingSequence() {
  ringColors.value = [...candyColors]
  candyColors.forEach((_, i) => {
    setTimeout(() => {
      const startTime = performance.now()
      const duration = 400
      function animateStep(timestamp) {
        const elapsed = timestamp - startTime
        const progress = Math.min(elapsed / duration, 1)
        const eased = 1 - Math.pow(1 - progress, 3)
        ringOffsets.value[i] = 176 * (1 - eased)
        ringOpacities.value[i] = 0.3 + 0.7 * eased
        if (progress < 1) requestAnimationFrame(animateStep)
      }
      requestAnimationFrame(animateStep)
    }, i * 300)
  })
  sequenceTimer = setTimeout(startBreathe, 300 * 4 + 400)
}

function startBreathe() {
  let breathePhase = 0
  function breatheStep() {
    breathePhase += 0.02
    const factor = 0.85 + 0.15 * Math.sin(breathePhase)
    ringOpacities.value = ringOpacities.value.map(() => factor)
    breatheTimer = requestAnimationFrame(breatheStep)
  }
  breatheTimer = requestAnimationFrame(breatheStep)
}

// ---- 土豆视差 ----
const potatoX = ref(0)
const potatoY = ref(0)

function onMouseMove(e) {
  const cx = window.innerWidth / 2
  const cy = window.innerHeight / 2
  potatoX.value = ((e.clientX - cx) / cx) * 5
  potatoY.value = ((e.clientY - cy) / cy) * 5
}

onMounted(() => { startRingSequence() })
onUnmounted(() => {
  if (breatheTimer) cancelAnimationFrame(breatheTimer)
  if (sequenceTimer) clearTimeout(sequenceTimer)
})
</script>

<style scoped>
.home-view {
  height: 100%;
  overflow: hidden;
}
</style>
