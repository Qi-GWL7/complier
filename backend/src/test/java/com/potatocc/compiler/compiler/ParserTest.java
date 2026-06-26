package com.potatocc.compiler.compiler;

import com.potatocc.compiler.compiler.model.AstNode;
import com.potatocc.compiler.compiler.model.AstNodeType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ParserTest {

    @Test
    void testSingleNumber() {
        Lexer lexer = new Lexer("42");
        Parser parser = new Parser(lexer.tokenize());
        AstNode program = parser.parse();
        assertNotNull(program);
        assertEquals(AstNodeType.PROGRAM, program.getType());
        assertEquals(1, program.getChildren().size());
        assertEquals(AstNodeType.NUMBER, program.getChildren().get(0).getType());
        assertEquals("42", program.getChildren().get(0).getValue());
    }

    @Test
    void testBinaryExpression() {
        Lexer lexer = new Lexer("1 + 2 * 3");
        Parser parser = new Parser(lexer.tokenize());
        AstNode program = parser.parse();
        assertEquals(1, program.getChildren().size());
        AstNode expr = program.getChildren().get(0);
        assertEquals(AstNodeType.BINARY_EXPR, expr.getType());
        assertEquals("+", expr.getValue());
        // left should be NUMBER "1"
        assertEquals(AstNodeType.NUMBER, expr.getChildren().get(0).getType());
        assertEquals("1", expr.getChildren().get(0).getValue());
        // right should be BINARY_EXPR "*" with children NUMBER "2" and NUMBER "3"
        AstNode right = expr.getChildren().get(1);
        assertEquals(AstNodeType.BINARY_EXPR, right.getType());
        assertEquals("*", right.getValue());
        assertEquals(AstNodeType.NUMBER, right.getChildren().get(0).getType());
        assertEquals("2", right.getChildren().get(0).getValue());
        assertEquals(AstNodeType.NUMBER, right.getChildren().get(1).getType());
        assertEquals("3", right.getChildren().get(1).getValue());
    }

    @Test
    void testUnaryExpression() {
        Lexer lexer = new Lexer("-5");
        Parser parser = new Parser(lexer.tokenize());
        AstNode program = parser.parse();
        assertEquals(1, program.getChildren().size());
        AstNode unary = program.getChildren().get(0);
        assertEquals(AstNodeType.UNARY_EXPR, unary.getType());
        assertEquals("-", unary.getValue());
        assertEquals(1, unary.getChildren().size());
        assertEquals(AstNodeType.NUMBER, unary.getChildren().get(0).getType());
        assertEquals("5", unary.getChildren().get(0).getValue());
    }

    @Test
    void testLogicalNotExpression() {
        Lexer lexer = new Lexer("!0");
        Parser parser = new Parser(lexer.tokenize());
        AstNode program = parser.parse();
        assertEquals(1, program.getChildren().size());
        AstNode unary = program.getChildren().get(0);
        assertEquals(AstNodeType.UNARY_EXPR, unary.getType());
        assertEquals("!", unary.getValue());
        assertEquals(1, unary.getChildren().size());
        assertEquals(AstNodeType.NUMBER, unary.getChildren().get(0).getType());
        assertEquals("0", unary.getChildren().get(0).getValue());
    }

    @Test
    void testParenthesizedExpression() {
        Lexer lexer = new Lexer("(1 + 2)");
        Parser parser = new Parser(lexer.tokenize());
        AstNode program = parser.parse();
        assertEquals(1, program.getChildren().size());
        AstNode expr = program.getChildren().get(0);
        assertEquals(AstNodeType.BINARY_EXPR, expr.getType());
        assertEquals("+", expr.getValue());
        assertEquals(AstNodeType.NUMBER, expr.getChildren().get(0).getType());
        assertEquals("1", expr.getChildren().get(0).getValue());
        assertEquals(AstNodeType.NUMBER, expr.getChildren().get(1).getType());
        assertEquals("2", expr.getChildren().get(1).getValue());
    }

    @Test
    void testVarDecl() {
        Lexer lexer = new Lexer("int x = 5;");
        Parser parser = new Parser(lexer.tokenize());
        AstNode program = parser.parse();
        assertEquals(1, program.getChildren().size());
        AstNode varDecl = program.getChildren().get(0);
        assertEquals(AstNodeType.VAR_DECL, varDecl.getType());
        assertEquals("x", varDecl.getValue());
        assertEquals(1, varDecl.getChildren().size());
        assertEquals(AstNodeType.NUMBER, varDecl.getChildren().get(0).getType());
        assertEquals("5", varDecl.getChildren().get(0).getValue());
    }

    @Test
    void testReturn() {
        Lexer lexer = new Lexer("return 42;");
        Parser parser = new Parser(lexer.tokenize());
        AstNode program = parser.parse();
        assertEquals(1, program.getChildren().size());
        AstNode ret = program.getChildren().get(0);
        assertEquals(AstNodeType.RETURN, ret.getType());
        assertEquals("return", ret.getValue());
        assertEquals(1, ret.getChildren().size());
        assertEquals(AstNodeType.NUMBER, ret.getChildren().get(0).getType());
        assertEquals("42", ret.getChildren().get(0).getValue());
    }

    @Test
    void testFunctionCall() {
        Lexer lexer = new Lexer("foo(1, 2)");
        Parser parser = new Parser(lexer.tokenize());
        AstNode program = parser.parse();
        assertEquals(1, program.getChildren().size());
        AstNode call = program.getChildren().get(0);
        assertEquals(AstNodeType.FUNC_CALL, call.getType());
        assertEquals("foo", call.getValue());
        assertEquals(2, call.getChildren().size());
        assertEquals(AstNodeType.NUMBER, call.getChildren().get(0).getType());
        assertEquals("1", call.getChildren().get(0).getValue());
        assertEquals(AstNodeType.NUMBER, call.getChildren().get(1).getType());
        assertEquals("2", call.getChildren().get(1).getValue());
    }

    @Test
    void testComparison() {
        Lexer lexer = new Lexer("x > 5");
        Parser parser = new Parser(lexer.tokenize());
        AstNode program = parser.parse();
        assertEquals(1, program.getChildren().size());
        AstNode comp = program.getChildren().get(0);
        assertEquals(AstNodeType.BINARY_EXPR, comp.getType());
        assertEquals(">", comp.getValue());
        assertEquals(AstNodeType.IDENTIFIER, comp.getChildren().get(0).getType());
        assertEquals("x", comp.getChildren().get(0).getValue());
        assertEquals(AstNodeType.NUMBER, comp.getChildren().get(1).getType());
        assertEquals("5", comp.getChildren().get(1).getValue());
    }

    @Test
    void testEmptyInput() {
        Lexer lexer = new Lexer("");
        Parser parser = new Parser(lexer.tokenize());
        AstNode program = parser.parse();
        assertNotNull(program);
        assertEquals(AstNodeType.PROGRAM, program.getType());
        assertEquals(0, program.getChildren().size());
    }

    @Test
    void testKeywordFollowedByNumber() {
        Lexer lexer = new Lexer("int 123");
        Parser parser = new Parser(lexer.tokenize());
        assertThrows(ParserException.class, () -> parser.parse());
    }

    @Test
    void testSyntaxError() {
        Lexer lexer = new Lexer("int x = ;");
        Parser parser = new Parser(lexer.tokenize());
        RuntimeException ex = assertThrows(RuntimeException.class, parser::parse);
        assertTrue(ex.getMessage().contains("语法错误"));
    }

    @Test
    void testUnsupportedKeyword() {
        Lexer lexer = new Lexer("void f() {}");
        Parser parser = new Parser(lexer.tokenize());
        assertThrows(ParserException.class, () -> parser.parse());
    }

    @Test
    void testReturnWithoutValue() {
        Lexer lexer = new Lexer("return;");
        Parser parser = new Parser(lexer.tokenize());
        AstNode program = parser.parse();
        assertEquals(1, program.getChildren().size());
        AstNode ret = program.getChildren().get(0);
        assertEquals(AstNodeType.RETURN, ret.getType());
        assertEquals(0, ret.getChildren().size());
    }

    @Test
    void testAssign() {
        Lexer lexer = new Lexer("x = 10;");
        Parser parser = new Parser(lexer.tokenize());
        AstNode program = parser.parse();
        assertEquals(1, program.getChildren().size());
        AstNode assign = program.getChildren().get(0);
        assertEquals(AstNodeType.ASSIGN, assign.getType());
        assertEquals("x", assign.getValue());
        assertEquals(2, assign.getChildren().size());
        assertEquals(AstNodeType.IDENTIFIER, assign.getChildren().get(0).getType());
        assertEquals("x", assign.getChildren().get(0).getValue());
        assertEquals(AstNodeType.NUMBER, assign.getChildren().get(1).getType());
        assertEquals("10", assign.getChildren().get(1).getValue());
    }

    @Test
    void testIfStatement() {
        Lexer lexer = new Lexer("if (x > 0) { return 1; } else { return 0; }");
        Parser parser = new Parser(lexer.tokenize());
        AstNode program = parser.parse();
        assertEquals(1, program.getChildren().size());
        AstNode ifNode = program.getChildren().get(0);
        assertEquals(AstNodeType.IF_STMT, ifNode.getType());
        // should have 3 children: condition, thenBranch, elseBranch
        assertEquals(3, ifNode.getChildren().size());
        // condition
        assertEquals(AstNodeType.BINARY_EXPR, ifNode.getChildren().get(0).getType());
        assertEquals(">", ifNode.getChildren().get(0).getValue());
        // then branch (block with return)
        assertEquals(AstNodeType.BLOCK, ifNode.getChildren().get(1).getType());
        // else branch (block with return)
        assertEquals(AstNodeType.BLOCK, ifNode.getChildren().get(2).getType());
    }

    @Test
    void testFunctionDef() {
        Lexer lexer = new Lexer("int add(int a, int b) { return a + b; }");
        Parser parser = new Parser(lexer.tokenize());
        AstNode program = parser.parse();
        assertEquals(1, program.getChildren().size());
        AstNode func = program.getChildren().get(0);
        assertEquals(AstNodeType.FUNC_DEF, func.getType());
        assertEquals("add", func.getValue());
        // should have 2 children: params block, body block
        assertEquals(2, func.getChildren().size());
        // params block
        AstNode params = func.getChildren().get(0);
        assertEquals(AstNodeType.PARAMS, params.getType());
        assertEquals("params", params.getValue());
        assertEquals(2, params.getChildren().size());
        // body block
        assertEquals(AstNodeType.BLOCK, func.getChildren().get(1).getType());
    }

    @Test
    void testWhileLoop() {
        Lexer lexer = new Lexer("while (x > 0) { x = x - 1; }");
        Parser parser = new Parser(lexer.tokenize());
        AstNode program = parser.parse();
        assertEquals(1, program.getChildren().size());
        AstNode whileNode = program.getChildren().get(0);
        assertEquals(AstNodeType.WHILE_STMT, whileNode.getType());
        assertEquals("while", whileNode.getValue());
        // should have 2 children: condition, body
        assertEquals(2, whileNode.getChildren().size());
        // condition
        AstNode cond = whileNode.getChildren().get(0);
        assertEquals(AstNodeType.BINARY_EXPR, cond.getType());
        assertEquals(">", cond.getValue());
        // body (block with assign)
        assertEquals(AstNodeType.BLOCK, whileNode.getChildren().get(1).getType());
    }

    @Test
    void testForLoop() {
        Lexer lexer = new Lexer("for (int i = 0; i < 10; i = i + 1) { x = x + i; }");
        Parser parser = new Parser(lexer.tokenize());
        AstNode program = parser.parse();
        assertEquals(1, program.getChildren().size());
        AstNode forNode = program.getChildren().get(0);
        assertEquals(AstNodeType.FOR_STMT, forNode.getType());
        assertEquals("for", forNode.getValue());
        // should have 4 children: init, condition, update, body
        assertEquals(4, forNode.getChildren().size());
        // init (VAR_DECL)
        assertEquals(AstNodeType.VAR_DECL, forNode.getChildren().get(0).getType());
        // condition (BINARY_EXPR)
        assertEquals(AstNodeType.BINARY_EXPR, forNode.getChildren().get(1).getType());
        assertEquals("<", forNode.getChildren().get(1).getValue());
        // update (ASSIGN)
        assertEquals(AstNodeType.ASSIGN, forNode.getChildren().get(2).getType());
        // body (BLOCK)
        assertEquals(AstNodeType.BLOCK, forNode.getChildren().get(3).getType());
    }

    @Test
    void testIfWithoutElse() {
        Lexer lexer = new Lexer("if (1) { return 2; }");
        Parser parser = new Parser(lexer.tokenize());
        AstNode program = parser.parse();
        assertEquals(1, program.getChildren().size());
        AstNode ifNode = program.getChildren().get(0);
        assertEquals(AstNodeType.IF_STMT, ifNode.getType());
        // should have exactly 2 children: condition, thenBranch (no else)
        assertEquals(2, ifNode.getChildren().size());
        assertEquals(AstNodeType.NUMBER, ifNode.getChildren().get(0).getType());
        assertEquals(AstNodeType.BLOCK, ifNode.getChildren().get(1).getType());
    }
}
