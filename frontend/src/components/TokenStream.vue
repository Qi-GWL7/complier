<template>
  <div class="token-stream">
    <div v-if="tokens && tokens.length > 0" class="token-list">
      <div
        v-for="(tok, i) in tokens"
        :key="i"
        class="token-item"
        :class="`token-${tok.type || 'unknown'}`"
      >
        <span class="token-value">{{ tok.value }}</span>
        <span class="token-type">{{ tok.type }}</span>
      </div>
    </div>
    <div v-else class="token-empty">无词法单元</div>
  </div>
</template>

<script setup>
defineProps({
  tokens: { type: Array, default: () => [] },
})
</script>

<style scoped>
.token-list {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.token-item {
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  padding: 4px 8px;
  border-radius: 6px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.06);
  font-family: 'JetBrains Mono', monospace;
  font-size: 11px;
  transition: all 0.2s;
}

.token-item:hover {
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(255, 255, 255, 0.12);
}

.token-value {
  color: #e0e0e0;
  font-weight: 500;
}

.token-type {
  font-size: 9px;
  color: rgba(255, 255, 255, 0.25);
  text-transform: uppercase;
  margin-top: 2px;
}

.token-keyword .token-value { color: #ff6b8a; }
.token-identifier .token-value { color: #e0e0e0; }
.token-number .token-value { color: #f5d76e; }
.token-operator .token-value { color: #4da6ff; }
.token-string .token-value { color: #2ecc71; }

.token-empty {
  color: rgba(255, 255, 255, 0.15);
  font-size: 12px;
  padding: 8px 0;
}
</style>
