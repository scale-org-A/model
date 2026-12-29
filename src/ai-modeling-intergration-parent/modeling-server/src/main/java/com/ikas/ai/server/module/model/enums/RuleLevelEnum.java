package com.ikas.ai.server.module.model.enums;

public enum RuleLevelEnum {

    FIRST_LEVEL(1, "一级告警规则"),
    SECOND_LEVEL(2, "二级告警规则"),
    THIRD_LEVEL(3, "三级告警规则");

    private Integer level;
    private String name;

    RuleLevelEnum(Integer level, String name) {
        this.level = level;
        this.name = name;
    }

    public Integer getLevel() {
        return level;
    }

    public String getName() {
        return name;
    }
}
