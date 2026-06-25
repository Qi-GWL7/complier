<template>
  <div class="symbol-table-view" style="background:#1a1a2e;border-radius:12px;padding:16px;">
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
        <tr v-for="(sym, i) in symbolList" :key="i"
            style="border-bottom:1px solid rgba(255,255,255,0.04);">
          <td style="padding:6px 10px;color:#ff6b8a;">{{ sym.name }}</td>
          <td style="padding:6px 10px;color:#4da6ff;">{{ sym.dataType || sym.type || '-' }}</td>
          <td style="padding:6px 10px;color:#3dd6a8;">{{ sym.symbolType || sym.kind || '-' }}</td>
          <td style="padding:6px 10px;color:#e0e0e0;">{{ sym.scope || sym.scopeLevel || '-' }}</td>
          <td style="padding:6px 10px;color:#999;">{{ formatParams(sym) }}</td>
        </tr>
      </tbody>
    </table>
    <div v-if="!symbolList.length" style="color:#666;font-family:'Outfit',sans-serif;font-size:12px;text-align:center;padding:12px;">
      (无符号表数据)
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  symbols: { type: [Object, Array], default: null },
})

const columns = [
  { key: 'name', label: '名称' },
  { key: 'type', label: '类型' },
  { key: 'kind', label: '种类' },
  { key: 'scope', label: '作用域' },
  { key: 'params', label: '参数' },
]

const symbolList = computed(() => {
  if (!props.symbols) return []
  if (Array.isArray(props.symbols)) return props.symbols
  // symbols might be an object with a list property
  if (props.symbols.entries) return props.symbols.entries
  if (props.symbols.symbols) return props.symbols.symbols
  if (props.symbols.variables) {
    const vars = Array.isArray(props.symbols.variables) ? props.symbols.variables : []
    const funcs = props.symbols.functions
      ? (Array.isArray(props.symbols.functions) ? props.symbols.functions : Object.values(props.symbols.functions))
      : []
    return [...funcs, ...vars]
  }
  // Fallback: if it's an object map
  if (typeof props.symbols === 'object') {
    return Object.entries(props.symbols).map(([name, val]) => ({
      name,
      ...(typeof val === 'object' ? val : { dataType: String(val) }),
    }))
  }
  return []
})

function formatParams(sym) {
  if (sym.paramTypes && Array.isArray(sym.paramTypes)) {
    return sym.paramTypes.join(', ')
  }
  if (sym.parameters && Array.isArray(sym.parameters)) {
    return sym.parameters.map(p => typeof p === 'string' ? p : `${p.dataType || p.type || ''} ${p.name || ''}`).join(', ')
  }
  return '-'
}
</script>

<style scoped>
.symbol-table-view {
  overflow: auto;
  max-height: 400px;
}
</style>
