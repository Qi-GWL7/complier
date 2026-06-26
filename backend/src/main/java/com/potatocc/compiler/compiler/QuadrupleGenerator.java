package com.potatocc.compiler.compiler;

import com.potatocc.compiler.compiler.model.AstNode;
import com.potatocc.compiler.compiler.model.AstNodeType;
import com.potatocc.compiler.dto.Quadruple;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 四元式生成器。
 * 遍历经语义分析标注后的 AST，生成三地址码形式的四元式序列。
 * 临时变量命名: t0, t1, t2, ...
 * 跳转标签命名: L0, L1, L2, ...
 */
public class QuadrupleGenerator {

    private final List<Quadruple> quadruples = new ArrayList<>();
    private int tempCounter = 0;
    private int labelCounter = 0;

    /**
     * 从 AST 根节点生成四元式序列。
     *
     * @param root 经语义分析后的 AST 根节点 (PROGRAM)
     * @return 不可变的四元式列表
     */
    public List<Quadruple> generate(AstNode root) {
        quadruples.clear();
        tempCounter = 0;
        labelCounter = 0;
        visit(root);
        return Collections.unmodifiableList(new ArrayList<>(quadruples));
    }

    private String newTemp() {
        return "t" + (tempCounter++);
    }

    private String newLabel() {
        return "L" + (labelCounter++);
    }

    private void emit(String op, String arg1, String arg2, String result) {
        quadruples.add(new Quadruple(op, arg1, arg2, result));
    }

    // ═══════════════════════════════════════════
    //  节点分派
    // ═══════════════════════════════════════════

    /**
     * 递归访问节点，返回存放计算结果的"地址"（临时变量名、变量名或字面值）。
     * 语句级节点返回 null。
     */
    private String visit(AstNode node) {
        if (node == null) return null;
        switch (node.getType()) {
            case PROGRAM:      return visitProgram(node);
            case FUNC_DEF:     return visitFuncDef(node);
            case BLOCK:        return visitBlock(node);
            case PARAMS:       return visitParams(node);
            case VAR_DECL:     return visitVarDecl(node);
            case ASSIGN:       return visitAssign(node);
            case BINARY_EXPR:  return visitBinaryExpr(node);
            case UNARY_EXPR:   return visitUnaryExpr(node);
            case IF_STMT:      return visitIfStmt(node);
            case WHILE_STMT:   return visitWhileStmt(node);
            case FOR_STMT:     return visitForStmt(node);
            case RETURN:       return visitReturn(node);
            case FUNC_CALL:    return visitFuncCall(node);
            case IDENTIFIER:   return node.getValue();
            case NUMBER:       return node.getValue();
            default:           return null;
        }
    }

    // ═══════════════════════════════════════════
    //  各节点类型处理
    // ═══════════════════════════════════════════

    private String visitProgram(AstNode node) {
        for (AstNode child : node.getChildren()) {
            visit(child);
        }
        return null;
    }

    private String visitFuncDef(AstNode node) {
        String funcName = node.getValue();
        emit("func", funcName, "", "");

        // children[0] = PARAMS
        visit(node.getChildren().get(0));

        // children[1] = BLOCK (函数体)
        visit(node.getChildren().get(1));

        emit("endfunc", funcName, "", "");
        return null;
    }

    private String visitParams(AstNode node) {
        for (AstNode param : node.getChildren()) {
            emit("param", param.getValue(), "", "");
        }
        return null;
    }

    private String visitBlock(AstNode node) {
        for (AstNode child : node.getChildren()) {
            visit(child);
        }
        return null;
    }

    private String visitVarDecl(AstNode node) {
        String varName = node.getValue();
        if (!node.getChildren().isEmpty()) {
            String initPlace = visit(node.getChildren().get(0));
            emit("=", initPlace, "", varName);
        }
        return null;
    }

    private String visitAssign(AstNode node) {
        String lhs = node.getChildren().get(0).getValue();
        String rhsPlace = visit(node.getChildren().get(1));
        emit("=", rhsPlace, "", lhs);
        return null;
    }

    private String visitBinaryExpr(AstNode node) {
        String leftPlace = visit(node.getChildren().get(0));
        String rightPlace = visit(node.getChildren().get(1));
        String op = node.getValue();
        String temp = newTemp();
        emit(op, leftPlace, rightPlace, temp);
        return temp;
    }

    private String visitUnaryExpr(AstNode node) {
        String operandPlace = visit(node.getChildren().get(0));
        String op = node.getValue();
        String temp = newTemp();
        if ("-".equals(op)) {
            emit("uminus", operandPlace, "", temp);
        } else if ("!".equals(op)) {
            emit("not", operandPlace, "", temp);
        }
        return temp;
    }

    private String visitIfStmt(AstNode node) {
        String condPlace = visit(node.getChildren().get(0));
        String elseLabel = newLabel();
        String endLabel = newLabel();

        emit("jz", condPlace, "", elseLabel);

        // then 分支
        visit(node.getChildren().get(1));
        emit("jmp", "", "", endLabel);

        // else 分支
        emit("label", elseLabel, "", "");
        if (node.getChildren().size() > 2) {
            visit(node.getChildren().get(2));
        }

        emit("label", endLabel, "", "");
        return null;
    }

    private String visitWhileStmt(AstNode node) {
        String startLabel = newLabel();
        String endLabel = newLabel();

        emit("label", startLabel, "", "");

        String condPlace = visit(node.getChildren().get(0));
        emit("jz", condPlace, "", endLabel);

        // 循环体
        visit(node.getChildren().get(1));
        emit("jmp", "", "", startLabel);

        emit("label", endLabel, "", "");
        return null;
    }

    private String visitForStmt(AstNode node) {
        String startLabel = newLabel();
        String endLabel = newLabel();

        // init: children[0]
        visit(node.getChildren().get(0));
        emit("label", startLabel, "", "");

        // condition: children[1]
        String condPlace = visit(node.getChildren().get(1));
        emit("jz", condPlace, "", endLabel);

        // body: children[3]
        visit(node.getChildren().get(3));

        // update: children[2]
        visit(node.getChildren().get(2));
        emit("jmp", "", "", startLabel);

        emit("label", endLabel, "", "");
        return null;
    }

    private String visitReturn(AstNode node) {
        if (!node.getChildren().isEmpty()) {
            String place = visit(node.getChildren().get(0));
            emit("return", place, "", "");
        } else {
            emit("return", "", "", "");
        }
        return null;
    }

    private String visitFuncCall(AstNode node) {
        String funcName = node.getValue();
        // 依次计算实参
        for (AstNode arg : node.getChildren()) {
            String argPlace = visit(arg);
            emit("arg", argPlace, "", "");
        }
        String temp = newTemp();
        emit("call", funcName, String.valueOf(node.getChildren().size()), temp);
        return temp;
    }
}
