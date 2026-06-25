<template>
  <div class="token-stream">
    <div class="flex flex-wrap gap-1.5 mb-3">
      <span
        v-for="(token, i) in tokens"
        :key="i"
        class="token-pill"
        :style="pillStyle(token)"
      >{{ token.lexeme || token.type }}</span>
    </div>
    <div class="flex flex-wrap gap-3 token-legend">
      <span v-for="item in legend" :key="item.label" class="flex items-center gap-1">
        <span class="inline-block w-2 h-2 rounded-full" :style="{ background: item.color }"></span>
        <span>{{ item.label }}</span>
      </span>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({
  tokens: { type: Array, default: () => [] },
})

const typeColors = {
  KEYWORD: { bg: '#ff6b8a', text: '#fff' },
  IDENTIFIER: { bg: 'rgba(255,107,138,0.13)', text: '#ff6b8a', border: '1px solid rgba(255,107,138,0.26)' },
  NUMBER: { bg: '#ffd43b', text: '#333' },
  OPERATOR: { bg: '#333', text: '#fff' },
  DELIMITER: { bg: '#333', text: '#fff' },
  EOF: { bg: 'rgba(255,255,255,0.06)', text: '#666' },
}

const legend = [
  { label: '关键字', color: '#ff6b8a' },
  { label: '标识符', color: '#ff6b8a', border: true },
  { label: '数字', color: '#ffd43b' },
  { label: '运算符', color: '#555' },
]

function pillStyle(token) {
  const t = (token.type || '').toUpperCase()
  const c = typeColors[t] || typeColors.OPERATOR
  const s = {
    background: c.bg,
    color: c.text,
    padding: '2px 8px',
    borderRadius: '12px',
    fontFamily: "'JetBrains Mono', monospace",
    fontSize: '11px',
    lineHeight: '1.4',
  }
  if (c.border) s.border = c.border
  return s
}
</script>

<style scoped>
.token-stream {
  padding: 4px 0;
}
.token-pill {
  display: inline-block;
  white-space: nowrap;
}
.token-legend {
  font-family: 'Outfit', sans-serif;
  font-size: 10px;
  color: #666;
}
</style>
