package com.potatocc.compiler.dto;

import java.util.List;
import java.util.Objects;

public class CompileResult {
    private boolean success;
    private Object tokens;
    private Object ast;
    private Object symbols;
    private List<Quadruple> quadruples;
    private String assembly;
    private List<String> errors;

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public Object getTokens() { return tokens; }
    public void setTokens(Object tokens) { this.tokens = tokens; }

    public Object getAst() { return ast; }
    public void setAst(Object ast) { this.ast = ast; }

    public Object getSymbols() { return symbols; }
    public void setSymbols(Object symbols) { this.symbols = symbols; }

    public List<Quadruple> getQuadruples() { return quadruples; }
    public void setQuadruples(List<Quadruple> quadruples) { this.quadruples = quadruples; }

    public String getAssembly() { return assembly; }
    public void setAssembly(String assembly) { this.assembly = assembly; }

    public List<String> getErrors() { return errors; }
    public void setErrors(List<String> errors) { this.errors = errors; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CompileResult)) return false;
        CompileResult other = (CompileResult) o;
        return success == other.success &&
               Objects.equals(tokens, other.tokens) &&
               Objects.equals(ast, other.ast) &&
               Objects.equals(symbols, other.symbols) &&
               Objects.equals(quadruples, other.quadruples) &&
               Objects.equals(assembly, other.assembly) &&
               Objects.equals(errors, other.errors);
    }

    @Override
    public int hashCode() {
        return Objects.hash(success, assembly, errors, quadruples);
    }

    @Override
    public String toString() {
        return String.format("CompileResult[success=%s, errors=%d, quadruples=%d]",
                success, errors != null ? errors.size() : 0,
                quadruples != null ? quadruples.size() : 0);
    }
}
