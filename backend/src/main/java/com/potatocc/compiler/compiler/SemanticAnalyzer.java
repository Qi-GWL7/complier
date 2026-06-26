package com.potatocc.compiler.compiler;

import com.potatocc.compiler.compiler.model.*;
import com.potatocc.compiler.dto.Quadruple;
import java.util.*;

public class SemanticAnalyzer {
    private SymbolTable symbolTable = new SymbolTable();
    private List<String> errors = new ArrayList<>();
    private AstNode currentFunction;
    private List<Quadruple> quadruples;

    public void analyze(AstNode ast) {
        // 第一趟：收集声明
        collectDeclarations(ast);
        // 第二趟：类型检查
        typeCheck(ast);
        // 第三趟（附加）：生成四元式
        this.quadruples = new QuadrupleGenerator().generate(ast);
    }

    public SymbolTable getSymbolTable() { return symbolTable; }
    public List<String> getErrors() { return errors; }
    public List<Quadruple> getQuadruples() { return quadruples; }

    private void error(int line, int column, String msg) {
        String fullMsg = String.format("[%d:%d] 语义错误: %s", line, column, msg);
        errors.add(fullMsg);
        throw new RuntimeException(fullMsg);
    }

    private void collectDeclarations(AstNode node) {
        if (node.getType() == AstNodeType.FUNC_DEF) {
            String funcName = node.getValue();
            // 收集参数类型
            List<String> paramTypes = new ArrayList<>();
            AstNode paramsNode = node.getChildren().get(0);
            for (AstNode param : paramsNode.getChildren()) {
                paramTypes.add("int"); // C 子集仅支持 int
            }
            if (symbolTable.lookup(funcName) != null) {
                error(node.getLine(), node.getColumn(), "函数 '" + funcName + "' 重复定义");
            }
            symbolTable.defineFunction(funcName, "int", paramTypes);
        }
        if (node.getType() == AstNodeType.VAR_DECL) {
            String varName = node.getValue();
            if (symbolTable.lookupCurrentScope(varName) != null) {
                error(node.getLine(), node.getColumn(), "变量 '" + varName + "' 重复定义");
            }
            symbolTable.defineVariable(varName, "int");
        }
        for (AstNode child : node.getChildren()) {
            collectDeclarations(child);
        }
    }

    private void typeCheck(AstNode node) {
        switch (node.getType()) {
            case FUNC_DEF:
                currentFunction = node;
                symbolTable.enterScope();
                // 添加参数到作用域
                AstNode params = node.getChildren().get(0);
                for (AstNode param : params.getChildren()) {
                    symbolTable.defineVariable(param.getValue(), "int");
                }
                typeCheck(node.getChildren().get(1)); // 函数体
                symbolTable.exitScope();
                break;
            case IDENTIFIER:
                Symbol s = symbolTable.lookup(node.getValue());
                if (s == null) {
                    error(node.getLine(), node.getColumn(), "变量或函数 '" + node.getValue() + "' 未定义");
                }
                node.setDataType(s.getDataType());
                break;
            case FUNC_CALL: {
                Symbol funcSym = symbolTable.lookup(node.getValue());
                if (funcSym == null || funcSym.getSymbolType() != Symbol.SymbolType.FUNCTION) {
                    error(node.getLine(), node.getColumn(), "函数 '" + node.getValue() + "' 未定义");
                }
                if (node.getChildren().size() != funcSym.getParamTypes().size()) {
                    error(node.getLine(), node.getColumn(),
                        "函数 '" + node.getValue() + "' 参数数量不匹配，期望 " +
                        funcSym.getParamTypes().size() + " 个，实际 " + node.getChildren().size() + " 个");
                }
                node.setDataType(funcSym.getDataType());
                break;
            }
            case ASSIGN: {
                AstNode target = node.getChildren().get(0); // IDENTIFIER
                typeCheck(target);
                AstNode value = node.getChildren().get(1);
                typeCheck(value);
                node.setDataType(target.getDataType());
                break;
            }
            case VAR_DECL:
                node.setDataType("int");
                break;
            case NUMBER:
                node.setDataType("int");
                break;
            case BINARY_EXPR: {
                AstNode left = node.getChildren().get(0);
                AstNode right = node.getChildren().get(1);
                typeCheck(left);
                typeCheck(right);
                node.setDataType("int");
                break;
            }
            case UNARY_EXPR: {
                typeCheck(node.getChildren().get(0));
                node.setDataType("int");
                break;
            }
            case RETURN:
                if (node.getChildren().size() > 0) {
                    typeCheck(node.getChildren().get(0));
                }
                break;
            default:
                for (AstNode child : node.getChildren()) {
                    typeCheck(child);
                }
        }
    }
}
