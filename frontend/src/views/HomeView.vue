<template>
  <div class="home-view">
    <div class="absolute inset-0 pointer-events-none"
         style="background:
           radial-gradient(ellipse 80% 60% at 30% 20%, rgba(255,107,138,0.06) 0%, transparent 60%),
           radial-gradient(ellipse 70% 50% at 70% 70%, rgba(77,166,255,0.06) 0%, transparent 60%),
           #0d0d1a;">
    </div>

    <div class="relative z-10 flex flex-col items-center justify-center h-full px-8">
      <div class="mb-8 text-8xl select-none" style="animation: bounce 3s infinite;">🥔</div>

      <h1 class="font-outfit text-5xl font-bold mb-3 bg-gradient-to-r from-[#ff6b8a] to-[#4da6ff] bg-clip-text text-transparent">
        薯言薯语
      </h1>
      <p class="font-outfit text-lg mb-2" style="color:rgba(255,255,255,0.35);">PotatoCC</p>
      <p class="font-mono text-sm mb-10" style="color:rgba(255,255,255,0.25);">
        一个教学用的 C 子集编译器
      </p>

      <div class="flex gap-6 mb-12 flex-wrap justify-center">
        <div v-for="feat in features" :key="feat.label"
             class="flex flex-col items-center gap-2 px-6 py-4 rounded-xl
                    bg-white/[0.03] border border-white/[0.06]
                    hover:bg-white/[0.06] hover:border-white/[0.10]
                    transition-all duration-300">
          <span class="text-2xl">{{ feat.icon }}</span>
          <span class="font-outfit text-sm" style="color:rgba(255,255,255,0.5);">{{ feat.label }}</span>
        </div>
      </div>

      <router-link
        to="/compiler"
        class="px-8 py-3 rounded-full font-outfit text-base font-medium no-underline
               transition-all duration-200 hover:-translate-y-1 active:scale-[0.98]"
        style="background:#ff6b8a;color:#fff;box-shadow:0 0 30px rgba(255,107,138,0.3),0 0 60px rgba(255,107,138,0.08);">
        ⚡ 开始编译
      </router-link>
    </div>
  </div>
</template>

<script setup>
const features = [
  { icon: '\ud83d\udd0d', label: '\u8bcd\u6cd5\u5206\u6790' },
  { icon: '\ud83c\udf33', label: '\u8bed\u6cd5\u5206\u6790' },
  { icon: '\ud83d\udccb', label: '\u8bed\u4e49\u5206\u6790' },
  { icon: '\u2699\ufe0f', label: '\u4ee3\u7801\u751f\u6210' },
]
</script>

<style scoped>
.home-view {
  height: 100%;
  overflow: hidden;
  position: relative;
  background: #0d0d1a;
}
</style>
