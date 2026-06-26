package com.potatocc.compiler.compiler.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Symbol {
    public enum SymbolType {
        VARIABLE, FUNCTION
    }

    private final String name;
    private final SymbolType symbolType;
    private final String dataType;
    private final int scope;
    /** 仅函数：参数类型列表 */
    private List<String> paramTypes;

    public Symbol(String name, SymbolType symbolType, String dataType, int scope) {
        this.name = name;
        this.symbolType = symbolType;
        this.dataType = dataType;
        this.scope = scope;
        this.paramTypes = new ArrayList<>();
    }

    public String getName() { return name; }
    public SymbolType getSymbolType() { return symbolType; }
    public String getDataType() { return dataType; }
    public int getScope() { return scope; }

    public List<String> getParamTypes() {
        return Collections.unmodifiableList(paramTypes);
    }

    public void setParamTypes(List<String> paramTypes) {
        this.paramTypes = new ArrayList<>(paramTypes);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Symbol)) return false;
        Symbol other = (Symbol) o;
        return scope == other.scope &&
               symbolType == other.symbolType &&
               Objects.equals(name, other.name) &&
               Objects.equals(dataType, other.dataType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, symbolType, dataType, scope);
    }

    @Override
    public String toString() {
        return String.format("Symbol '%s' %s %s scope=%d", name, symbolType, dataType, scope);
    }
}
