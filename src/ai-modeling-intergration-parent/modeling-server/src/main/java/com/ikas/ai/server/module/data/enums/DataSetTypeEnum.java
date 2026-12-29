package com.ikas.ai.server.module.data.enums;

import java.util.Arrays;

/**
 * 数据集类型
 */
public enum DataSetTypeEnum {

    FILE(0, "datasetFile", "文件"),
    SHARED(1, "shared", "分享的存档"),
    COPY_COLLECTION(2, "copyCollection", "存档");

    DataSetTypeEnum(Integer type, String prefix, String desc) {
        this.type = type;
        this.prefix = prefix;
        this.desc = desc;
    }

    private Integer type;

    private String desc;

    private String prefix;

    public Integer getType() {
        return type;
    }

    public String getPrefix() {
        return prefix;
    }

    public void setPrefix(String prefix) {
        this.prefix = prefix;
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


    public static DataSetTypeEnum getEnumType(Integer type) {
        return Arrays.asList(DataSetTypeEnum.values()).stream()
                .filter(typeEnum -> typeEnum.getType() == type)
                .findFirst().orElse(null);
    }
}
