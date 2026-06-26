<template>
  <div class="quadruple-table-view" style="background:#1a1a2e;border-radius:12px;padding:16px;">
    <table style="width:100%;border-collapse:collapse;font-family:'JetBrains Mono',monospace;font-size:11px;">
      <thead>
        <tr style="border-bottom:1px solid rgba(255,255,255,0.08);">
          <th v-for="col in columns" :key="col.key"
              style="text-align:left;padding:6px 10px;color:#ffd43b;font-weight:600;font-size:10px;text-transform:uppercase;letter-spacing:0.1em;">
            {{ col.label }}
          </th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="(q, i) in quadruples" :key="i"
            :style="rowStyle(q.op)">
          <td style="padding:5px 10px;color:#555;font-size:10px;width:32px;text-align:center;">{{ i }}</td>
          <td :style="opStyle(q.op)" style="padding:5px 10px;font-weight:600;">{{ q.op }}</td>
          <td style="padding:5px 10px;color:#e0e0e0;">{{ q.arg1 || '-' }}</td>
          <td style="padding:5px 10px;color:#e0e0e0;">{{ q.arg2 || '-' }}</td>
          <td style="padding:5px 10px;color:#4da6ff;">{{ q.result || '-' }}</td>
        </tr>
      </tbody>
    </table>
    <div v-if="!quadruples || !quadruples.length" style="color:#666;font-family:'Outfit',sans-serif;font-size:12px;text-align:center;padding:12px;">
      (无四元式数据)
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  quadruples: { type: Array, default: () => [] },
})

const columns = [
  { key: 'index', label: '#' },
  { key: 'op', label: '操作' },
  { key: 'arg1', label: '操作数1' },
  { key: 'arg2', label: '操作数2' },
  { key: 'result', label: '结果' },
]

const opColorMap = {
  // 算术
  '+': '#3dd6a8', '-': '#3dd6a8', '*': '#3dd6a8', '/': '#3dd6a8', '%': '#3dd6a8',
  'uminus': '#3dd6a8',
  // 比较
  '<': '#ffd43b', '>': '#ffd43b', '<=': '#ffd43b', '>=': '#ffd43b', '==': '#ffd43b', '!=': '#ffd43b',
  // 逻辑
  'not': '#ff9f43',
  // 赋值
  '=': '#999',
  // 控制流
  'jmp': '#a855f7', 'jz': '#a855f7', 'label': '#a855f7',
  // 函数
  'func': '#4da6ff', 'endfunc': '#4da6ff', 'call': '#4da6ff', 'return': '#4da6ff',
  'param': '#4da6ff', 'arg': '#4da6ff',
}

function opStyle(op) {
  const color = opColorMap[op] || '#e0e0e0'
  return `padding:5px 10px;font-weight:600;color:${color};`
}

function rowStyle(op) {
  if (op === 'label') return 'border-bottom:1px solid rgba(255,255,255,0.04);background:rgba(168,85,247,0.06);'
  if (op === 'func' || op === 'endfunc') return 'border-bottom:1px solid rgba(255,255,255,0.04);background:rgba(77,166,255,0.06);'
  return 'border-bottom:1px solid rgba(255,255,255,0.04);'
}
</script>

<style scoped>
.quadruple-table-view {
  overflow: auto;
  max-height: 400px;
}
</style>
