package com.ikas.ai.enums;

/**
 * 系统类型枚举
 */
public enum SystemType {
    //系统内置
    SYSTEM("system"),
    //自定义
    CUSTOM("custom");

    private String code;

    SystemType(String code) {
        this.code = code;
    }

    public String value(){
        return this.code;
    }
}
