// frontend/src/emulator/X86Emulator.ts

import type {
  Instruction,
  Operand,
  RegisterName,
  FlagName,
  EmulatorState,
} from './types'

/** 内存大小：4MB */
const MEMORY_SIZE = 4 * 1024 * 1024

/** 初始栈指针：内存末尾 - 4 */
const INITIAL_ESP = MEMORY_SIZE - 4

/** 创建初始模拟器状态 */
export function createInitialState(): EmulatorState {
  const registers = new Map<RegisterName, number>([
    ['eax', 0], ['ebx', 0], ['ecx', 0], ['edx', 0],
    ['esi', 0], ['edi', 0],
    ['esp', INITIAL_ESP], ['ebp', INITIAL_ESP],
    ['eip', 0],
  ])
  const flags = new Map<FlagName, boolean>([
    ['ZF', false], ['SF', false], ['OF', false],
  ])
  const memory = new Uint8Array(MEMORY_SIZE)
  return {
    registers,
    flags,
    memory,
    currentIndex: 0,
    running: false,
    halted: false,
    exitCode: null,
    output: [],
    instructions: [],
  }
}

/** 加载指令列表到模拟器 */
export function loadInstructions(
  state: EmulatorState,
  instructions: Instruction[],
): void {
  state.instructions = instructions
  state.currentIndex = 0
  state.running = false
  state.halted = false
  state.exitCode = null
  state.output = []
  // 重置寄存器和标志位
  const regs = state.registers
  regs.set('eax', 0)
  regs.set('ebx', 0)
  regs.set('ecx', 0)
  regs.set('edx', 0)
  regs.set('esi', 0)
  regs.set('edi', 0)
  regs.set('esp', INITIAL_ESP)
  regs.set('ebp', INITIAL_ESP)
  regs.set('eip', 0)
  state.flags.set('ZF', false)
  state.flags.set('SF', false)
  state.flags.set('OF', false)
  // 重置内存
  state.memory.fill(0)

  // 计算标签到指令索引的映射
  buildLabelMap(state)
}

/** 存储标签到指令索引的映射（在状态上挂载一个临时属性） */
let labelMap = new Map<string, number>()

function buildLabelMap(state: EmulatorState): void {
  labelMap = new Map<string, number>()
  for (const inst of state.instructions) {
    if (inst.label) {
      labelMap.set(inst.label, inst.index)
    }
  }
}

/** 执行单步 */
export function step(state: EmulatorState): boolean {
  if (state.halted) return false
  if (state.currentIndex >= state.instructions.length) {
    state.halted = true
    state.exitCode = 0
    return false
  }

  const inst = state.instructions[state.currentIndex]
  const prevEip = state.currentIndex
  state.registers.set('eip', state.currentIndex)

  executeInstruction(state, inst)

  // eip 前进（如果跳转指令没有修改 currentIndex）
  if (state.currentIndex === prevEip) {
    state.currentIndex++
  }
  return !state.halted
}

/** 读取操作数的值 */
function readOperand(state: EmulatorState, op: Operand): number {
  switch (op.kind) {
    case 'register':
      return state.registers.get(op.register!) ?? 0
    case 'immediate':
      return op.immediate ?? 0
    case 'memory':
      return readMemory32(state, state.registers.get(op.baseRegister!) ?? 0)
    case 'memory_disp': {
      const base = state.registers.get(op.baseRegister!) ?? 0
      return readMemory32(state, base + (op.displacement ?? 0))
    }
    case 'memory_index': {
      const base = state.registers.get(op.baseRegister!) ?? 0
      const index = state.registers.get(op.indexRegister!) ?? 0
      const addr = base + index * (op.scale ?? 1) + (op.displacement ?? 0)
      return readMemory32(state, addr)
    }
    case 'label':
      return labelMap.get(op.labelRef!) ?? -1
    default:
      return 0
  }
}

/** 写入操作数的值 */
function writeOperand(state: EmulatorState, op: Operand, value: number): void {
  switch (op.kind) {
    case 'register':
      state.registers.set(op.register!, value & 0xffffffff)
      break
    case 'memory':
      writeMemory32(state, state.registers.get(op.baseRegister!) ?? 0, value)
      break
    case 'memory_disp': {
      const base = state.registers.get(op.baseRegister!) ?? 0
      writeMemory32(state, base + (op.displacement ?? 0), value)
      break
    }
    case 'memory_index': {
      const base = state.registers.get(op.baseRegister!) ?? 0
      const index = state.registers.get(op.indexRegister!) ?? 0
      const addr = base + index * (op.scale ?? 1) + (op.displacement ?? 0)
      writeMemory32(state, addr, value)
      break
    }
    default:
      break
  }
}

/** 读取 4 字节（小端） */
function readMemory32(state: EmulatorState, addr: number): number {
  if (addr < 0 || addr + 3 >= MEMORY_SIZE) return 0
  return (
    state.memory[addr] |
    (state.memory[addr + 1] << 8) |
    (state.memory[addr + 2] << 16) |
    (state.memory[addr + 3] << 24)
  )
}

/** 写入 4 字节（小端） */
function writeMemory32(
  state: EmulatorState,
  addr: number,
  value: number,
): void {
  if (addr < 0 || addr + 3 >= MEMORY_SIZE) return
  state.memory[addr] = value & 0xff
  state.memory[addr + 1] = (value >> 8) & 0xff
  state.memory[addr + 2] = (value >> 16) & 0xff
  state.memory[addr + 3] = (value >> 24) & 0xff
}

/** 更新条件标志位 */
function updateFlags(state: EmulatorState, result: number): void {
  const rf = result & 0xffffffff
  state.flags.set('ZF', rf === 0)
  state.flags.set('SF', (rf & 0x80000000) !== 0)
  // OF 简化处理：暂不追踪溢出
  state.flags.set('OF', false)
}

/** 栈 push：esp -= 4，写入值 */
function pushStack(state: EmulatorState, value: number): void {
  let esp = state.registers.get('esp')!
  esp = (esp - 4) & 0xffffffff
  state.registers.set('esp', esp)
  writeMemory32(state, esp, value)
}

/** 栈 pop：读取值，esp += 4 */
function popStack(state: EmulatorState): number {
  let esp = state.registers.get('esp')!
  const val = readMemory32(state, esp)
  esp = (esp + 4) & 0xffffffff
  state.registers.set('esp', esp)
  return val
}

/** 执行单条指令的分发 */
function executeInstruction(
  state: EmulatorState,
  inst: Instruction,
): void {
  const { opcode, operands } = inst
  const op0 = operands[0]
  const op1 = operands[1]

  switch (opcode) {
    // === 数据传送 ===
    case 'movl':
      writeOperand(state, op1, readOperand(state, op0))
      break

    case 'pushl':
      pushStack(state, readOperand(state, op0))
      break

    case 'popl':
      writeOperand(state, op0, popStack(state))
      break

    // === 算术运算 ===
    case 'addl': {
      const result = readOperand(state, op0) + readOperand(state, op1)
      writeOperand(state, op1, result)
      updateFlags(state, result)
      break
    }
    case 'subl': {
      const a = readOperand(state, op1)
      const b = readOperand(state, op0)
      const result = a - b
      writeOperand(state, op1, result)
      updateFlags(state, result)
      break
    }
    case 'imull': {
      const a = readOperand(state, op0)
      const b = readOperand(state, op1)
      // 64 位结果截断
      const result = Number(BigInt(a) * BigInt(b) & 0xffffffffn)
      writeOperand(state, op1, result)
      updateFlags(state, result)
      break
    }
    case 'negl': {
      const result = -readOperand(state, op0)
      writeOperand(state, op0, result)
      updateFlags(state, result)
      break
    }

    // === 逻辑运算 ===
    case 'andl': {
      const result = readOperand(state, op0) & readOperand(state, op1)
      writeOperand(state, op1, result)
      updateFlags(state, result)
      break
    }
    case 'orl': {
      const result = readOperand(state, op0) | readOperand(state, op1)
      writeOperand(state, op1, result)
      updateFlags(state, result)
      break
    }
    case 'xorl': {
      const result = readOperand(state, op0) ^ readOperand(state, op1)
      writeOperand(state, op1, result)
      updateFlags(state, result)
      break
    }
    case 'notl': {
      const result = ~readOperand(state, op0)
      writeOperand(state, op0, result)
      updateFlags(state, result)
      break
    }

    // === 比较 & 跳转 ===
    case 'cmpl': {
      const a = readOperand(state, op1)  // 目标
      const b = readOperand(state, op0)  // 源
      const result = a - b
      updateFlags(state, result)
      break
    }
    case 'je': {
      if (state.flags.get('ZF')) {
        state.currentIndex = resolveJumpTarget(inst)
      }
      break
    }
    case 'jne': {
      if (!state.flags.get('ZF')) {
        state.currentIndex = resolveJumpTarget(inst)
      }
      break
    }
    case 'jg': {
      if (!state.flags.get('ZF') && !state.flags.get('SF')) {
        state.currentIndex = resolveJumpTarget(inst)
      }
      break
    }
    case 'jge': {
      if (!state.flags.get('SF')) {
        state.currentIndex = resolveJumpTarget(inst)
      }
      break
    }
    case 'jl': {
      if (state.flags.get('SF')) {
        state.currentIndex = resolveJumpTarget(inst)
      }
      break
    }
    case 'jle': {
      if (state.flags.get('ZF') || state.flags.get('SF')) {
        state.currentIndex = resolveJumpTarget(inst)
      }
      break
    }
    case 'jmp': {
      state.currentIndex = resolveJumpTarget(inst)
      break
    }

    // === 函数调用 ===
    case 'call': {
      pushStack(state, state.currentIndex + 1)  // 返回地址
      state.currentIndex = resolveJumpTarget(inst)
      break
    }
    case 'ret': {
      state.currentIndex = popStack(state)
      break
    }
    case 'leave': {
      // movl %ebp, %esp; popl %ebp
      const ebp = state.registers.get('ebp')!
      state.registers.set('esp', ebp)
      state.registers.set('ebp', popStack(state))
      break
    }

    // === 系统调用（x86 Linux syscall 模拟） ===
    case 'int': {
      if (operands[0]?.immediate === 0x80) {
        const eax = state.registers.get('eax')!
        if (eax === 1) {
          // exit(ebx)
          state.exitCode = state.registers.get('ebx')!
          state.halted = true
        } else if (eax === 4) {
          // write(ebx=fd, ecx=buf, edx=len)
          const ecx = state.registers.get('ecx')!
          const edx = state.registers.get('edx')!
          let str = ''
          for (let i = 0; i < edx; i++) {
            str += String.fromCharCode(state.memory[ecx + i] & 0xff)
          }
          state.output.push(str)
        }
      }
      break
    }

    default:
      // 未知指令：跳过
      break
  }
}

/** 解析跳转目标索引 */
function resolveJumpTarget(inst: Instruction): number {
  if (inst.operands.length === 0) return inst.index + 1
  const op = inst.operands[0]
  if (op.kind === 'label' && op.labelRef) {
    return labelMap.get(op.labelRef) ?? inst.index + 1
  }
  if (op.kind === 'immediate') {
    return op.immediate!
  }
  return inst.index + 1
}
