<template>
  <div class="assembly-view">
    <div v-if="code" class="asm-container">
      <pre class="asm-code"><code>{{ code }}</code></pre>
    </div>
    <div v-else class="asm-empty">无汇编代码</div>
  </div>
</template>

<script setup>
defineProps({
  code: { type: String, default: '' },
})
</script>

<style scoped>
.assembly-view {
  max-height: 300px;
  overflow-y: auto;
}

.asm-code {
  font-family: 'JetBrains Mono', 'Fira Code', monospace;
  font-size: 12px;
  line-height: 1.7;
  color: #2ecc71;
  margin: 0;
  white-space: pre-wrap;
  word-break: break-all;
}

.asm-empty {
  color: rgba(255, 255, 255, 0.15);
  font-size: 12px;
  padding: 8px 0;
}
</style>
