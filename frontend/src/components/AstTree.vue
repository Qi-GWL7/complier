<template>
  <div class="ast-tree" style="background:#1a1a2e;border-radius:12px;padding:16px;font-family:'JetBrains Mono',monospace;font-size:12px;line-height:2;">
    <AstNode :node="ast" :depth="0" :is-last="true" />
  </div>
</template>

<script setup>
import { h, defineComponent, ref as vueRef } from 'vue'

const props = defineProps({
  ast: { type: Object, default: null },
})

const nodeColors = {
  PROGRAM: '#4da6ff',
  FUNC_DEF: '#ffd43b',
  BLOCK: '#ff6b8a',
  PARAMS: '#3dd6a8',
  VAR_DECL: '#ff6b8a',
  IF_STMT: '#ffd43b',
  WHILE_STMT: '#ffd43b',
  FOR_STMT: '#ffd43b',
  RETURN: '#ff6b8a',
  ASSIGN: '#ff6b8a',
  BINARY_EXPR: '#4da6ff',
  UNARY_EXPR: '#4da6ff',
  FUNC_CALL: '#3dd6a8',
  IDENTIFIER: '#ff6b8a',
  NUMBER: '#ffd43b',
}

const nodeLabels = {
  PROGRAM: '程序入口',
  FUNC_DEF: '函数定义',
  BLOCK: '代码块',
  PARAMS: '参数列表',
  VAR_DECL: '变量声明',
  IF_STMT: '条件分支',
  WHILE_STMT: '循环',
  FOR_STMT: '循环',
  RETURN: '返回',
  ASSIGN: '赋值',
  BINARY_EXPR: '表达式',
  UNARY_EXPR: '一元表达式',
  FUNC_CALL: '函数调用',
  IDENTIFIER: '标识符',
  NUMBER: '数字',
}

// Recursive node component using render function
const AstNode = defineComponent({
  name: 'AstNode',
  props: {
    node: { type: Object, required: true },
    depth: { type: Number, default: 0 },
    isLast: { type: Boolean, default: true },
  },
  setup(nodeProps) {
    const collapsed = vueRef(false)
    return () => {
      const node = nodeProps.node
      if (!node) return null

      const type = (node.type || node.nodeType || '').toUpperCase()
      const color = nodeColors[type] || '#999'
      const label = nodeLabels[type] || type
      const children = node.children || []
      const hasChildren = children.length > 0
      const value = node.value || node.lexeme || ''
      const lineNum = node.line ? ` (line ${node.line})` : ''
      const indent = nodeProps.depth * 24

      const treeChar = nodeProps.depth === 0 ? '' : (nodeProps.isLast ? '└─' : '├─')

      const elements = []

      // Current node line
      elements.push(
        h('div', {
          style: {
            paddingLeft: `${indent}px`,
            display: 'flex',
            alignItems: 'center',
            gap: '8px',
            cursor: hasChildren ? 'pointer' : 'default',
          },
          onClick: hasChildren ? (e) => { e.stopPropagation(); collapsed.value = !collapsed.value } : undefined,
        }, [
          hasChildren
            ? h('span', { style: { color: '#ffd43b', fontSize: '10px', width: '12px', flexShrink: 0 } }, collapsed.value ? '▶' : '▼')
            : h('span', { style: { width: '12px', flexShrink: 0 } }, ''),
          h('span', { style: { color: '#555' } }, treeChar),
          h('span', {
            style: {
              background: `${color}22`,
              color: color,
              padding: '2px 8px',
              borderRadius: '6px',
              border: `1px solid ${color}44`,
              fontSize: '11px',
            },
          }, type),
          value ? h('span', { style: { color: '#fff', fontSize: '12px' } }, String(value)) : null,
          h('span', { style: { color: '#666', fontSize: '11px', fontFamily: "'Outfit', sans-serif" } }, label + lineNum),
        ])
      )

      // Children (if not collapsed)
      if (hasChildren && !collapsed.value) {
        children.forEach((child, i) => {
          elements.push(
            h(AstNode, {
              node: child,
              depth: nodeProps.depth + 1,
              isLast: i === children.length - 1,
            })
          )
        })
      }

      return h('div', null, elements)
    }
  },
})

</script>

<style scoped>
.ast-tree {
  overflow: auto;
  max-height: 400px;
}
</style>
