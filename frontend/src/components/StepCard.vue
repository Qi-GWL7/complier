<template>
  <div
    class="step-card rounded-[14px] border transition-all duration-300 cursor-pointer overflow-hidden"
    :class="[statusClasses, isExpanded ? '' : '']"
    :style="cardStyle"
    @click="toggleExpand"
  >
    <div class="flex items-center gap-2.5 p-4">
      <span
        class="inline-block w-2 h-2 rounded-full flex-shrink-0 transition-colors duration-500"
        :class="dotClass"
        :style="dotStyle"
      ></span>
      <span class="font-outfit font-semibold text-sm select-none" :class="titleClass" :style="titleStyle">{{ title }}</span>
      <span class="ml-auto text-xs select-none font-mono" :class="statusTextClass">{{ statusLabel }}</span>
      <PhCaretDown
        v-if="hasContent"
        class="w-4 h-4 transition-transform duration-300 flex-shrink-0"
        :class="isExpanded ? 'rotate-180' : ''"
        :style="{ color: 'rgba(255,255,255,0.2)' }"
        :weight="'bold'"
      />
    </div>

    <Transition name="card-expand">
      <div v-if="isExpanded && hasContent" class="px-4 pb-4">
        <div class="border-t pt-3" :style="{ borderColor: 'rgba(255,255,255,0.06)' }">
          <div v-if="status === 'error'" class="text-xs text-red-400 font-mono whitespace-pre-wrap leading-relaxed">
            {{ errorMessage }}
          </div>
          <div v-else>
            <slot />
          </div>

          <button
            v-if="showCopyBtn && status === 'done'"
            class="mt-3 px-4 py-1.5 text-xs rounded-full font-outfit font-medium transition-all duration-200"
            :style="copied
              ? 'background:rgba(61,214,168,0.15);color:#3dd6a8;'
              : 'background:rgba(61,214,168,0.1);color:#3dd6a8;box-shadow:0 0 10px rgba(61,214,168,0.1);'"
            @click.stop="handleCopy"
          >
            {{ copied ? '已复制' : '复制汇编' }}
          </button>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { PhCaretDown } from '@phosphor-icons/vue'

const props = defineProps({
  title: { type: String, required: true },
  color: {
    type: String,
    default: 'coral',
    validator: (v) => ['coral', 'electric', 'lemon', 'mint'].includes(v),
  },
  status: {
    type: String,
    default: 'waiting',
    validator: (v) => ['waiting', 'loading', 'done', 'error'].includes(v),
  },
  errorMessage: { type: String, default: '' },
  showCopyBtn: { type: Boolean, default: false },
})

const emit = defineEmits(['copy'])

const isExpanded = ref(false)
const copied = ref(false)

const colorHex = {
  coral: '#ff6b8a',
  electric: '#4da6ff',
  lemon: '#ffd43b',
  mint: '#3dd6a8',
}

const statusClasses = computed(() => {
  if (props.status === 'error') return 'border-red-500/30'
  if (props.status === 'done') return ''
  if (props.status === 'loading') return ''
  return 'border-transparent'
})

const cardStyle = computed(() => {
  const hex = colorHex[props.color] || colorHex.coral
  if (props.status === 'done') {
    return {
      background: `rgba(${hexToRgb(hex)}, 0.05)`,
      border: `1px solid rgba(${hexToRgb(hex)}, 0.3)`,
      boxShadow: `0 0 15px rgba(${hexToRgb(hex)}, 0.08), inset 0 0 15px rgba(${hexToRgb(hex)}, 0.03)`,
    }
  }
  if (props.status === 'error') {
    return {
      background: 'rgba(255, 68, 68, 0.05)',
      border: '1px solid rgba(255, 68, 68, 0.3)',
      boxShadow: '0 0 15px rgba(255, 68, 68, 0.08)',
    }
  }
  return {
    background: 'rgba(255,255,255,0.02)',
    border: '1px solid rgba(255,255,255,0.06)',
  }
})

const dotClass = computed(() => {
  if (props.status === 'loading') return 'animate-pulse'
  return ''
})

const dotStyle = computed(() => {
  const hex = colorHex[props.color] || colorHex.coral
  if (props.status === 'loading') return { background: '#666' }
  if (props.status === 'done') return { background: hex, boxShadow: `0 0 8px ${hex}, 0 0 16px ${hex}88` }
  if (props.status === 'error') return { background: '#ff4444', boxShadow: '0 0 8px #ff4444' }
  return { background: 'rgba(255,255,255,0.15)' }
})

const titleClass = computed(() => {
  return ''
})

const titleStyle = computed(() => {
  const hex = colorHex[props.color] || colorHex.coral
  if (props.status === 'done') return { color: hex, textShadow: `0 0 10px rgba(${hexToRgb(hex)}, 0.5)` }
  if (props.status === 'error') return { color: '#ff4444' }
  if (props.status === 'loading') return { color: 'rgba(255,255,255,0.3)' }
  return { color: 'rgba(255,255,255,0.25)' }
})

const statusTextClass = computed(() => '')

const statusLabel = computed(() => {
  const map = { waiting: '等待...', loading: '处理中...', done: '✓', error: '✗' }
  return map[props.status] || '等待...'
})

const hasContent = computed(() => props.status === 'done' || props.status === 'error')

const toggleExpand = () => {
  if (hasContent.value) isExpanded.value = !isExpanded.value
}

const handleCopy = () => {
  emit('copy')
  copied.value = true
  setTimeout(() => { copied.value = false }, 2000)
}

function hexToRgb(hex) {
  const r = parseInt(hex.slice(1, 3), 16)
  const g = parseInt(hex.slice(3, 5), 16)
  const b = parseInt(hex.slice(5, 7), 16)
  return `${r}, ${g}, ${b}`
}
</script>

<style scoped>
.step-card {
  position: relative;
}

.card-expand-enter-active {
  transition: all 0.35s cubic-bezier(0.34, 1.56, 0.64, 1);
  overflow: hidden;
}

.card-expand-leave-active {
  transition: all 0.25s ease-in;
  overflow: hidden;
}

.card-expand-enter-from,
.card-expand-leave-to {
  opacity: 0;
  max-height: 0;
  padding-top: 0;
  padding-bottom: 0;
}

.card-expand-enter-to,
.card-expand-leave-from {
  opacity: 1;
  max-height: 600px;
}
</style>
