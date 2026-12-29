package com.ikas.ai.server.module.data.enums;

/**
 * 数据集类型
 */
public enum DataSetStatusEnum {


    WAIT(0, "待保存"),
    SUCCESS(1, "保存成功"),
    ERROR(2, "保存失败"),
    PROCESSING(3, "同步中");

    DataSetStatusEnum(Integer code, String desc) {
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
