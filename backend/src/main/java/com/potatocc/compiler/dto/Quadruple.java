package com.potatocc.compiler.dto;

/**
 * 四元式中间表示。
 * 标准格式: (op, arg1, arg2, result)
 * 空字段使用空字符串而非 null。
 */
public class Quadruple {
    private final String op;
    private final String arg1;
    private final String arg2;
    private final String result;

    public Quadruple(String op, String arg1, String arg2, String result) {
        this.op = op != null ? op : "";
        this.arg1 = arg1 != null ? arg1 : "";
        this.arg2 = arg2 != null ? arg2 : "";
        this.result = result != null ? result : "";
    }

    public String getOp() { return op; }
    public String getArg1() { return arg1; }
    public String getArg2() { return arg2; }
    public String getResult() { return result; }

    @Override
    public String toString() {
        return String.format("(%s, %s, %s, %s)", op, arg1, arg2, result);
    }
}
