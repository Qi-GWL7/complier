package com.potatocc.compiler.compiler.model;

public final class Token {
    private final TokenType type;
    private final String lexeme;
    private final int line;
    private final int column;

    public Token(TokenType type, String lexeme, int line, int column) {
        this.type = type;
        this.lexeme = lexeme;
        this.line = line;
        this.column = column;
    }

    public TokenType getType() { return type; }
    public String getLexeme() { return lexeme; }
    public int getLine() { return line; }
    public int getColumn() { return column; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Token)) return false;
        Token other = (Token) o;
        return line == other.line &&
               column == other.column &&
               type == other.type &&
               (lexeme == other.lexeme || (lexeme != null && lexeme.equals(other.lexeme)));
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(type, lexeme, line, column);
    }

    @Override
    public String toString() {
        return String.format("[%d:%d] %s '%s'", line, column, type, lexeme);
    }
}
