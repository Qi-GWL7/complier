package com.potatocc.compiler.compiler;

import com.potatocc.compiler.compiler.model.Token;
import com.potatocc.compiler.compiler.model.TokenType;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class LexerTest {

    @Test
    void testSingleKeyword() {
        Lexer lexer = new Lexer("int");
        List<Token> tokens = lexer.tokenize();
        assertEquals(2, tokens.size());
        assertEquals(TokenType.KEYWORD, tokens.get(0).getType());
        assertEquals("int", tokens.get(0).getLexeme());
        assertEquals(TokenType.EOF, tokens.get(1).getType());
    }

    @Test
    void testNumber() {
        Lexer lexer = new Lexer("123");
        List<Token> tokens = lexer.tokenize();
        assertEquals(2, tokens.size());
        assertEquals(TokenType.NUMBER, tokens.get(0).getType());
        assertEquals("123", tokens.get(0).getLexeme());
    }

    @Test
    void testOperators() {
        Lexer lexer = new Lexer("+ - * / % = ! < > & | == != <= >= && ||");
        List<Token> tokens = lexer.tokenize();
        assertEquals(18, tokens.size()); // 17 operators + EOF

        // 11 single-char operators
        assertOperator(tokens.get(0),  "+");
        assertOperator(tokens.get(1),  "-");
        assertOperator(tokens.get(2),  "*");
        assertOperator(tokens.get(3),  "/");
        assertOperator(tokens.get(4),  "%");
        assertOperator(tokens.get(5),  "=");
        assertOperator(tokens.get(6),  "!");
        assertOperator(tokens.get(7),  "<");
        assertOperator(tokens.get(8),  ">");
        assertOperator(tokens.get(9),  "&");
        assertOperator(tokens.get(10), "|");

        // 6 double-char operators
        assertOperator(tokens.get(11), "==");
        assertOperator(tokens.get(12), "!=");
        assertOperator(tokens.get(13), "<=");
        assertOperator(tokens.get(14), ">=");
        assertOperator(tokens.get(15), "&&");
        assertOperator(tokens.get(16), "||");

        // EOF
        assertEquals(TokenType.EOF, tokens.get(17).getType());
        assertEquals("", tokens.get(17).getLexeme());
    }

    @Test
    void testDelimiters() {
        Lexer lexer = new Lexer("( ) { } ; ,");
        List<Token> tokens = lexer.tokenize();
        assertEquals(7, tokens.size()); // 6 delimiters + EOF
        assertEquals(TokenType.DELIMITER, tokens.get(0).getType());
        assertEquals("(", tokens.get(0).getLexeme());
        assertEquals(";", tokens.get(4).getLexeme());
        assertFalse(lexer.hasErrors());
    }

    @Test
    void testCommentSkipped() {
        Lexer lexer = new Lexer("int x; /* this is a comment */ int y;");
        List<Token> tokens = lexer.tokenize();
        // int x ; int y ; EOF = 7 tokens
        assertEquals(7, tokens.size());
        assertEquals("int", tokens.get(0).getLexeme());
        assertEquals("x", tokens.get(1).getLexeme());
        assertEquals("int", tokens.get(3).getLexeme());
        assertEquals("y", tokens.get(4).getLexeme());
        assertFalse(lexer.hasErrors());
    }

    @Test
    void testUnclosedComment() {
        Lexer lexer = new Lexer("/* unclosed");
        List<Token> tokens = lexer.tokenize();
        assertTrue(lexer.hasErrors());
        assertEquals(1, lexer.getErrors().size());
        assertTrue(lexer.getErrors().get(0).contains("未闭合的注释"));
        assertEquals(1, tokens.size());
        assertEquals(TokenType.EOF, tokens.get(0).getType());
    }

    @Test
    void testInvalidCharacter() {
        Lexer lexer = new Lexer("@");
        List<Token> tokens = lexer.tokenize();
        // 词法错误存储在 Lexer 内部，tokenize 仍返回空列表 + EOF
        assertTrue(lexer.hasErrors());
        assertEquals(1, lexer.getErrors().size());
        assertTrue(lexer.getErrors().get(0).contains("@"));
        assertEquals(1, tokens.size());
        assertEquals(TokenType.EOF, tokens.get(0).getType());
    }

    @Test
    void testEmptyInput() {
        Lexer lexer = new Lexer("");
        List<Token> tokens = lexer.tokenize();
        assertEquals(1, tokens.size());
        assertEquals(TokenType.EOF, tokens.get(0).getType());
    }

    @Test
    void testSingleLineComment() {
        Lexer lexer = new Lexer("int x; // this is a comment\nint y;");
        List<Token> tokens = lexer.tokenize();
        // int x ; int y ; EOF = 7 tokens, comment ignored
        assertEquals(7, tokens.size());
        assertEquals("int", tokens.get(0).getLexeme());
        assertEquals("x", tokens.get(1).getLexeme());
        assertEquals(";", tokens.get(2).getLexeme());
        assertEquals("int", tokens.get(3).getLexeme());
        assertEquals("y", tokens.get(4).getLexeme());
        assertFalse(lexer.hasErrors());
    }

    @Test
    void testSingleLineCommentOnly() {
        Lexer lexer = new Lexer("// just a comment");
        List<Token> tokens = lexer.tokenize();
        assertEquals(1, tokens.size());
        assertEquals(TokenType.EOF, tokens.get(0).getType());
        assertFalse(lexer.hasErrors());
    }

    @Test
    void testSingleLineCommentAtEndOfLine() {
        Lexer lexer = new Lexer("int x = 42; // answer");
        List<Token> tokens = lexer.tokenize();
        // int x = 42 ; EOF = 6 tokens
        assertEquals(6, tokens.size());
        assertEquals("int", tokens.get(0).getLexeme());
        assertEquals("x", tokens.get(1).getLexeme());
        assertEquals("=", tokens.get(2).getLexeme());
        assertEquals("42", tokens.get(3).getLexeme());
        assertEquals(";", tokens.get(4).getLexeme());
        assertFalse(lexer.hasErrors());
    }

    private void assertOperator(Token token, String expectedLexeme) {
        assertEquals(TokenType.OPERATOR, token.getType());
        assertEquals(expectedLexeme, token.getLexeme());
    }
}
