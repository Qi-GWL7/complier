package com.potatocc.compiler.compiler;

import com.potatocc.compiler.compiler.model.AstNode;
import com.potatocc.compiler.compiler.model.AstNodeType;
import com.potatocc.compiler.compiler.model.Token;
import com.potatocc.compiler.compiler.model.TokenType;

import java.util.List;

public class Parser {
    private final List<Token> tokens;
    private int pos = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public AstNode parse() {
        AstNode program = new AstNode(AstNodeType.PROGRAM, "program", 0, 0);
        while (pos < tokens.size() && tokens.get(pos).getType() != TokenType.EOF) {
            if (tokens.get(pos).getType() == TokenType.ERROR) {
                Token errToken = tokens.get(pos);
                throw new ParserException(String.format("[%d:%d] 词法错误: %s",
                        errToken.getLine(), errToken.getColumn(), errToken.getLexeme()));
            }
            program.addChild(parseStatement());
        }
        return program;
    }

    private AstNode parseStatement() {
        if (pos >= tokens.size()) {
            throw new ParserException("语法错误: 意外的输入结束");
        }
        Token t = tokens.get(pos);
        if (t.getType() == TokenType.KEYWORD) {
            switch (t.getLexeme()) {
                case "int":
                    // 判断是函数定义还是变量声明
                    if (pos + 1 < tokens.size() && tokens.get(pos + 1).getType() == TokenType.IDENTIFIER
                            && pos + 2 < tokens.size() && tokens.get(pos + 2).getType() == TokenType.DELIMITER
                            && tokens.get(pos + 2).getLexeme().equals("(")) {
                        return parseFunctionDef();
                    }
                    return parseVarDecl();
                case "if": return parseIfStatement();
                case "while": return parseWhileStatement();
                case "for": return parseForStatement();
                case "return": return parseReturnStatement();
                default:
                    throw new ParserException(String.format("[%d:%d] 语法错误: 不支持的语句关键字 '%s'",
                            t.getLine(), t.getColumn(), t.getLexeme()));
            }
        }
        // 检查赋值：IDENTIFIER = ...
        if (t.getType() == TokenType.IDENTIFIER
                && pos + 1 < tokens.size()
                && tokens.get(pos + 1).getType() == TokenType.OPERATOR
                && tokens.get(pos + 1).getLexeme().equals("=")) {
            AstNode assign = parseAssignment();
            expect(";");
            return assign;
        }
        AstNode expr = parseExpression();
        if (pos < tokens.size() && tokens.get(pos).getType() != TokenType.EOF) {
            expect(";");
        }
        return expr;
    }

    private AstNode parseExpression() {
        return parseComparison();
    }

    /**
     * 解析赋值语句 (消费 IDENTIFIER = expr)。
     * 调用前调用方须已验证当前 token 为 IDENTIFIER 且下一 token 为 "="。
     * 尾部定界符由调用方单独消费。
     */
    private AstNode parseAssignment() {
        Token idToken = tokens.get(pos++);
        pos++; // 跳过 =
        AstNode assign = new AstNode(AstNodeType.ASSIGN, idToken.getLexeme(), idToken.getLine(), idToken.getColumn());
        assign.addChild(new AstNode(AstNodeType.IDENTIFIER, idToken.getLexeme(), idToken.getLine(), idToken.getColumn()));
        assign.addChild(parseExpression());
        return assign;
    }

    private AstNode parseComparison() {
        AstNode left = parseAdditive();
        while (match("<", ">", "<=", ">=", "==", "!=")) {
            Token op = tokens.get(pos - 1);
            AstNode right = parseAdditive();
            AstNode node = new AstNode(AstNodeType.BINARY_EXPR, op.getLexeme(), op.getLine(), op.getColumn());
            node.addChild(left);
            node.addChild(right);
            left = node;
        }
        return left;
    }

    private AstNode parseAdditive() {
        AstNode left = parseMultiplicative();
        while (match("+", "-")) {
            Token op = tokens.get(pos - 1);
            AstNode right = parseMultiplicative();
            AstNode node = new AstNode(AstNodeType.BINARY_EXPR, op.getLexeme(), op.getLine(), op.getColumn());
            node.addChild(left);
            node.addChild(right);
            left = node;
        }
        return left;
    }

    private AstNode parseMultiplicative() {
        AstNode left = parseUnary();
        while (match("*", "/", "%")) {
            Token op = tokens.get(pos - 1);
            AstNode right = parseUnary();
            AstNode node = new AstNode(AstNodeType.BINARY_EXPR, op.getLexeme(), op.getLine(), op.getColumn());
            node.addChild(left);
            node.addChild(right);
            left = node;
        }
        return left;
    }

    private AstNode parseUnary() {
        if (match("!", "-")) {
            Token op = tokens.get(pos - 1);
            AstNode operand = parseUnary();
            AstNode node = new AstNode(AstNodeType.UNARY_EXPR, op.getLexeme(), op.getLine(), op.getColumn());
            node.addChild(operand);
            return node;
        }
        return parsePrimary();
    }

    private AstNode parsePrimary() {
        if (pos >= tokens.size()) {
            throw new ParserException("语法错误: 意外的输入结束，期望表达式");
        }
        Token t = tokens.get(pos);
        pos++;
        if (t.getType() == TokenType.NUMBER) {
            return new AstNode(AstNodeType.NUMBER, t.getLexeme(), t.getLine(), t.getColumn());
        }
        if (t.getType() == TokenType.IDENTIFIER) {
            if (pos < tokens.size() && tokens.get(pos).getType() == TokenType.DELIMITER
                    && tokens.get(pos).getLexeme().equals("(")) {
                pos--;
                return parseFunctionCall();
            }
            return new AstNode(AstNodeType.IDENTIFIER, t.getLexeme(), t.getLine(), t.getColumn());
        }
        if (t.getType() == TokenType.DELIMITER && t.getLexeme().equals("(")) {
            AstNode expr = parseExpression();
            expect(")");
            return expr;
        }
        throw new ParserException(String.format("[%d:%d] 语法错误: 期望表达式，实际得到 '%s'",
                t.getLine(), t.getColumn(), t.getLexeme()));
    }

    private AstNode parseFunctionCall() {
        if (pos >= tokens.size()) {
            throw new ParserException("语法错误: 意外的输入结束，期望函数调用");
        }
        Token idToken = tokens.get(pos++);
        expect("(");
        AstNode callNode = new AstNode(AstNodeType.FUNC_CALL, idToken.getLexeme(), idToken.getLine(), idToken.getColumn());
        if (pos >= tokens.size() || tokens.get(pos).getType() != TokenType.DELIMITER
                || !tokens.get(pos).getLexeme().equals(")")) {
            do {
                callNode.addChild(parseExpression());
            } while (match(","));
        }
        expect(")");
        return callNode;
    }

    private boolean match(String... expected) {
        if (pos < tokens.size() && tokens.get(pos).getType() != TokenType.EOF) {
            for (String e : expected) {
                if (tokens.get(pos).getLexeme().equals(e)) {
                    pos++;
                    return true;
                }
            }
        }
        return false;
    }

    private void expect(String expected) {
        if (pos < tokens.size() && tokens.get(pos).getLexeme().equals(expected)) {
            pos++;
        } else {
            Token t;
            if (pos < tokens.size()) {
                t = tokens.get(pos);
            } else if (!tokens.isEmpty()) {
                t = tokens.get(tokens.size() - 1);
            } else {
                throw new ParserException("语法错误: 意外的输入结束，期望 '" + expected + "'");
            }
            throw new ParserException(String.format("[%d:%d] 语法错误: 期望 '%s'，实际得到 '%s'",
                    t.getLine(), t.getColumn(), expected, t.getLexeme()));
        }
    }

    private AstNode parseVarDecl() {
        tokens.get(pos++); // already confirmed "int" keyword
        if (pos >= tokens.size() || tokens.get(pos).getType() != TokenType.IDENTIFIER) {
            Token t = pos < tokens.size() ? tokens.get(pos) : tokens.get(tokens.size() - 1);
            throw new ParserException(String.format("[%d:%d] 语法错误: 变量声明期望标识符，实际得到 '%s'",
                    t.getLine(), t.getColumn(), t.getLexeme()));
        }
        Token idToken = tokens.get(pos++);
        AstNode node = new AstNode(AstNodeType.VAR_DECL, idToken.getLexeme(), idToken.getLine(), idToken.getColumn());
        if (match("=")) {
            node.addChild(parseExpression());
        }
        expect(";");
        return node;
    }

    private AstNode parseReturnStatement() {
        Token retToken = tokens.get(pos++);
        AstNode node = new AstNode(AstNodeType.RETURN, "return", retToken.getLine(), retToken.getColumn());
        if (pos < tokens.size() && (tokens.get(pos).getType() != TokenType.DELIMITER || !tokens.get(pos).getLexeme().equals(";"))) {
            node.addChild(parseExpression());
        }
        expect(";");
        return node;
    }

    private AstNode parseBlock() {
        if (pos >= tokens.size()) {
            throw new ParserException("语法错误: 意外的输入结束，期望 '{'");
        }
        int line = tokens.get(pos).getLine();
        int col = tokens.get(pos).getColumn();
        expect("{");
        AstNode block = new AstNode(AstNodeType.BLOCK, "block", line, col);
        while (pos < tokens.size() && !(tokens.get(pos).getType() == TokenType.DELIMITER
                && tokens.get(pos).getLexeme().equals("}"))) {
            block.addChild(parseStatement());
        }
        expect("}");
        return block;
    }

    /**
     * 解析语句或代码块。如果下一个 token 是 '{' 则解析代码块，否则解析单条语句。
     * 用于 if/while/for 体，使其支持带花括号和不带花括号两种形式。
     */
    private AstNode parseStatementOrBlock() {
        if (pos < tokens.size() && tokens.get(pos).getType() == TokenType.DELIMITER
                && tokens.get(pos).getLexeme().equals("{")) {
            return parseBlock();
        }
        return parseStatement();
    }

    private AstNode parseIfStatement() {
        Token ifToken = tokens.get(pos++);
        expect("(");
        AstNode node = new AstNode(AstNodeType.IF_STMT, "if", ifToken.getLine(), ifToken.getColumn());
        node.addChild(parseExpression()); // condition
        expect(")");
        node.addChild(parseStatementOrBlock()); // then branch
        if (pos < tokens.size() && tokens.get(pos).getType() == TokenType.KEYWORD
                && tokens.get(pos).getLexeme().equals("else")) {
            pos++; // 跳过 else
            // else 后可能是另一个 if 或是 block
            if (pos < tokens.size() && tokens.get(pos).getType() == TokenType.KEYWORD
                    && tokens.get(pos).getLexeme().equals("if")) {
                node.addChild(parseIfStatement());
            } else {
                node.addChild(parseStatementOrBlock());
            }
        }
        return node;
    }

    private AstNode parseWhileStatement() {
        Token whileToken = tokens.get(pos++);
        expect("(");
        AstNode node = new AstNode(AstNodeType.WHILE_STMT, "while", whileToken.getLine(), whileToken.getColumn());
        node.addChild(parseExpression()); // condition
        expect(")");
        node.addChild(parseStatementOrBlock()); // body
        return node;
    }

    private AstNode parseForStatement() {
        Token forToken = tokens.get(pos++);
        expect("(");
        AstNode node = new AstNode(AstNodeType.FOR_STMT, "for", forToken.getLine(), forToken.getColumn());
        // init (表达式语句 或 变量声明 或 空)
        // 注意：此处直接复用 parseStatement()，依赖其内部消费尾部分号。
        // parseStatement 的 expect(";") 恰好消费 for 头的 init 段分号，
        // 因此 for(int i=0; i<10; i=i+1) 中的 "i=0;" 被 parseStatement 完整处理。
        // 若未来 parseStatement 行为改变（如支持新语句类型），需重新审视此耦合。
        if (!match(";")) {
            node.addChild(parseStatement());
        } else {
            node.addChild(new AstNode(AstNodeType.NUMBER, "0", forToken.getLine(), forToken.getColumn())); // placeholder
        }
        // condition
        if (!match(";")) {
            node.addChild(parseExpression());
            expect(";");
        } else {
            node.addChild(new AstNode(AstNodeType.NUMBER, "1", forToken.getLine(), forToken.getColumn())); // placeholder
        }
        // update (赋值语句 或 表达式)
        if (!match(")")) {
            // 检查是否为赋值: IDENTIFIER = ...
            Token t = tokens.get(pos);
            if (t.getType() == TokenType.IDENTIFIER
                    && pos + 1 < tokens.size()
                    && tokens.get(pos + 1).getType() == TokenType.OPERATOR
                    && tokens.get(pos + 1).getLexeme().equals("=")) {
                node.addChild(parseAssignment());
            } else {
                node.addChild(parseExpression());
            }
            expect(")");
        } else {
            node.addChild(new AstNode(AstNodeType.NUMBER, "0", forToken.getLine(), forToken.getColumn())); // placeholder
        }
        node.addChild(parseStatementOrBlock()); // body
        return node;
    }

    private AstNode parseFunctionDef() {
        if (pos >= tokens.size()) {
            throw new ParserException("语法错误: 函数定义不完整");
        }
        Token returnTypeToken = tokens.get(pos++); // 读取返回类型
        if (pos >= tokens.size()) {
            throw new ParserException(String.format("[%d:%d] 语法错误: 函数定义缺少函数名",
                    returnTypeToken.getLine(), returnTypeToken.getColumn()));
        }
        Token nameToken = tokens.get(pos++);
        AstNode funcNode = new AstNode(AstNodeType.FUNC_DEF, nameToken.getLexeme(), nameToken.getLine(), nameToken.getColumn());
        funcNode.setDataType(returnTypeToken.getLexeme()); // 存储返回类型，供语义分析阶段使用
        expect("(");
        // 参数列表
        AstNode paramsNode = new AstNode(AstNodeType.PARAMS, "params", nameToken.getLine(), nameToken.getColumn());
        // 如果有参数（下一个 token 不是 ")"）
        if (pos < tokens.size() && !(tokens.get(pos).getType() == TokenType.DELIMITER
                && tokens.get(pos).getLexeme().equals(")"))) {
            do {
                // 验证参数类型 token
                Token paramType = tokens.get(pos++);
                if (paramType.getType() != TokenType.KEYWORD || !paramType.getLexeme().equals("int")) {
                    throw new ParserException(
                        String.format("[%d:%d] 语法错误: 参数类型无效 '%s'，仅支持 int",
                            paramType.getLine(), paramType.getColumn(), paramType.getLexeme()));
                }
                if (pos >= tokens.size()) {
                    throw new ParserException(String.format("[%d:%d] 语法错误: 参数缺少名称",
                            paramType.getLine(), paramType.getColumn()));
                }
                Token paramName = tokens.get(pos++);
                AstNode param = new AstNode(AstNodeType.VAR_DECL, paramName.getLexeme(), paramName.getLine(), paramName.getColumn());
                paramsNode.addChild(param);
            } while (match(","));
        }
        expect(")");
        funcNode.addChild(paramsNode);
        funcNode.addChild(parseBlock()); // 函数体
        return funcNode;
    }
}
