package com.potatocc.compiler.compiler.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class AstNode {
    private final AstNodeType type;
    private final String value;
    private final List<AstNode> children;
    private final int line;
    private final int column;
    /** 语义分析阶段填充的类型标注 */
    private String dataType;

    public AstNode(AstNodeType type, String value, int line, int column) {
        this.type = type;
        this.value = value;
        this.line = line;
        this.column = column;
        this.children = new ArrayList<>();
    }

    public void addChild(AstNode child) {
        children.add(child);
    }

    public AstNodeType getType() { return type; }
    public String getValue() { return value; }
    public List<AstNode> getChildren() { return Collections.unmodifiableList(children); }
    public int getLine() { return line; }
    public int getColumn() { return column; }
    public String getDataType() { return dataType; }
    public void setDataType(String dataType) { this.dataType = dataType; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AstNode)) return false;
        AstNode other = (AstNode) o;
        return line == other.line &&
               column == other.column &&
               type == other.type &&
               Objects.equals(value, other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, value, line, column);
    }

    @Override
    public String toString() {
        return String.format("[%d:%d] %s '%s'", line, column, type, value);
    }
}
