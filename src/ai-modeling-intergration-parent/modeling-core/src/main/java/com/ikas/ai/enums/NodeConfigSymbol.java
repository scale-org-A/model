package com.ikas.ai.enums;

/**
 * 与前端约定 大于小于参数符号
 */
public enum NodeConfigSymbol {



    LT("6b46653d488211ed96780242ac120003","<"),

    LE("161918cd488311ed96780242ac120003","<="),

    GT("f26e4a65488211ed96780242ac120003",">"),

    EQ("==", "=="),

    GE("23477bc7488311ed96780242ac120003",">=");

    private String value;

    private String symbol;

    NodeConfigSymbol(String value, String symbol) {
        this.value = value;
        this.symbol = symbol;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }
}
