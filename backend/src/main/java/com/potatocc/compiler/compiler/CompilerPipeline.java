package com.potatocc.compiler.compiler;

import com.potatocc.compiler.compiler.model.*;
import com.potatocc.compiler.dto.CompileResult;

/**
 * 编译器流水线编排器。
 * 按顺序执行四个阶段：词法分析 → 语法分析 → 语义分析 → 代码生成。
 * 在任何阶段检测到第一个错误后停止，已完成阶段的数据保留返回。
 *
 * <h3>部分结果规则</h3>
 * <ul>
 *   <li>词法错误 → 仅 errors 有值，其余字段均为 null</li>
 *   <li>语法错误 → tokens + errors 有值，其余为 null</li>
 *   <li>语义错误 → tokens + ast + symbols + errors 有值，assembly 为 null</li>
 *   <li>成功 → 所有字段填充</li>
 * </ul>
 */
public class CompilerPipeline {

    public CompileResult compile(String sourceCode) {
        CompileResult result = new CompileResult();
        if (sourceCode == null) sourceCode = "";

        // ═══ 阶段 1: 词法分析 ═══
        Lexer lexer = new Lexer(sourceCode);
        java.util.List<Token> tokens;
        try {
            tokens = lexer.tokenize();
        } catch (Exception e) {
            result.setSuccess(false);
            result.setErrors(java.util.List.of("词法分析异常: " + e.getMessage()));
            return result;
        }
        if (lexer.hasErrors()) {
            result.setSuccess(false);
            result.setErrors(lexer.getErrors());
            return result;
        }
        result.setTokens(tokens);

        // ═══ 阶段 2: 语法分析 ═══
        AstNode ast;
        try {
            Parser parser = new Parser(tokens);
            ast = parser.parse();
        } catch (ParserException e) {
            result.setSuccess(false);
            result.setErrors(java.util.List.of(e.getMessage()));
            return result;
        } catch (Exception e) {
            result.setSuccess(false);
            result.setErrors(java.util.List.of("语法分析异常: " + e.getMessage()));
            return result;
        }
        result.setAst(ast);

        // ═══ 阶段 3: 语义分析 ═══
        SemanticAnalyzer analyzer = new SemanticAnalyzer();
        try {
            analyzer.analyze(ast);
        } catch (RuntimeException e) {
            result.setSuccess(false);
            result.setSymbols(analyzer.getSymbolTable().getAllSymbols());
            result.setErrors(java.util.List.of(e.getMessage()));
            return result;
        }
        result.setSymbols(analyzer.getSymbolTable().getAllSymbols());
        result.setQuadruples(analyzer.getQuadruples());

        // ═══ 阶段 4: 代码生成 ═══
        CodeGenerator generator = new CodeGenerator(analyzer.getSymbolTable());
        String assembly;
        try {
            assembly = generator.generate(ast);
        } catch (Exception e) {
            result.setSuccess(false);
            result.setErrors(java.util.List.of("代码生成异常: " + e.getMessage()));
            return result;
        }
        result.setAssembly(assembly);
        result.setSuccess(true);

        return result;
    }
}
