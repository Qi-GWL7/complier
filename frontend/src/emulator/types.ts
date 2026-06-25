// frontend/src/emulator/types.ts

/** AT&T 汇编指令的解析后表示 */
export interface Instruction {
  /** 行号（从 0 开始） */
  index: number
  /** 操作码助记符，小写，如 "movl", "addl", "pushl" */
  opcode: string
  /** 操作数数组，空数组表示无操作数 */
  operands: Operand[]
  /** 对应的标签（跳转目标），如 "loop" */
  label?: string
  /** 原始文本行 */
  raw: string
}

/** 操作数 */
export interface Operand {
  kind: OperandKind
  /** 寄存器名（当 kind 包含 register 时） */
  register?: RegisterName
  /** 立即数值 */
  immediate?: number
  /** 内存地址（绝对地址） */
  address?: number
  /** 位移量，用于 disp(base,index,scale) */
  displacement?: number
  /** 基址寄存器 */
  baseRegister?: RegisterName
  /** 变址寄存器 */
  indexRegister?: RegisterName
  /** 比例因子 (1,2,4,8) */
  scale?: number
  /** 标签名引用 */
  labelRef?: string
}

/** 操作数类型 */
export type OperandKind =
  | 'immediate'        // $42
  | 'register'         // %eax
  | 'memory'           // (%eax)
  | 'memory_disp'      // -4(%ebp)
  | 'memory_index'     // (%eax,%ebx,4)
  | 'label'            // loop, main

/** x86 32 位通用寄存器名 */
export type RegisterName =
  | 'eax' | 'ebx' | 'ecx' | 'edx'
  | 'esi' | 'edi' | 'esp' | 'ebp'
  | 'eip'

/** 标志位名称 */
export type FlagName = 'ZF' | 'SF' | 'OF'

/** 模拟器完整状态 */
export interface EmulatorState {
  /** 通用寄存器 + eip */
  registers: Map<RegisterName, number>
  /** 标志位 */
  flags: Map<FlagName, boolean>
  /** 4MB 线性地址空间 */
  memory: Uint8Array
  /** 当前指令索引 */
  currentIndex: number
  /** 是否正在运行 */
  running: boolean
  /** 是否已终止 */
  halted: boolean
  /** 退出码 */
  exitCode: number | null
  /** 输出缓冲区 */
  output: string[]
  /** 加载的指令列表 */
  instructions: Instruction[]
}
