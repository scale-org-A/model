package com.ikas.ai.resourcecenter.module.modelmarket.enums;

/**
 * 模型审核状态
 */
public enum ModelAuditStatusEnum {

    AUDIT_WAIT(0, "待审核"),

    AUDIT_PASS(1, "审核通过"),
    AUDIT_NOT_PASS(2, "审核不通过");

    private int type;

    private String name;

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    ModelAuditStatusEnum(int type, String name) {
        this.type = type;
        this.name = name;
    }

    public static ModelAuditStatusEnum of(int type) {
        for (ModelAuditStatusEnum modelAuditStatusEnum : ModelAuditStatusEnum.values()) {
            if (modelAuditStatusEnum.getType() == type) {
                return modelAuditStatusEnum;
            }
        }
        return null;
    }
}
