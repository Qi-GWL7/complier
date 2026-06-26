package com.potatocc.compiler.compiler.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SymbolTable {
    /** 作用域栈，索引 0 为全局作用域 */
    private final List<Map<String, Symbol>> scopes = new ArrayList<>();
    /** 函数符号的特殊存储：函数可在定义前被调用 */
    private final Map<String, Symbol> functions = new LinkedHashMap<>();

    public SymbolTable() {
        enterScope(); // 全局作用域
    }

    public void enterScope() {
        scopes.add(new LinkedHashMap<>());
    }

    public void exitScope() {
        if (scopes.size() > 1) {
            scopes.remove(scopes.size() - 1);
        }
    }

    public int currentScope() {
        return scopes.size() - 1;
    }

    /** 从当前作用域向全局查找 */
    public Symbol lookup(String name) {
        for (int i = scopes.size() - 1; i >= 0; i--) {
            Symbol s = scopes.get(i).get(name);
            if (s != null) return s;
        }
        return functions.get(name);
    }

    /** 仅在当前作用域查找 */
    public Symbol lookupCurrentScope(String name) {
        return scopes.get(scopes.size() - 1).get(name);
    }

    /** 在当前作用域定义变量 */
    public Symbol defineVariable(String name, String dataType) {
        Symbol s = new Symbol(name, Symbol.SymbolType.VARIABLE, dataType, currentScope());
        scopes.get(currentScope()).put(name, s);
        return s;
    }

    /** 定义函数（存于 functions 映射） */
    public Symbol defineFunction(String name, String returnType, List<String> paramTypes) {
        Symbol s = new Symbol(name, Symbol.SymbolType.FUNCTION, returnType, -1);
        s.setParamTypes(paramTypes);
        functions.put(name, s);
        return s;
    }

    public List<Symbol> getAllSymbols() {
        List<Symbol> all = new ArrayList<>();
        for (Map<String, Symbol> scope : scopes) {
            all.addAll(scope.values());
        }
        all.addAll(functions.values());
        return all;
    }

    @Override
    public String toString() {
        return String.format("SymbolTable[scopes=%d, functions=%d]",
                scopes.size(), functions.size());
    }
}
