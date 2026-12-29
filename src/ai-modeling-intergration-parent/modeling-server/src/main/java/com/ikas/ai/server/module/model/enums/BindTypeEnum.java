package com.ikas.ai.server.module.model.enums;

/**
 * 关联对象枚举
 *
 * @author lv.yi
 */
public enum BindTypeEnum {

    /**
     * 租户
     */
    TENANT("租户"),

    /**
     * 工程
     */
    PROJECT("工程"),

    /**
     * 应用
     */
    APP("应用"),

    ;

    private final String name;

    BindTypeEnum(String name) {
        this.name = name;
    }
}
