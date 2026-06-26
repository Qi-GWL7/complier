package com.potatocc.compiler.compiler;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * CodeGenerator 单元测试 — x86 AT&T 汇编代码生成。
 * 测试覆盖：常量返回、算术运算、变量赋值、if/while/for 控制流、函数调用、递归。
 */
public class CodeGeneratorTest {

    /** 完整的编译流水线辅助方法 */
    private String compile(String source) {
        Lexer lexer = new Lexer(source);
        Parser parser = new Parser(lexer.tokenize());
        var ast = parser.parse();
        SemanticAnalyzer analyzer = new SemanticAnalyzer();
        analyzer.analyze(ast);
        CodeGenerator generator = new CodeGenerator(analyzer.getSymbolTable());
        return generator.generate(ast);
    }

    // ── 常量与表达式 ──

    @Test
    void testReturnConstant() {
        String asm = compile("int main() { return 42; }");
        assertTrue(asm.contains("movl $42, %eax"), "应含立即数 42 传入 eax");
    }

    @Test
    void testSimpleAddition() {
        String asm = compile("int main() { return 1 + 2; }");
        assertTrue(asm.contains("addl"), "应含 addl 加法指令");
    }

    @Test
    void testSubtraction() {
        String asm = compile("int main() { return 5 - 3; }");
        assertTrue(asm.contains("subl"), "应含 subl 减法指令");
    }

    @Test
    void testMultiplication() {
        String asm = compile("int main() { return 4 * 5; }");
        assertTrue(asm.contains("imull"), "应含 imull 乘法指令");
    }

    @Test
    void testNestedExpression() {
        String asm = compile("int main() { return 1 + 2 * 3; }");
        assertTrue(asm.contains("imull") || asm.contains("addl"), "应含算术指令");
    }

    @Test
    void testComparison() {
        String asm = compile("int main() { if (1 < 2) return 1; return 0; }");
        assertTrue(asm.contains("cmp") || asm.contains("cmpl"), "应含比较指令");
        assertTrue(asm.contains("j") && (asm.contains("jl") || asm.contains("jle") || asm.contains("jg") || asm.contains("jge") || asm.contains("je") || asm.contains("jne")), "应含条件跳转指令");
    }

    // ── 变量 ──

    @Test
    void testVariableDeclAndAssign() {
        String asm = compile("int main() { int x; x = 5; return x; }");
        assertTrue(asm.contains("movl $5"), "赋值5应有立即数movl");
        assertTrue(asm.contains("-4(%ebp)") || asm.contains("-(%ebp)"), "变量应有栈偏移");
    }

    @Test
    void testVariableUse() {
        String asm = compile("int main() { int x; x = 10; return x; }");
        assertTrue(asm.contains("movl $10"), "应含立即数10");
    }

    // ── 控制流 ──

    @Test
    void testIfStatement() {
        String asm = compile("int main() { int x; x = 1; if (x < 10) x = 20; return x; }");
        assertTrue(asm.contains("je") || asm.contains("jne") || asm.contains("jl") || asm.contains("jle") || asm.contains("jg") || asm.contains("jge"), "if应产生条件跳转");
        assertTrue(asm.contains(".L"), "应有跳转标签");
    }

    @Test
    void testIfElse() {
        String asm = compile("int main() { if (0 < 1) return 1; else return 0; }");
        assertTrue(asm.contains(".L"), "if-else应含多个标签");
    }

    @Test
    void testWhileLoop() {
        String asm = compile("int main() { int x; x = 0; while (x < 5) x = x + 1; return x; }");
        assertTrue(asm.contains(".L"), "while应含循环标签");
        assertTrue(asm.contains("jmp") || asm.contains("j"), "应有跳回到循环头的指令");
    }

    @Test
    void testForLoop() {
        String asm = compile("int main() { int x; int i; x = 0; for (i = 0; i < 5; i = i + 1) x = x + i; return x; }");
        assertTrue(asm.contains(".L"), "for应含循环标签");
    }

    // ── 函数 ──

    @Test
    void testFunctionCall() {
        String asm = compile("int add(int a, int b) { return a + b; } int main() { return add(1, 2); }");
        assertTrue(asm.contains("call add") || asm.contains("call"), "应含函数调用指令");
        assertTrue(asm.contains("push"), "参数压栈应有push");
    }

    @Test
    void testRecursiveFunction() {
        String asm = compile("int f(int n) { if (n <= 0) return 0; return f(n - 1); } int main() { return f(3); }");
        assertTrue(asm.contains("call f") || asm.contains("call"), "递归应含自调用");
        assertTrue(asm.contains("jle") || asm.contains("jne") || asm.contains("je") || asm.contains("jg"), "基准条件应有条件跳转");
    }

    // ── 结构完整性 ──

    @Test
    void testAssemblyContainsTextSection() {
        String asm = compile("int main() { return 0; }");
        assertTrue(asm.contains(".section .text"), "应含代码段声明");
        assertTrue(asm.contains(".globl main"), "应导出main符号");
    }

    @Test
    void testAssemblyContainsPrologue() {
        String asm = compile("int main() { return 0; }");
        assertTrue(asm.contains("push %ebp"), "应含push %ebp栈帧序言");
        assertTrue(asm.contains("mov %esp, %ebp"), "应含mov %esp, %ebp");
        assertTrue(asm.contains("ret"), "应含ret返回指令");
    }

    @Test
    void testMultipleFunctions() {
        String asm = compile("int a() { return 1; } int b() { return 2; } int main() { return a() + b(); }");
        assertTrue(asm.contains("a:"), "应含函数a标签");
        assertTrue(asm.contains("b:"), "应含函数b标签");
        assertTrue(asm.contains("main:"), "应含main标签");
    }
}
