package com.potatocc.compiler.compiler;

import com.potatocc.compiler.compiler.model.Token;
import com.potatocc.compiler.compiler.model.TokenType;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Lexer {
    private static final Set<String> KEYWORDS = Set.of(
        "int", "if", "else", "while", "for", "return", "void"
    );

    private static final Set<String> DOUBLE_OPERATORS = Set.of(
        "==", "!=", "<=", ">=", "&&", "||"
    );

    private final String source;
    private final List<String> errors = new ArrayList<>();
    private int pos;
    private int line;
    private int column;

    public Lexer(String source) {
        this.source = (source != null ? source : "").replace("\r\n", "\n").replace("\r", "\n");
        this.pos = 0;
        this.line = 1;
        this.column = 1;
    }

    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();
        while (pos < source.length()) {
            char ch = source.charAt(pos);
            if (Character.isWhitespace(ch)) {
                advance();
                continue;
            }
            if (Character.isLetter(ch) || ch == '_') {
                tokens.add(readIdentifierOrKeyword());
                continue;
            }
            if (Character.isDigit(ch)) {
                tokens.add(readNumber());
                continue;
            }
            if (ch == '/') {
                handleCommentOrSlash(tokens);
                continue;
            }
            if (isOperatorChar(ch)) {
                tokens.add(readOperator());
                continue;
            }
            if (isDelimiter(ch)) {
                int startLine = line, startCol = column;
                char delimCh = source.charAt(pos);
                advance();
                tokens.add(new Token(TokenType.DELIMITER, String.valueOf(delimCh), startLine, startCol));
                continue;
            }
            advance();
            errors.add(String.format("[%d:%d] 词法错误: 无法识别的字符 '%c'", line, column - 1, ch));
        }
        tokens.add(new Token(TokenType.EOF, "", line, column));
        return tokens;
    }

    public boolean hasErrors() { return !errors.isEmpty(); }
    public List<String> getErrors() { return errors; }

    private Token readIdentifierOrKeyword() {
        int startLine = line, startCol = column;
        StringBuilder sb = new StringBuilder();
        while (pos < source.length() && (Character.isLetterOrDigit(source.charAt(pos)) || source.charAt(pos) == '_')) {
            sb.append(source.charAt(pos));
            advance();
        }
        String word = sb.toString();
        TokenType type = KEYWORDS.contains(word) ? TokenType.KEYWORD : TokenType.IDENTIFIER;
        return new Token(type, word, startLine, startCol);
    }

    private Token readNumber() {
        int startLine = line, startCol = column;
        StringBuilder sb = new StringBuilder();
        while (pos < source.length() && Character.isDigit(source.charAt(pos))) {
            sb.append(source.charAt(pos));
            advance();
        }
        return new Token(TokenType.NUMBER, sb.toString(), startLine, startCol);
    }

    private boolean isOperatorChar(char ch) {
        return "+-*%=!<>&|".indexOf(ch) >= 0;
    }

    private Token readOperator() {
        int startLine = line, startCol = column;
        char ch = source.charAt(pos);
        advance();
        // 双字符运算符
        if (pos < source.length()) {
            String two = "" + ch + source.charAt(pos);
            if (DOUBLE_OPERATORS.contains(two)) {
                advance();
                return new Token(TokenType.OPERATOR, two, startLine, startCol);
            }
        }
        return new Token(TokenType.OPERATOR, String.valueOf(ch), startLine, startCol);
    }

    private boolean isDelimiter(char ch) {
        return "(){};,".indexOf(ch) >= 0;
    }

    private void handleCommentOrSlash(List<Token> tokens) {
        int startLine = line, startCol = column;
        advance(); // skip '/'
        if (pos < source.length() && source.charAt(pos) == '*') {
            advance(); // skip '*'
            // skip comment content until */
            while (pos < source.length()) {
                if (source.charAt(pos) == '*' && pos + 1 < source.length() && source.charAt(pos + 1) == '/') {
                    advance(); // skip '*'
                    advance(); // skip '/'
                    return;
                }
                advance();
            }
            errors.add(String.format("[%d:%d] 词法错误: 未闭合的注释", startLine, startCol));
        } else if (pos < source.length() && source.charAt(pos) == '/') {
            // Single-line comment: skip until end of line
            while (pos < source.length() && source.charAt(pos) != '\n') {
                advance();
            }
        } else {
            // division operator
            tokens.add(new Token(TokenType.OPERATOR, "/", startLine, startCol));
        }
    }

    private void advance() {
        if (pos >= source.length()) return;
        if (source.charAt(pos) == '\n') {
            line++;
            column = 1;
        } else {
            column++;
        }
        pos++;
    }
}
