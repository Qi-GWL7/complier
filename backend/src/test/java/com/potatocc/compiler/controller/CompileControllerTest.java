package com.potatocc.compiler.controller;

import com.potatocc.compiler.dto.CompileRequest;
import com.potatocc.compiler.dto.CompileResult;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CompileControllerTest {

    private final CompileController controller = new CompileController();

    @Test
    void testSuccessfulCompilation() {
        CompileRequest req = new CompileRequest();
        req.setSourceCode("int main() { return 42; }");

        CompileResult result = controller.compile(req);

        assertTrue(result.isSuccess());
        assertNotNull(result.getTokens());
        assertNotNull(result.getAst());
        assertNotNull(result.getSymbols());
        assertNotNull(result.getAssembly());
    }

    @Test
    void testEmptySourceCode() {
        CompileRequest req = new CompileRequest();
        req.setSourceCode("");

        CompileResult result = controller.compile(req);

        // 空源码是合法的空程序，流水线应成功完成
        assertTrue(result.isSuccess());
        assertNotNull(result.getTokens());
        assertNotNull(result.getAst());
        assertNotNull(result.getSymbols());
        assertNotNull(result.getAssembly());
    }

    @Test
    void testNullSourceCode() {
        CompileRequest req = new CompileRequest();
        req.setSourceCode(null);

        CompileResult result = controller.compile(req);

        // Null 源码被 CompilerPipeline 转为空串，作为空程序成功处理
        assertTrue(result.isSuccess());
    }

    @Test
    void testLexerError() {
        CompileRequest req = new CompileRequest();
        req.setSourceCode("@ invalid");

        CompileResult result = controller.compile(req);

        assertFalse(result.isSuccess());
        assertNotNull(result.getErrors());
    }

    @Test
    void testParserErrorMissingSemicolon() {
        CompileRequest req = new CompileRequest();
        req.setSourceCode("int main() { return 42 }");

        CompileResult result = controller.compile(req);

        assertFalse(result.isSuccess());
        assertNotNull(result.getTokens()); // 词法阶段已成功
    }

    @Test
    void testSemanticErrorUndeclaredVariable() {
        CompileRequest req = new CompileRequest();
        req.setSourceCode("int main() { x = 1; return 0; }");

        CompileResult result = controller.compile(req);

        assertFalse(result.isSuccess());
    }

    @Test
    void testFullProgramWithIfElse() {
        CompileRequest req = new CompileRequest();
        req.setSourceCode(
            "int add(int a, int b) { return a + b; } " +
            "int main() { " +
            "  int x; x = 10; " +
            "  if (x > 5) { return add(x, 3); } " +
            "  else { return 0; } " +
            "}"
        );

        CompileResult result = controller.compile(req);

        assertTrue(result.isSuccess());
        assertNotNull(result.getAssembly());
    }
}
