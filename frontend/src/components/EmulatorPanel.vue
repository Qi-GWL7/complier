<!-- frontend/src/components/EmulatorPanel.vue -->
<template>
  <div class="emulator-panel" style="font-family:'JetBrains Mono',monospace;font-size:12px;color:#ccc;">
    <!-- 工具栏 -->
    <div class="flex items-center gap-3 mb-3" style="flex-wrap:wrap;">
      <button
        class="px-3 py-1 rounded text-xs font-medium transition-colors"
        :style="state.running
          ? 'background:#ff6b8a22;color:#ff6b8a;'
          : 'background:#3dd6a822;color:#3dd6a8;'"
        @click="toggleAutoRun"
      >
        {{ state.running ? '⏸ 暂停' : '▶ 自动运行' }}
      </button>
      <button
        class="px-3 py-1 rounded text-xs font-medium"
        style="background:#4da6ff22;color:#4da6ff;"
        :disabled="state.running"
        @click="doStep"
      >
        ▸ 单步
      </button>
      <button
        class="px-3 py-1 rounded text-xs font-medium"
        style="background:rgba(255,255,255,0.06);color:#999;"
        @click="doReset"
      >
        ■ 重置
      </button>
      <span class="text-xs" style="color:rgba(255,255,255,0.3);margin-left:auto;">
        速度
      </span>
      <input
        type="range"
        min="1"
        max="10"
        :value="speedLevel"
        class="speed-slider"
        @input="speedLevel = parseInt(($event.target as HTMLInputElement).value, 10)"
        style="width:80px;accent-color:#4da6ff;"
      />
      <span v-if="state.halted && state.exitCode !== null" class="text-xs" style="color:#3dd6a8;">
        退出码: {{ state.exitCode }}
      </span>
      <button
        v-if="assemblyCode"
        class="px-2 py-1 rounded text-xs"
        style="background:rgba(255,255,255,0.04);color:rgba(255,255,255,0.4);margin-left:auto;"
        @click="emit('copy')"
      >
        📋 复制
      </button>
    </div>

    <!-- 指令列表 -->
    <div
      class="instruction-list mb-3"
      style="max-height:160px;overflow-y:auto;background:rgba(0,0,0,0.2);border-radius:8px;padding:6px 0;"
    >
      <div
        v-for="inst in state.instructions"
        :key="inst.index"
        class="flex items-center px-3 py-0.5"
        :style="{
          background: inst.index === state.currentIndex ? 'rgba(77,166,255,0.15)' : 'transparent',
          color: inst.index === state.currentIndex ? '#4da6ff' : 'rgba(255,255,255,0.5)',
          borderLeft: inst.index === state.currentIndex ? '2px solid #4da6ff' : '2px solid transparent',
          transition: 'background 0.15s',
        }"
      >
        <span class="mr-1" style="width:18px;text-align:right;color:rgba(255,255,255,0.2);flex-shrink:0;">
          {{ inst.index === state.currentIndex ? '→' : '' }}
        </span>
        <span style="width:30px;text-align:right;color:rgba(255,255,255,0.25);flex-shrink:0;margin-right:8px;">
          {{ inst.index }}
        </span>
        <span v-if="inst.label" style="color:#ffd43b;margin-right:4px;">{{ inst.label }}:</span>
        <span style="color:#ff6b8a;">{{ inst.opcode }}</span>
        <span v-if="inst.operands.length" style="color:rgba(255,255,255,0.6);margin-left:4px;">
          {{ formatOperands(inst) }}
        </span>
      </div>
    </div>

    <!-- 寄存器表 -->
    <div
      class="register-grid mb-3"
      style="display:grid;grid-template-columns:repeat(4,1fr);gap:4px;"
    >
      <div
        v-for="reg in registerList"
        :key="reg"
        class="reg-cell"
        :class="{ 'reg-changed': changedRegs.has(reg) }"
        style="background:rgba(0,0,0,0.2);border-radius:6px;padding:4px 8px;display:flex;justify-content:space-between;"
      >
        <span style="color:rgba(255,255,255,0.35);">{{ reg }}</span>
        <span :style="{ color: changedRegs.has(reg) ? '#3dd6a8' : '#ccc' }">
          0x{{ (state.registers.get(reg) ?? 0).toString(16).padStart(8, '0') }}
        </span>
      </div>
    </div>

    <!-- 标志位 -->
    <div class="flags-row mb-3 flex gap-4" style="color:rgba(255,255,255,0.35);font-size:11px;">
      <span v-for="flag in flagList" :key="flag.name" :style="{ color: flag.value ? '#3dd6a8' : 'rgba(255,255,255,0.2)' }">
        {{ flag.name }}:{{ flag.value ? '1' : '0' }}
      </span>
    </div>

    <!-- 输出控制台 -->
    <div
      class="output-console"
      style="background:rgba(0,0,0,0.3);border-radius:8px;padding:8px 12px;min-height:48px;max-height:120px;overflow-y:auto;font-size:11px;"
    >
      <div v-if="state.output.length === 0" style="color:rgba(255,255,255,0.15);">
        (无输出)
      </div>
      <div v-for="(line, i) in state.output" :key="i" style="color:#3dd6a8;white-space:pre-wrap;">
        {{ line }}
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onUnmounted, watch } from 'vue'
import type { RegisterName, FlagName, EmulatorState, Operand, Instruction } from '@/emulator/types'
import { createInitialState, loadInstructions, step } from '@/emulator/X86Emulator'
import { parseAssembly } from '@/emulator/AssemblyParser'

const props = defineProps<{
  assemblyCode: string
}>()

const emit = defineEmits<{
  copy: []
}>()

const state = reactive<EmulatorState>(createInitialState())
const speedLevel = ref(5)
const changedRegs = ref(new Set<RegisterName>())

const registerList: RegisterName[] = ['eax', 'ebx', 'ecx', 'edx', 'esi', 'edi', 'esp', 'ebp']
const flagList = computed(() => [
  { name: 'ZF' as FlagName, value: state.flags.get('ZF')! },
  { name: 'SF' as FlagName, value: state.flags.get('SF')! },
  { name: 'OF' as FlagName, value: state.flags.get('OF')! },
])

let autoTimer: ReturnType<typeof setInterval> | null = null

watch(() => props.assemblyCode, (newVal) => {
  if (newVal) {
    doReset()
  }
})

function trackRegisterChanges(prevRegs: Map<RegisterName, number>): void {
  const changed = new Set<RegisterName>()
  for (const reg of registerList) {
    if (state.registers.get(reg) !== prevRegs.get(reg)) {
      changed.add(reg)
    }
  }
  changedRegs.value = changed
  if (changed.size > 0) {
    setTimeout(() => { changedRegs.value = new Set() }, 300)
  }
}

function doReset(): void {
  stopAuto()
  const prevRegs = new Map(state.registers)
  try {
    const instructions = parseAssembly(props.assemblyCode)
    loadInstructions(state, instructions)
  } catch (e) {
    state.output.push(`[错误] ${String(e)}`)
    return
  }
  trackRegisterChanges(prevRegs)
}

function doStep(): void {
  stopAuto()
  stepOnce()
}

function stepOnce(): void {
  const prevRegs = new Map(state.registers)
  let continued = false
  try {
    continued = step(state)
  } catch (e) {
    stopAuto()
    state.output.push(`[错误] ${String(e)}`)
    return
  }
  trackRegisterChanges(prevRegs)
  if (!continued && autoTimer) {
    stopAuto()
  }
}

function toggleAutoRun(): void {
  if (autoTimer) {
    stopAuto()
    return
  }
  if (state.halted) {
    doReset()
  }
  state.running = true
  const ms = Math.max(50, 550 - speedLevel.value * 50) // 50ms ~ 500ms
  autoTimer = setInterval(() => {
    if (state.halted) {
      stopAuto()
      return
    }
    stepOnce()
  }, ms)
}

function stopAuto(): void {
  if (autoTimer) {
    clearInterval(autoTimer)
    autoTimer = null
  }
  state.running = false
}

function formatOperands(inst: { operands: { kind: string; register?: string; immediate?: number; displacement?: number; baseRegister?: string; indexRegister?: string; scale?: number; labelRef?: string }[] }): string {
  return inst.operands.map(op => {
    switch (op.kind) {
      case 'register': return `%${op.register}`
      case 'immediate': return `$${op.immediate}`
      case 'memory': return `(%${op.baseRegister})`
      case 'memory_disp': return `${op.displacement}(%${op.baseRegister})`
      case 'memory_index': return `${op.displacement ? op.displacement : ''}(%${op.baseRegister},%${op.indexRegister},${op.scale})`
      case 'label': return op.labelRef!
      default: return ''
    }
  }).join(', ')
}

onUnmounted(() => stopAuto())
</script>

<style scoped>
.reg-changed {
  animation: regPulse 0.3s ease-out;
}
@keyframes regPulse {
  0% { background: rgba(61, 214, 168, 0.3); }
  100% { background: rgba(0, 0, 0, 0.2); }
}
.speed-slider::-webkit-slider-runnable-track {
  background: rgba(255,255,255,0.1);
  border-radius: 4px;
}
</style>
