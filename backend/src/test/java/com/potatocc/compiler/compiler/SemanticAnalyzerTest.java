package com.potatocc.compiler.compiler;

import com.potatocc.compiler.compiler.model.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SemanticAnalyzerTest {

    private AstNode compileAndAnalyze(String code) {
        Lexer lexer = new Lexer(code);
        Parser parser = new Parser(lexer.tokenize());
        AstNode ast = parser.parse();
        SemanticAnalyzer analyzer = new SemanticAnalyzer();
        analyzer.analyze(ast);
        return ast;
    }

    @Test
    void testVarDeclAndUse() {
        AstNode ast = compileAndAnalyze("int x = 5; x = 10;");
        // 不应抛出异常
    }

    @Test
    void testUndefinedVariable() {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> compileAndAnalyze("x = 5;"));
        assertTrue(ex.getMessage().contains("未定义"));
    }

    @Test
    void testDuplicateDecl() {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> compileAndAnalyze("int x = 1; int x = 2;"));
        assertTrue(ex.getMessage().contains("重复定义"));
    }

    @Test
    void testFunctionCallParamCount() {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            compileAndAnalyze("int add(int a, int b) { return a + b; } add(1);");
        });
        assertTrue(ex.getMessage().contains("参数"));
    }

    @Test
    void testRecursiveFunction() {
        // 不应抛出异常
        compileAndAnalyze("int f(int n) { if (n <= 0) return 0; return f(n - 1); }");
    }

    @Test
    void testValidAssignSameType() {
        // 同类型赋值不应抛出异常
        assertDoesNotThrow(() -> compileAndAnalyze("int x = 5; x = 10;"));
    }
}
