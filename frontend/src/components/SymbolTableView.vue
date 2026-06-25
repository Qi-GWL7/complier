<template>
  <div class="symbol-table">
    <div v-if="symbols && symbols.length > 0">
      <table class="symbol-table-el">
        <thead>
          <tr>
            <th>名称</th>
            <th>类型</th>
            <th>作用域</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(s, i) in symbols" :key="i">
            <td class="sym-name">{{ s.name }}</td>
            <td><span class="sym-tag">{{ s.type || s.kind || '\u2014' }}</span></td>
            <td class="sym-scope">{{ s.scope || 'global' }}</td>
          </tr>
        </tbody>
      </table>
    </div>
    <div v-else class="sym-empty">无符号表数据</div>
  </div>
</template>

<script setup>
defineProps({
  symbols: { type: Array, default: () => [] },
})
</script>

<style scoped>
.symbol-table {
  max-height: 250px;
  overflow-y: auto;
}

.symbol-table-el {
  width: 100%;
  border-collapse: collapse;
  font-family: 'JetBrains Mono', monospace;
  font-size: 12px;
}

.symbol-table-el th {
  text-align: left;
  padding: 6px 8px;
  color: rgba(255, 255, 255, 0.3);
  font-weight: 500;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  font-size: 10px;
  text-transform: uppercase;
}

.symbol-table-el td {
  padding: 6px 8px;
  color: rgba(255, 255, 255, 0.6);
  border-bottom: 1px solid rgba(255, 255, 255, 0.03);
}

.sym-name {
  color: #f5d76e;
  font-weight: 500;
}

.sym-tag {
  display: inline-block;
  padding: 1px 8px;
  border-radius: 10px;
  background: rgba(77, 166, 255, 0.12);
  color: #4da6ff;
  font-size: 10px;
}

.sym-scope {
  color: rgba(255, 255, 255, 0.3);
  font-size: 10px;
}

.sym-empty {
  color: rgba(255, 255, 255, 0.15);
  font-size: 12px;
  padding: 8px 0;
}
</style>
