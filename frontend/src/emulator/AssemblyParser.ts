// frontend/src/emulator/AssemblyParser.ts

import type { Instruction, Operand, OperandKind, RegisterName } from './types'

/** 已知寄存器集合 */
const REGISTERS = new Set<RegisterName>([
  'eax', 'ebx', 'ecx', 'edx', 'esi', 'edi', 'esp', 'ebp',
])

/** 判断字符串是否为有效寄存器名 */
function isRegister(s: string): s is RegisterName {
  return REGISTERS.has(s as RegisterName)
}

/** 从 AT&T 汇编文本解析为指令数组 */
export function parseAssembly(text: string): Instruction[] {
  const instructions: Instruction[] = []
  const lines = text.split('\n')
  const pendingLabels = new Map<number, string>()

  for (const raw of lines) {
    const trimmed = raw.trim()
    if (!trimmed) continue

    // 跳过伪指令和注释
    if (
      trimmed.startsWith('.') ||
      trimmed.startsWith('#') ||
      trimmed.startsWith('//')
    ) {
      continue
    }

    // 检查是否是标签定义（如 "loop:"）
    const labelMatch = trimmed.match(/^(\w[\w\d_]*):$/)
    if (labelMatch) {
      pendingLabels.set(instructions.length, labelMatch[1])
      continue
    }

    const inst = parseLine(trimmed)
    if (inst) {
      inst.index = instructions.length
      inst.raw = raw
      instructions.push(inst)
    }
  }

  // 将待定标签挂到对应指令上
  for (const [idx, label] of pendingLabels) {
    if (idx < instructions.length) {
      instructions[idx].label = label
    }
  }

  return instructions
}

/** 解析单行指令 */
function parseLine(line: string): Instruction | null {
  // 移除行内注释
  const commentIdx = line.indexOf('#')
  if (commentIdx >= 0) {
    line = line.substring(0, commentIdx).trim()
  }
  if (!line) return null

  // 分割操作码和操作数
  const parts = line.split(/\s+/)
  const opcode = parts[0].toLowerCase()
  // 操作码必须是合法的指令助记符（字母开头，仅含字母数字下划线）
  if (!/^[a-z]\w*$/.test(opcode)) return null
  const operandsStr = parts.slice(1).join('').replace(/,\s*/g, ',')

  const operands: Operand[] = []
  if (operandsStr) {
    // 按逗号分割操作数（注意括号内的逗号不分割）
    const operandParts = splitOperands(operandsStr)
    for (const opStr of operandParts) {
      const operand = parseOperand(opStr)
      if (operand) operands.push(operand)
    }
  }

  return {
    index: 0,
    opcode,
    operands,
    raw: line, // parseAssembly 会覆盖为原始行
  }
}

/** 按逗号分割操作数，保护括号内的逗号 */
function splitOperands(s: string): string[] {
  const result: string[] = []
  let depth = 0
  let current = ''
  for (const ch of s) {
    if (ch === '(') depth++
    if (ch === ')') depth--
    if (ch === ',' && depth === 0) {
      result.push(current)
      current = ''
    } else {
      current += ch
    }
  }
  if (current) result.push(current)
  return result
}

/** 解析单个操作数 */
function parseOperand(s: string): Operand | null {
  s = s.trim()
  if (!s) return null

  // 立即数：$42 或 $-4
  if (s.startsWith('$')) {
    const numStr = s.substring(1)
    // 仅接受十进制整数或十六进制数
    if (!/^-?\d+$/.test(numStr) && !/^0x[0-9a-fA-F]+$/.test(numStr)) return null
    return {
      kind: 'immediate',
      immediate: parseNumber(numStr),
    }
  }

  // 寄存器：%eax
  if (s.startsWith('%')) {
    const reg = s.substring(1).toLowerCase()
    if (isRegister(reg)) {
      return { kind: 'register', register: reg }
    }
  }

  // 内存寻址：(...) 或 disp(...)
  // 支持: (%eax), -4(%ebp), (%eax,%ebx,4), (%eax,%ebx)
  const memMatch = s.match(/^(-?\d+)?\((%\w+)(?:,\s*(%\w+)(?:,\s*(\d+))?)?\)$/)
  if (memMatch) {
    const displacement = memMatch[1] ? parseNumber(memMatch[1]) : 0
    const baseReg = memMatch[2].substring(1).toLowerCase()
    const indexReg = memMatch[3] ? memMatch[3].substring(1).toLowerCase() : undefined
    const scale = memMatch[4] ? parseInt(memMatch[4], 10) : undefined

    if (!isRegister(baseReg)) return null
    if (indexReg && !isRegister(indexReg)) return null

    if (indexReg && scale) {
      // 验证比例因子（x86 只允许 1,2,4,8）
      if (![1, 2, 4, 8].includes(scale)) return null
      return {
        kind: 'memory_index',
        displacement,
        baseRegister: baseReg,
        indexRegister: indexReg,
        scale,
      }
    }
    if (indexReg) {
      // 有变址寄存器但无显式比例因子，默认为 1
      return {
        kind: 'memory_index',
        displacement,
        baseRegister: baseReg,
        indexRegister: indexReg,
        scale: 1,
      }
    }
    if (displacement !== 0) {
      return {
        kind: 'memory_disp',
        displacement,
        baseRegister: baseReg,
      }
    }
    return {
      kind: 'memory',
      baseRegister: baseReg,
    }
  }

  // 可能是标签引用（如 "loop", "main"），以允许的范围判断
  if (/^[a-zA-Z_]\w*$/.test(s)) {
    return { kind: 'label', labelRef: s }
  }

  // 可能是绝对数字地址
  if (/^-?\d+$/.test(s)) {
    return {
      kind: 'immediate',
      immediate: parseNumber(s),
    }
  }

  return null
}

/** 安全解析数值（支持十进制和十六进制） */
function parseNumber(s: string): number {
  s = s.trim()
  if (s.startsWith('0x') || s.startsWith('0X')) {
    return parseInt(s, 16)
  }
  const val = parseInt(s, 10)
  return isNaN(val) ? 0 : val
}
