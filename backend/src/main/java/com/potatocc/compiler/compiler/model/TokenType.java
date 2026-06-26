package com.potatocc.compiler.compiler.model;

public enum TokenType {
    // 关键字
    KEYWORD,
    // 标识符
    IDENTIFIER,
    // 数字字面量
    NUMBER,
    // 运算符
    OPERATOR,
    // 分隔符
    DELIMITER,
    // 字符串字面量
    STRING,
    // 字符字面量
    CHAR,
    // 文件结束
    EOF,
    // 词法错误
    ERROR
}
