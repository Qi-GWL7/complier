package com.potatocc.compiler.compiler;

import com.potatocc.compiler.dto.CompileResult;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * CompilerPipeline 单元测试 — 流水线编排、部分结果返回、错误处理。
 */
public class CompilerPipelineTest {

    private final CompilerPipeline pipeline = new CompilerPipeline();

    // ── 成功路径 ──

    @Test
    void testSuccessfulCompilation() {
        CompileResult result = pipeline.compile("int main() { return 42; }");
        assertTrue(result.isSuccess(), "应编译成功");
        assertNotNull(result.getTokens(), "tokens 不应为 null");
        assertNotNull(result.getAst(), "ast 不应为 null");
        assertNotNull(result.getSymbols(), "symbols 不应为 null");
        assertNotNull(result.getAssembly(), "assembly 不应为 null");
        assertTrue(result.getAssembly().contains(".section .text"), "assembly 应含代码段");
        assertTrue(result.getAssembly().contains("main:"), "assembly 应含 main 标签");
    }

    @Test
    void testEmptySource() {
        CompileResult result = pipeline.compile("");
        assertTrue(result.isSuccess(), "空代码应编译成功（无函数定义）");
        assertNotNull(result.getTokens());
        assertNotNull(result.getAst());
    }

    // ── 词法错误 ──

    @Test
    void testLexerError() {
        CompileResult result = pipeline.compile("int main() { return @; }");
        assertFalse(result.isSuccess(), "非法字符应报错");
        assertNotNull(result.getErrors(), "errors 不应为 null");
        assertTrue(result.getErrors().size() > 0, "应至少有一条错误");
        assertTrue(result.getErrors().get(0).contains("词法错误"), "错误消息应包含'词法错误'");
        assertNull(result.getTokens(), "词法错误时 tokens 应为 null");
        assertNull(result.getAst(), "词法错误时 ast 应为 null");
        assertNull(result.getSymbols(), "词法错误时 symbols 应为 null");
        assertNull(result.getAssembly(), "词法错误时 assembly 应为 null");
    }

    // ── 语法错误 ──

    @Test
    void testParserError() {
        CompileResult result = pipeline.compile("int main() { return }");
        assertFalse(result.isSuccess(), "语法错误应报错");
        assertNotNull(result.getErrors());
        assertTrue(result.getErrors().size() > 0);
        assertTrue(result.getErrors().get(0).contains("语法错误"), "错误消息应包含'语法错误'");
        assertNotNull(result.getTokens(), "语法错误时 tokens 应有值（词法阶段已成功）");
        assertNull(result.getAst(), "语法错误时 ast 应为 null");
        assertNull(result.getSymbols(), "语法错误时 symbols 应为 null");
        assertNull(result.getAssembly(), "语法错误时 assembly 应为 null");
    }

    @Test
    void testParserErrorUnmatchedBrace() {
        CompileResult result = pipeline.compile("int main() { return 0;");
        assertFalse(result.isSuccess(), "缺少 } 应报语法错误");
        assertTrue(result.getErrors().get(0).contains("语法错误"));
        assertNull(result.getAst());
    }

    // ── 语义错误 ──

    @Test
    void testSemanticErrorUndeclaredVariable() {
        CompileResult result = pipeline.compile("int main() { x = 5; return 0; }");
        assertFalse(result.isSuccess(), "未声明变量应报语义错误");
        assertNotNull(result.getErrors());
        assertTrue(result.getErrors().get(0).contains("语义错误"), "错误消息应包含'语义错误'");
        assertNotNull(result.getTokens(), "语义错误时 tokens 应有值");
        assertNotNull(result.getAst(), "语义错误时 ast 应有值");
        assertNotNull(result.getSymbols(), "语义错误时 symbols 应有值");
        assertNull(result.getAssembly(), "语义错误时 assembly 应为 null");
    }

    @Test
    void testSemanticErrorFunctionRedefinition() {
        CompileResult result = pipeline.compile("int f() { return 1; } int f() { return 2; } int main() { return f(); }");
        assertFalse(result.isSuccess());
        assertTrue(result.getErrors().get(0).contains("语义错误"));
        assertTrue(result.getErrors().get(0).contains("重复定义"));
        assertNull(result.getAssembly());
    }

    // ── 复杂代码 ──

    @Test
    void testFullProgram() {
        String src = "int add(int a, int b) { return a + b; } "
                + "int main() { int x; int y; x = 3; y = 4; return add(x, y); }";
        CompileResult result = pipeline.compile(src);
        assertTrue(result.isSuccess(), "完整程序应编译成功");
        assertNotNull(result.getAssembly());
        assertTrue(result.getAssembly().contains("add:"), "应含 add 函数");
        assertTrue(result.getAssembly().contains("call add"), "应含 add 调用");
    }

    // ── 四元式 ──

    @Test
    void testQuadruplesGenerated() {
        CompileResult result = pipeline.compile("int main() { int a; a = 3; return a; }");
        assertTrue(result.isSuccess(), "应编译成功");
        assertNotNull(result.getQuadruples(), "quadruples 不应为 null");
        assertFalse(result.getQuadruples().isEmpty(), "quadruples 不应为空");

        // 验证包含赋值四元式 (=, 3, , a)
        boolean hasAssign = result.getQuadruples().stream()
                .anyMatch(q -> "=".equals(q.getOp()) && "3".equals(q.getArg1()) && "a".equals(q.getResult()));
        assertTrue(hasAssign, "应包含 (=, 3, , a) 四元式");

        // 验证包含返回四元式 (return, a, , )
        boolean hasReturn = result.getQuadruples().stream()
                .anyMatch(q -> "return".equals(q.getOp()) && "a".equals(q.getArg1()));
        assertTrue(hasReturn, "应包含 (return, a, , ) 四元式");
    }

    @Test
    void testQuadruplesForBinaryExpr() {
        CompileResult result = pipeline.compile("int main() { int a; int b; a = 3; b = a + 1; return b; }");
        assertTrue(result.isSuccess());
        assertNotNull(result.getQuadruples());

        // 验证包含加法四元式 (+, a, 1, tN)
        boolean hasAdd = result.getQuadruples().stream()
                .anyMatch(q -> "+".equals(q.getOp()) && "a".equals(q.getArg1()) && "1".equals(q.getArg2()));
        assertTrue(hasAdd, "应包含 (+, a, 1, tN) 四元式");
    }

    @Test
    void testQuadruplesForIfStmt() {
        CompileResult result = pipeline.compile("int main() { int x; x = 5; if (x > 3) { return 1; } return 0; }");
        assertTrue(result.isSuccess());
        assertNotNull(result.getQuadruples());

        // 验证包含条件跳转 (jz, ...)
        boolean hasJz = result.getQuadruples().stream()
                .anyMatch(q -> "jz".equals(q.getOp()));
        assertTrue(hasJz, "应包含 jz 条件跳转四元式");
    }

    @Test
    void testQuadruplesNullOnSemanticError() {
        CompileResult result = pipeline.compile("int main() { x = 5; return 0; }");
        assertFalse(result.isSuccess(), "未声明变量应报语义错误");
        assertNull(result.getQuadruples(), "语义错误时 quadruples 应为 null");
    }
}
