package com.ikas.ai.server.module.model.enums;

public enum LogicalSymbolEnum {


    AND("且"),
    OR("或"),
    NOT("无");

    private String desc;

    LogicalSymbolEnum(String desc) {
        this.desc = desc;
    }
}
