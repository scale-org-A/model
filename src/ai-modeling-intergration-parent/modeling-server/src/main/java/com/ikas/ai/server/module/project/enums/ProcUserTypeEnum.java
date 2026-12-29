package com.ikas.ai.server.module.project.enums;

/**
 * 0是管理权限  1是使用权限 2是只读权限
 */
public enum ProcUserTypeEnum {


    MANAGE(1, "管理权限"),
    USE(2, "使用权限"),
    READ_ONLY(3, "只读权限");

    ProcUserTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    private Integer code;

    private String desc;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }
}
