package com.potatocc.compiler.compiler;

/**
 * 解析器异常，用于语法分析阶段的错误报告。
 */
public class ParserException extends RuntimeException {

    public ParserException(String message) {
        super(message);
    }
}
