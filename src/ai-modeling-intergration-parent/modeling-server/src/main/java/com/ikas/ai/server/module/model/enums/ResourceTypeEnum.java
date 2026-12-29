package com.ikas.ai.server.module.model.enums;

/**
 * 资源类型枚举
 */
public enum ResourceTypeEnum {

    /**
     * 默认资源
     */
    APP_DEFAULT("appDefault"),

    /**
     * 最大资源
     */
    APP_MAX("appMax");

    private String type;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    ResourceTypeEnum(String type) {
        this.type = type;
    }
}
