// frontend/src/emulator/__tests__/AssemblyParser.test.ts

import { describe, it, expect } from 'vitest'
import { parseAssembly } from '../AssemblyParser'

describe('AssemblyParser', () => {
  it('parses movl with two registers', () => {
    const result = parseAssembly('movl %eax, %ebx')
    expect(result).toHaveLength(1)
    expect(result[0].opcode).toBe('movl')
    expect(result[0].operands[0]).toMatchObject({ kind: 'register', register: 'eax' })
    expect(result[0].operands[1]).toMatchObject({ kind: 'register', register: 'ebx' })
  })

  it('parses immediate value', () => {
    const result = parseAssembly('movl $42, %eax')
    expect(result[0].operands[0]).toMatchObject({ kind: 'immediate', immediate: 42 })
    expect(result[0].operands[1]).toMatchObject({ kind: 'register', register: 'eax' })
  })

  it('parses pushl and popl', () => {
    const lines = `pushl %ebp\npopl %ebp`
    const result = parseAssembly(lines)
    expect(result).toHaveLength(2)
    expect(result[0].opcode).toBe('pushl')
    expect(result[1].opcode).toBe('popl')
  })

  it('parses memory displacement addressing', () => {
    const result = parseAssembly('movl %eax, -4(%ebp)')
    expect(result[0].operands[1]).toMatchObject({
      kind: 'memory_disp',
      displacement: -4,
      baseRegister: 'ebp',
    })
  })

  it('parses memory indirect addressing', () => {
    const result = parseAssembly('movl (%eax), %ebx')
    expect(result[0].operands[0]).toMatchObject({
      kind: 'memory',
      baseRegister: 'eax',
    })
  })

  it('parses indexed memory addressing', () => {
    const result = parseAssembly('movl (%eax,%ebx,4), %ecx')
    expect(result[0].operands[0]).toMatchObject({
      kind: 'memory_index',
      baseRegister: 'eax',
      indexRegister: 'ebx',
      scale: 4,
    })
  })

  it('skips directives and comments', () => {
    const lines = `.section .text\n# comment\n.globl main\n// another\nmovl $1, %eax`
    const result = parseAssembly(lines)
    expect(result).toHaveLength(1)
    expect(result[0].opcode).toBe('movl')
  })

  it('parses jump with label reference', () => {
    const result = parseAssembly('jmp loop')
    expect(result[0].operands[0]).toMatchObject({ kind: 'label', labelRef: 'loop' })
  })

  it('assigns labels to following instruction', () => {
    const lines = `movl $0, %eax\nloop:\naddl $1, %eax\ncmpl $10, %eax\njne loop`
    const result = parseAssembly(lines)
    expect(result[0].label).toBeUndefined()
    expect(result[1].label).toBe('loop')
    expect(result).toHaveLength(4)
  })

  it('handles hex immediates', () => {
    const result = parseAssembly('movl $0xff, %eax')
    expect(result[0].operands[0].immediate).toBe(255)
  })

  it('handles negative immediates', () => {
    const result = parseAssembly('subl $-8, %esp')
    expect(result[0].operands[0].immediate).toBe(-8)
  })

  it('returns empty array for blank input', () => {
    expect(parseAssembly('')).toEqual([])
    expect(parseAssembly('   \n  ')).toEqual([])
  })

  it('parses displacement with indexed addressing', () => {
    const result = parseAssembly('movl -4(%eax,%ebx,4), %ecx')
    expect(result[0].operands[0]).toMatchObject({
      kind: 'memory_index',
      displacement: -4,
      baseRegister: 'eax',
      indexRegister: 'ebx',
      scale: 4,
    })
  })

  it('parses indexed addressing with omitted scale (defaults to 1)', () => {
    const result = parseAssembly('movl (%eax,%ebx), %ecx')
    expect(result[0].operands[0]).toMatchObject({
      kind: 'memory_index',
      displacement: 0,
      baseRegister: 'eax',
      indexRegister: 'ebx',
      scale: 1,
    })
  })

  it('parses no-operand instructions like ret and nop', () => {
    const result = parseAssembly('ret')
    expect(result).toHaveLength(1)
    expect(result[0].opcode).toBe('ret')
    expect(result[0].operands).toEqual([])
  })

  it('returns empty for garbage input', () => {
    expect(parseAssembly('!@#$%')).toEqual([])
    expect(parseAssembly('%garbage')).toEqual([])
  })
})
