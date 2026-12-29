package com.ikas.ai.server.module.model.enums;

public enum ComparisonSymbolEnum {

    LT("小于"),
    GT("大于"),
    EQ("等于");

    private String desc;

    ComparisonSymbolEnum(String desc) {
        this.desc = desc;
    }
}
