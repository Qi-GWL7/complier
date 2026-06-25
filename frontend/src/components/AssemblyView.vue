<template>
  <div class="assembly-view" style="background:#1a1a2e;border-radius:12px;padding:16px;font-family:'JetBrains Mono',monospace;font-size:12px;line-height:1.8;overflow:auto;max-height:400px;">
    <div v-for="(line, i) in lines" :key="i" style="white-space:pre;">
      <span v-for="(part, j) in tokenize(line)" :key="j" :style="{ color: part.color }">{{ part.text }}</span>
    </div>
    <div v-if="!lines.length" style="color:#666;font-family:'Outfit',sans-serif;font-size:12px;text-align:center;padding:12px;">
      (无汇编输出)
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  code: { type: String, default: '' },
})

const lines = computed(() => {
  if (!props.code) return []
  return props.code.split('\n')
})

const INSTRUCTIONS = new Set([
  'movl', 'movq', 'pushl', 'pushq', 'popl', 'popq',
  'addl', 'subl', 'imull', 'idivl', 'mull', 'divl',
  'cmpl', 'testl',
  'je', 'jne', 'jl', 'jle', 'jg', 'jge', 'jmp', 'ja', 'jae', 'jb', 'jbe',
  'call', 'ret', 'leave',
  'nop', 'xorl', 'andl', 'orl', 'notl', 'negl', 'shll', 'shrl', 'sarl',
  'cltd', 'idivl',
])

const DIRECTIVES = new Set([
  '.globl', '.text', '.data', '.section', '.align', '.type', '.size',
  '.local', '.comm', '.ident',
])

const REGISTERS = new Set([
  '%eax', '%ebx', '%ecx', '%edx', '%esi', '%edi', '%esp', '%ebp',
  '%rax', '%rbx', '%rcx', '%rdx', '%rsi', '%rdi', '%rsp', '%rbp',
  '%r8', '%r9', '%r10', '%r11', '%r12', '%r13', '%r14', '%r15',
])

function tokenize(line) {
  const trimmed = line.trim()
  if (!trimmed) return [{ text: line, color: '#e0e0e0' }]

  // Comment lines
  if (trimmed.startsWith('#') || trimmed.startsWith(';')) {
    return [{ text: line, color: '#666' }]
  }

  const parts = []
  let rest = line

  // Extract leading whitespace
  const leadingMatch = rest.match(/^(\s*)/)
  if (leadingMatch[1]) {
    parts.push({ text: leadingMatch[1], color: '#e0e0e0' })
    rest = rest.slice(leadingMatch[1].length)
  }

  // Label (ends with colon)
  if (/^[.\w]+:/.test(rest)) {
    const colonIdx = rest.indexOf(':')
    parts.push({ text: rest.slice(0, colonIdx + 1), color: '#3dd6a8' })
    rest = rest.slice(colonIdx + 1)
    if (rest) parts.push({ text: rest, color: '#e0e0e0' })
    return parts
  }

  // Directive
  if (rest.startsWith('.')) {
    const dirMatch = rest.match(/^(\.\w+)/)
    if (dirMatch && DIRECTIVES.has(dirMatch[1])) {
      parts.push({ text: dirMatch[1], color: '#3dd6a8' })
      rest = rest.slice(dirMatch[1].length)
    }
  }

  // Instruction
  const instrMatch = rest.match(/^(\w+)/)
  if (instrMatch && INSTRUCTIONS.has(instrMatch[1])) {
    parts.push({ text: instrMatch[1], color: '#4da6ff' })
    rest = rest.slice(instrMatch[1].length)
  }

  // Process rest: registers, numbers, labels
  while (rest.length > 0) {
    // Register
    const regMatch = rest.match(/^%[a-z][a-z0-9]*/)
    if (regMatch) {
      parts.push({ text: regMatch[0], color: '#ff6b8a' })
      rest = rest.slice(regMatch[0].length)
      continue
    }

    // Number with $ prefix
    const numMatch = rest.match(/^\$-?[0-9]+/)
    if (numMatch) {
      parts.push({ text: numMatch[0], color: '#ffd43b' })
      rest = rest.slice(numMatch[0].length)
      continue
    }

    // Numeric literal (standalone)
    const litMatch = rest.match(/^-?[0-9]+/)
    if (litMatch) {
      parts.push({ text: litMatch[0], color: '#ffd43b' })
      rest = rest.slice(litMatch[0].length)
      continue
    }

    // Label reference (.L...)
    const labelMatch = rest.match(/^\.L\w+/)
    if (labelMatch) {
      parts.push({ text: labelMatch[0], color: '#3dd6a8' })
      rest = rest.slice(labelMatch[0].length)
      continue
    }

    // Everything else: one char
    parts.push({ text: rest[0], color: '#e0e0e0' })
    rest = rest.slice(1)
  }

  return parts
}
</script>

<style scoped>
.assembly-view {
  color: #e0e0e0;
}
</style>
