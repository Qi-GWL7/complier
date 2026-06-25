<template>
  <div class="ast-tree">
    <div v-if="ast" class="ast-root">
      <AstNode :node="ast" :depth="0" />
    </div>
    <div v-else class="ast-empty">无 AST 数据</div>
  </div>
</template>

<script setup>
import { h, defineComponent } from 'vue'

defineProps({
  ast: { type: Object, default: null },
})

// 递归渲染 AST 节点
const AstNode = defineComponent({
  name: 'AstNode',
  props: {
    node: { type: Object, required: true },
    depth: { type: Number, default: 0 },
  },
  setup(props) {
    const children = props.node?.children || []
    const label = props.node?.label || props.node?.type || props.node?.name || '?'
    return () => {
      const indent = props.depth * 16
      return h('div', { class: 'ast-node' }, [
        h('div', {
          class: 'ast-node-row',
          style: { paddingLeft: `${indent}px` },
        }, [
          props.depth > 0 ? h('span', { class: 'ast-connector' }, '\u251c\u2500') : null,
          h('span', { class: 'ast-label' }, label),
          props.node?.value != null ? h('span', { class: 'ast-value' }, String(props.node.value)) : null,
        ]),
        ...children.map((child, i) =>
          h(AstNode, { node: child, depth: props.depth + 1, key: i })
        ),
      ])
    }
  },
})
</script>

<style scoped>
.ast-tree {
  max-height: 300px;
  overflow-y: auto;
}

.ast-node-row {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 3px 0;
  font-family: 'JetBrains Mono', monospace;
  font-size: 12px;
}

.ast-connector {
  color: rgba(255, 255, 255, 0.15);
  margin-right: 4px;
}

.ast-label {
  color: #4da6ff;
  font-weight: 500;
}

.ast-value {
  color: #f5d76e;
  margin-left: 4px;
}

.ast-empty {
  color: rgba(255, 255, 255, 0.15);
  font-size: 12px;
  padding: 8px 0;
}
</style>
