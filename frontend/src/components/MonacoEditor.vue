<template>
  <div ref="editorContainer" class="monaco-editor-wrapper"></div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, watch } from 'vue'
import * as monaco from 'monaco-editor'

const props = defineProps({
  modelValue: { type: String, default: '' },
})

const emit = defineEmits(['update:modelValue'])

const editorContainer = ref(null)
let editor = null

onMounted(() => {
  if (!editorContainer.value) return

  monaco.languages.register({ id: 'potatoc' })
  monaco.languages.setMonarchTokensProvider('potatoc', {
    keywords: ['int', 'if', 'else', 'while', 'for', 'return'],
    operators: ['+', '-', '*', '/', '%', '=', '==', '!=', '<', '>', '<=', '>=', '&&', '||', '!'],
    tokenizer: {
      root: [
        [/[a-zA-Z_]\w*/, { cases: { '@keywords': 'keyword', '@default': 'identifier' } }],
        [/\d+/, 'number'],
        [/"[^"]*"/, 'string'],
        [/\/\/.*$/, 'comment'],
        [/[{}()[\];,]/, 'delimiter'],
        [/[+\-*/%=<>!&|]+/, 'operator'],
      ],
    },
  })

  monaco.editor.defineTheme('potatocc-dark', {
    base: 'vs-dark',
    inherit: true,
    rules: [
      { token: 'keyword', foreground: 'FF6B8A', fontStyle: 'bold' },
      { token: 'number', foreground: 'F5D76E' },
      { token: 'string', foreground: '2ECC71' },
      { token: 'comment', foreground: '666666', fontStyle: 'italic' },
      { token: 'identifier', foreground: 'E0E0E0' },
      { token: 'delimiter', foreground: '888888' },
      { token: 'operator', foreground: '4DA6FF' },
    ],
    colors: {
      'editor.background': '#0d0d1a',
      'editor.foreground': '#e0e0e0',
      'editor.lineHighlightBackground': '#ffffff08',
      'editor.selectionBackground': '#ffffff10',
      'editor.inactiveSelectionBackground': '#ffffff06',
      'editorCursor.foreground': '#ff6b8a',
      'editorLineNumber.foreground': '#ffffff15',
      'editorLineNumber.activeForeground': '#ffffff30',
    },
  })

  editor = monaco.editor.create(editorContainer.value, {
    value: props.modelValue,
    language: 'potatoc',
    theme: 'potatocc-dark',
    fontSize: 14,
    fontFamily: "'JetBrains Mono', 'Fira Code', monospace",
    lineHeight: 24,
    minimap: { enabled: false },
    scrollBeyondLastLine: false,
    automaticLayout: true,
    padding: { top: 16, bottom: 16 },
    tabSize: 4,
    renderLineHighlight: 'line',
    cursorBlinking: 'smooth',
    cursorSmoothCaretAnimation: 'on',
    smoothScrolling: true,
    bracketPairColorization: { enabled: true },
  })

  editor.onDidChangeModelContent(() => {
    emit('update:modelValue', editor.getValue())
  })
})

watch(() => props.modelValue, (newVal) => {
  if (editor && editor.getValue() !== newVal) {
    editor.setValue(newVal)
  }
})

onBeforeUnmount(() => {
  if (editor) {
    editor.dispose()
    editor = null
  }
})
</script>

<style scoped>
.monaco-editor-wrapper {
  width: 100%;
  height: 100%;
}
</style>
