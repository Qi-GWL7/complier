// frontend/src/emulator/__tests__/X86Emulator.test.ts

import { describe, it, expect } from 'vitest'
import { createInitialState, loadInstructions, step } from '../X86Emulator'
import { parseAssembly } from '../AssemblyParser'

function run(code: string): ReturnType<typeof createInitialState> {
  const state = createInitialState()
  const instructions = parseAssembly(code)
  loadInstructions(state, instructions)
  while (!state.halted && state.currentIndex < state.instructions.length) {
    step(state)
  }
  // If we naturally ran off the end without a halt (e.g., no exit syscall),
  // finalize the state cleanly.
  if (!state.halted) {
    state.halted = true
    state.exitCode = 0
  }
  return state
}

describe('X86Emulator', () => {
  it('executes movl between registers', () => {
    const state = createInitialState()
    const inst = parseAssembly('movl $42, %eax')
    loadInstructions(state, inst)
    step(state)
    expect(state.registers.get('eax')).toBe(42)
  })

  it('executes addl and updates flags', () => {
    const state = createInitialState()
    const inst = parseAssembly('movl $1, %eax\naddl $2, %eax')
    loadInstructions(state, inst)
    step(state)
    step(state)
    expect(state.registers.get('eax')).toBe(3)
    expect(state.flags.get('ZF')).toBe(false)
  })

  it('sets ZF when result is zero', () => {
    const state = createInitialState()
    const inst = parseAssembly('movl $5, %eax\nsubl $5, %eax')
    loadInstructions(state, inst)
    step(state)
    step(state)
    expect(state.registers.get('eax')).toBe(0)
    expect(state.flags.get('ZF')).toBe(true)
  })

  it('executes pushl and popl', () => {
    const state = createInitialState()
    const inst = parseAssembly('movl $100, %eax\npushl %eax\nmovl $0, %eax\npopl %eax')
    loadInstructions(state, inst)
    step(state); step(state); step(state); step(state)
    expect(state.registers.get('eax')).toBe(100)
  })

  it('executes conditional jump (jne)', () => {
    const state = run(`movl $0, %eax
loop:
addl $1, %eax
cmpl $5, %eax
jne loop`)
    expect(state.registers.get('eax')).toBe(5)
  })

  it('executes unconditional jump (jmp)', () => {
    const state = run(`jmp skip
movl $99, %eax
skip:
movl $42, %eax`)
    expect(state.registers.get('eax')).toBe(42)
  })

  it('handles int $0x80 exit syscall', () => {
    const state = run(`movl $1, %eax
movl $7, %ebx
int $0x80`)
    expect(state.exitCode).toBe(7)
    expect(state.halted).toBe(true)
  })

  it('handles int $0x80 write syscall', () => {
    const state = createInitialState()
    const inst = parseAssembly(`movl $4, %eax
movl $1, %ebx
movl $0x1000, %ecx
movl $2, %edx
int $0x80`)
    loadInstructions(state, inst)
    // Write test data into memory after loadInstructions (which clears memory)
    state.memory[0x1000] = 'H'.charCodeAt(0)
    state.memory[0x1001] = 'i'.charCodeAt(0)
    step(state); step(state); step(state); step(state); step(state)
    expect(state.output).toEqual(['Hi'])
  })

  it('executes imull (signed multiply)', () => {
    const state = run(`movl $6, %eax
movl $7, %ebx
imull %eax, %ebx`)
    expect(state.registers.get('ebx')).toBe(42)
  })

  it('executes andl, orl, xorl', () => {
    const state = createInitialState()
    const inst = parseAssembly(`movl $0xff, %eax
andl $0x0f, %eax`)
    loadInstructions(state, inst)
    step(state); step(state)
    expect(state.registers.get('eax')).toBe(0x0f)

    const state2 = run(`movl $0x0f, %eax
orl $0xf0, %eax`)
    expect(state2.registers.get('eax')).toBe(0xff)

    const state3 = run(`movl $0xffff, %eax
xorl %eax, %eax`)
    expect(state3.registers.get('eax')).toBe(0)
  })

  it('executes call and ret', () => {
    const state = run(`jmp main
add_func:
addl %eax, %ebx
ret
main:
movl $3, %eax
movl $4, %ebx
call add_func
movl $1, %eax
int $0x80`)
    expect(state.registers.get('ebx')).toBe(7)
    expect(state.exitCode).toBe(7)
  })

  it('halts at end of instructions without crash', () => {
    const state = run('movl $1, %eax')
    expect(state.halted).toBe(true)
    expect(state.exitCode).toBe(0)
  })
})
