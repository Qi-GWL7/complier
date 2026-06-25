<template>
  <div class="step-card" :class="[`step-${status}`, `step-${color}`]">
    <div class="step-header">
      <span class="step-dot" :class="`dot-${status}`"></span>
      <h3 class="step-title">{{ title }}</h3>
      <button
        v-if="showCopyBtn"
        class="step-copy-btn"
        @click="$emit('copy')"
        title="复制汇编代码"
      >📋</button>
    </div>
    <div v-if="status === 'loading'" class="step-loading">
      <span class="loading-spinner"></span>
      <span class="text-xs" style="color:rgba(255,255,255,0.3);">处理中...</span>
    </div>
    <div v-else-if="status === 'error'" class="step-error">
      <pre class="error-text">{{ errorMessage }}</pre>
    </div>
    <div v-else-if="status === 'done'" class="step-content">
      <slot />
    </div>
    <div v-else class="step-waiting">
      <span class="text-xs" style="color:rgba(255,255,255,0.15);">等待中</span>
    </div>
  </div>
</template>

<script setup>
defineProps({
  title: { type: String, required: true },
  color: { type: String, default: 'coral' },
  status: { type: String, default: 'waiting' },
  errorMessage: { type: String, default: '' },
  showCopyBtn: { type: Boolean, default: false },
})

defineEmits(['copy'])
</script>

<style scoped>
.step-card {
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 12px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.02);
  transition: all 0.3s ease;
}

.step-card.step-done {
  border-color: rgba(255, 255, 255, 0.10);
}

.step-card.step-error {
  border-color: rgba(255, 107, 138, 0.3);
}

.step-card.step-loading {
  border-color: rgba(77, 166, 255, 0.2);
}

.step-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.04);
}

.step-title {
  font-family: 'Outfit', sans-serif;
  font-size: 13px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.7);
  margin: 0;
}

.step-copy-btn {
  margin-left: auto;
  background: none;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 6px;
  padding: 2px 8px;
  cursor: pointer;
  font-size: 12px;
  transition: all 0.2s;
}

.step-copy-btn:hover {
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(255, 255, 255, 0.2);
}

.step-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}

.dot-waiting { background: rgba(255, 255, 255, 0.1); }
.dot-loading { background: #4da6ff; animation: pulse 1s ease-in-out infinite; }
.dot-done { background: #2ecc71; box-shadow: 0 0 6px rgba(46, 204, 113, 0.4); }
.dot-error { background: #ff6b8a; box-shadow: 0 0 6px rgba(255, 107, 138, 0.4); }

.step-loading, .step-waiting {
  padding: 20px 14px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.loading-spinner {
  width: 14px;
  height: 14px;
  border: 2px solid rgba(255, 255, 255, 0.1);
  border-top-color: #4da6ff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

.step-error {
  padding: 12px 14px;
}

.error-text {
  font-family: 'JetBrains Mono', monospace;
  font-size: 11px;
  color: #ff6b8a;
  white-space: pre-wrap;
  word-break: break-all;
  margin: 0;
  line-height: 1.5;
}

.step-content {
  padding: 8px 14px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}
</style>
