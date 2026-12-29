package com.ikas.ai.server.module.flow.enums;

/**
 * @Description: 应用类型
 * @Author: qi.yilai
 * @Date: 2022/11/1 11:50
 * @Version: 1.0.0
 **/
public enum PublishAppType {

    BATCH(1, "批处理"),

    FLOW(2, "流处理"),

    SYNC(3, "同步调用");

    private Integer type;

    private String desc;

    PublishAppType(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public static PublishAppType valueOf(Integer type) {
        for (PublishAppType value : PublishAppType.values()) {
            if (value.getType().equals(type)) {
                return value;
            }
        }
        return null;
    }
}
