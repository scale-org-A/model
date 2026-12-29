package com.ikas.ai.server.module.flow.enums;

/**
 * 运行模式
 */
public enum ModelRunModeEnum {

    LIGHT("light"),
    LOCAL("local"),
    CLUSTER("cluster");

    private String mode;

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    ModelRunModeEnum(String mode) {
        this.mode = mode;
    }
}
