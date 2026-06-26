package com.potatocc.compiler.dto;

import java.util.Objects;

public class CompileRequest {
    private String sourceCode;

    public String getSourceCode() { return sourceCode; }
    public void setSourceCode(String sourceCode) { this.sourceCode = sourceCode; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CompileRequest)) return false;
        CompileRequest other = (CompileRequest) o;
        return Objects.equals(sourceCode, other.sourceCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sourceCode);
    }

    @Override
    public String toString() {
        return String.format("CompileRequest[sourceCode=%d chars]",
                sourceCode != null ? sourceCode.length() : 0);
    }
}
