package com.potatocc.compiler.compiler.model;

public enum AstNodeType {
    PROGRAM,
    FUNC_DEF,
    BLOCK,
    PARAMS,
    VAR_DECL,
    IF_STMT,
    WHILE_STMT,
    FOR_STMT,
    RETURN,
    ASSIGN,
    BINARY_EXPR,
    UNARY_EXPR,
    FUNC_CALL,
    IDENTIFIER,
    NUMBER
}
