package com.potatocc.compiler.compiler;

import com.potatocc.compiler.compiler.model.*;
import java.util.*;

/**
 * x86 AT&T 汇编代码生成器。
 * 将经过语义分析的带类型标注 AST 转换为 x86 AT&T 汇编字符串。
 *
 * 栈帧布局：
 * <pre>
 *   push %ebp          ← 保存调用者帧指针
 *   mov %esp, %ebp     ← 建立新帧
 *   sub $N, %esp       ← 分配局部变量空间（4字节对齐的整数倍）
 *   ...函数体...
 *   mov %ebp, %esp     ← 恢复栈指针
 *   pop %ebp           ← 恢复帧指针
 *   ret                ← 返回，返回值在 %eax
 * </pre>
 *
 * 局部变量存储在负偏移：-4(%ebp), -8(%ebp), ...
 * 表达式结果临时存在 %eax 寄存器中。
 */
public class CodeGenerator {
    private final SymbolTable symbolTable;
    private final StringBuilder output = new StringBuilder();
    /** 当前函数内局部变量名 → 栈偏移量（负值） */
    private Map<String, Integer> locals;
    /** 下一个可用的栈偏移（从 -4 开始递减） */
    private int nextOffset;
    /** 跳转标签计数器 */
    private int labelCounter;

    public CodeGenerator(SymbolTable symbolTable) {
        this.symbolTable = symbolTable;
    }

    public String generate(AstNode ast) {
        output.append(".section .text\n\n");

        // 为每个函数生成代码
        for (AstNode child : ast.getChildren()) {
            if (child.getType() == AstNodeType.FUNC_DEF) {
                genFunction(child);
            }
        }
        return output.toString();
    }

    // ═══════════════════════════════════════════
    //  函数
    // ═══════════════════════════════════════════

    private void genFunction(AstNode func) {
        String name = func.getValue();
        // 收集局部变量并分配栈偏移
        locals = new LinkedHashMap<>();
        nextOffset = -4;
        labelCounter = 0;

        // 参数列表在 children[0]（PARAMS节点），函数体在 children[1]
        AstNode params = func.getChildren().get(0);
        // 参数通过栈传递（正偏移）：8(%ebp) 为第一个参数（跳过返回地址 4(%ebp) 和旧 ebp 0(%ebp)）
        int paramOffset = 8;
        for (AstNode param : params.getChildren()) {
            locals.put(param.getValue(), paramOffset);
            paramOffset += 4;
        }

        // 收集函数体内局部变量
        AstNode body = func.getChildren().get(1);
        collectLocals(body);

        // 计算总栈帧大小（局部变量数 × 4）
        int localCount = 0;
        for (Map.Entry<String, Integer> e : locals.entrySet()) {
            if (e.getValue() < 0) localCount++; // 只计负数偏移（栈上局部变量，不含参数）
        }

        output.append(".globl ").append(name).append("\n");
        output.append(name).append(":\n");
        // 序言
        output.append("    push %ebp\n");
        output.append("    mov %esp, %ebp\n");
        if (localCount > 0) {
            output.append("    sub $").append(localCount * 4).append(", %esp\n");
        }

        // 函数体
        genStatement(body);

        // 如果函数没有显式 return，添加默认返回
        output.append("    mov $0, %eax\n");

        // 尾声标签
        output.append(".L_ret_").append(name).append(":\n");
        output.append("    mov %ebp, %esp\n");
        output.append("    pop %ebp\n");
        output.append("    ret\n");
        output.append("\n");
    }

    /** 收集函数体内所有局部变量声明 */
    private void collectLocals(AstNode node) {
        if (node.getType() == AstNodeType.VAR_DECL) {
            String name = node.getValue();
            if (!locals.containsKey(name)) {
                locals.put(name, nextOffset);
                nextOffset -= 4;
            }
        }
        for (AstNode child : node.getChildren()) {
            collectLocals(child);
        }
    }

    // ═══════════════════════════════════════════
    //  语句
    // ═══════════════════════════════════════════

    private void genStatement(AstNode node) {
        switch (node.getType()) {
            case BLOCK:
                for (AstNode child : node.getChildren()) {
                    genStatement(child);
                }
                break;
            case RETURN:
                genReturn(node);
                break;
            case VAR_DECL:
                genVarDecl(node);
                break;
            case ASSIGN:
                genAssign(node);
                break;
            case IF_STMT:
                genIf(node);
                break;
            case WHILE_STMT:
                genWhile(node);
                break;
            case FOR_STMT:
                genFor(node);
                break;
            default:
                // 表达式语句（如函数调用）
                if (node.getType() == AstNodeType.FUNC_CALL) {
                    genExpression(node);
                } else {
                    genExpression(node);
                }
                break;
        }
    }

    private void genReturn(AstNode node) {
        if (node.getChildren().size() > 0) {
            genExpression(node.getChildren().get(0));
        } else {
            output.append("    mov $0, %eax\n");
        }
        // 跳到函数尾声标签（需要在 genFunction 中记录函数名）
        // 简化：直接生成 epilogue 代码
        output.append("    jmp .L_ret_").append(findEnclosingFunction()).append("\n");
    }

    /** 查找当前函数的名称（从最近生成的函数标签获取） */
    private String findEnclosingFunction() {
        // 从 output 的最后几行中找到函数标签
        String text = output.toString();
        // 倒查最近的 .globl 或函数标签
        int idx = text.length();
        while (idx > 0) {
            int nl = text.lastIndexOf('\n', idx - 1);
            if (nl < 0) break;
            String line = text.substring(nl + 1, idx).trim();
            if (line.endsWith(":") && !line.startsWith(".") && !line.startsWith("    ")) {
                return line.substring(0, line.length() - 1);
            }
            idx = nl;
        }
        return "main";
    }

    private void genVarDecl(AstNode node) {
        // 变量声明：如果有初始化表达式，生成赋值代码
        if (node.getChildren().size() > 0) {
            genExpression(node.getChildren().get(0)); // 计算初始值 → %eax
            Integer offset = locals.get(node.getValue());
            if (offset != null) {
                output.append("    movl %eax, ").append(offset).append("(%ebp)\n");
            }
        }
    }

    private void genAssign(AstNode node) {
        AstNode target = node.getChildren().get(0); // IDENTIFIER
        AstNode value = node.getChildren().get(1);  // 表达式
        genExpression(value); // 计算右值 → %eax
        Integer offset = locals.get(target.getValue());
        if (offset != null) {
            output.append("    movl %eax, ").append(offset).append("(%ebp)\n");
        }
    }

    // ═══════════════════════════════════════════
    //  控制流
    // ═══════════════════════════════════════════

    private void genIf(AstNode node) {
        int elseLabel = labelCounter++;
        int endLabel = labelCounter++;
        AstNode condition = node.getChildren().get(0);
        AstNode thenBranch = node.getChildren().get(1);

        genCondition(condition, ".L" + elseLabel);
        genStatement(thenBranch);
        output.append("    jmp .L").append(endLabel).append("\n");
        output.append(".L").append(elseLabel).append(":\n");

        if (node.getChildren().size() > 2) {
            genStatement(node.getChildren().get(2)); // else 分支
        }
        output.append(".L").append(endLabel).append(":\n");
    }

    private void genWhile(AstNode node) {
        int startLabel = labelCounter++;
        int endLabel = labelCounter++;
        AstNode condition = node.getChildren().get(0);
        AstNode body = node.getChildren().get(1);

        output.append(".L").append(startLabel).append(":\n");
        genCondition(condition, ".L" + endLabel);
        genStatement(body);
        output.append("    jmp .L").append(startLabel).append("\n");
        output.append(".L").append(endLabel).append(":\n");
    }

    private void genFor(AstNode node) {
        int startLabel = labelCounter++;
        int endLabel = labelCounter++;

        // init: children[0]
        AstNode init = node.getChildren().get(0);
        if (init.getType() != AstNodeType.NUMBER || !init.getValue().equals("0")) {
            genStatement(init);
        }

        output.append(".L").append(startLabel).append(":\n");

        // condition: children[1]
        AstNode condition = node.getChildren().get(1);
        if (condition.getType() != AstNodeType.NUMBER || !condition.getValue().equals("1")) {
            genCondition(condition, ".L" + endLabel);
        }

        // body: children[3]
        genStatement(node.getChildren().get(3));

        // update: children[2]
        AstNode update = node.getChildren().get(2);
        if (update.getType() != AstNodeType.NUMBER || !update.getValue().equals("0")) {
            genExpression(update);
        }

        output.append("    jmp .L").append(startLabel).append("\n");
        output.append(".L").append(endLabel).append(":\n");
    }

    // ═══════════════════════════════════════════
    //  条件（短路评估比较结果 → 条件跳转）
    // ═══════════════════════════════════════════

    /**
     * 生成条件判断代码。计算条件表达式，若结果为 false (0) 则跳转到 falseLabel。
     */
    private void genCondition(AstNode cond, String falseLabel) {
        if (cond.getType() == AstNodeType.BINARY_EXPR) {
            String op = cond.getValue();
            if (isComparisonOp(op)) {
                // 比较表达式: left op right
                genExpression(cond.getChildren().get(0)); // left → %eax
                output.append("    push %eax\n");
                genExpression(cond.getChildren().get(1)); // right → %eax
                output.append("    pop %ecx\n");
                output.append("    cmpl %eax, %ecx\n");
                output.append("    ").append(invertJump(op)).append(" ").append(falseLabel).append("\n");
                return;
            }
        }
        // 默认：计算表达式值，若为 0 则跳转
        genExpression(cond);
        output.append("    cmpl $0, %eax\n");
        output.append("    je ").append(falseLabel).append("\n");
    }

    private boolean isComparisonOp(String op) {
        return op.equals("<") || op.equals(">") || op.equals("<=") || op.equals(">=") || op.equals("==") || op.equals("!=");
    }

    /** 反转条件跳转：原始条件的反向跳转指令 */
    private String invertJump(String op) {
        switch (op) {
            case "<":  return "jge";  // 不满足 < 则 >=
            case ">":  return "jle";  // 不满足 > 则 <=
            case "<=": return "jg";   // 不满足 <= 则 >
            case ">=": return "jl";   // 不满足 >= 则 <
            case "==": return "jne";  // 不满足 == 则 !=
            case "!=": return "je";   // 不满足 != 则 ==
            default:  return "je";
        }
    }

    // ═══════════════════════════════════════════
    //  表达式
    // ═══════════════════════════════════════════

    /** 计算表达式，结果存入 %eax */
    private void genExpression(AstNode node) {
        switch (node.getType()) {
            case NUMBER:
                output.append("    movl $").append(node.getValue()).append(", %eax\n");
                break;
            case IDENTIFIER: {
                Integer offset = locals.get(node.getValue());
                if (offset != null) {
                    output.append("    movl ").append(offset).append("(%ebp), %eax\n");
                } else {
                    // 可能是函数名（作为函数指针传递等），暂按零处理
                    output.append("    movl $0, %eax  # undefined: ").append(node.getValue()).append("\n");
                }
                break;
            }
            case BINARY_EXPR: {
                String op = node.getValue();
                AstNode left = node.getChildren().get(0);
                AstNode right = node.getChildren().get(1);

                if (isComparisonOp(op)) {
                    // 比较表达式：返回 1（真）或 0（假）
                    int trueLabel = labelCounter++;
                    int endLabel = labelCounter++;
                    genExpression(left);
                    output.append("    push %eax\n");
                    genExpression(right);
                    output.append("    pop %ecx\n");
                    output.append("    cmpl %eax, %ecx\n");
                    output.append("    ").append(jumpOp(op)).append(" .L").append(trueLabel).append("\n");
                    output.append("    movl $0, %eax\n");
                    output.append("    jmp .L").append(endLabel).append("\n");
                    output.append(".L").append(trueLabel).append(":\n");
                    output.append("    movl $1, %eax\n");
                    output.append(".L").append(endLabel).append(":\n");
                } else {
                    // 算术运算
                    genExpression(left);
                    output.append("    push %eax\n");
                    genExpression(right);
                    output.append("    pop %ecx\n");

                    switch (op) {
                        case "+": output.append("    addl %ecx, %eax\n"); break;
                        case "-": output.append("    subl %eax, %ecx\n"); output.append("    movl %ecx, %eax\n"); break;
                        case "*": output.append("    imull %ecx, %eax\n"); break;
                        case "/":
                            output.append("    xchg %eax, %ecx\n");  // ecx = dividend, eax = divisor
                            output.append("    cltd\n");              // sign-extend eax → edx:eax
                            output.append("    idivl %ecx\n");        // eax = edx:eax / ecx
                            break;
                        case "%":
                            output.append("    xchg %eax, %ecx\n");
                            output.append("    cltd\n");
                            output.append("    idivl %ecx\n");
                            output.append("    movl %edx, %eax\n");   // remainder in edx
                            break;
                    }
                }
                break;
            }
            case UNARY_EXPR: {
                genExpression(node.getChildren().get(0));
                String op = node.getValue();
                if ("-".equals(op)) {
                    output.append("    negl %eax\n");
                } else if ("!".equals(op)) {
                    output.append("    cmpl $0, %eax\n");
                    output.append("    sete %al\n");
                    output.append("    movzbl %al, %eax\n");
                }
                break;
            }
            case FUNC_CALL:
                genFunctionCall(node);
                break;
            case ASSIGN:
                // 赋值作为表达式时也生成代码
                genAssign(node);
                break;
            default:
                // 递归处理所有子节点（罕见情况）
                for (AstNode child : node.getChildren()) {
                    genExpression(child);
                }
                break;
        }
    }

    /** 正向跳转操作码（条件满足时跳转到 trueLabel） */
    private String jumpOp(String op) {
        switch (op) {
            case "<":  return "jl";
            case ">":  return "jg";
            case "<=": return "jle";
            case ">=": return "jge";
            case "==": return "je";
            case "!=": return "jne";
            default:   return "je";
        }
    }

    // ═══════════════════════════════════════════
    //  函数调用
    // ═══════════════════════════════════════════

    private void genFunctionCall(AstNode node) {
        List<AstNode> args = node.getChildren();
        // 参数从右向左压栈（C 调用约定）
        for (int i = args.size() - 1; i >= 0; i--) {
            genExpression(args.get(i));
            output.append("    push %eax\n");
        }
        output.append("    call ").append(node.getValue()).append("\n");
        // 调用者清理栈
        if (!args.isEmpty()) {
            output.append("    addl $").append(args.size() * 4).append(", %esp\n");
        }
    }
}
