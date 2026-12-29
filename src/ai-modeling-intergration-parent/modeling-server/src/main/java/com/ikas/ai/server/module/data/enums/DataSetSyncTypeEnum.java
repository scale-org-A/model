package com.ikas.ai.server.module.data.enums;

import java.util.Arrays;

/**
 * 数据集同步类型
 */
public enum DataSetSyncTypeEnum {

    ALL(0,  "全量同步"),
    GOON(1, "断点续传");

    DataSetSyncTypeEnum(Integer type,String desc) {
        this.type = type;
        this.desc = desc;
    }

    private Integer type;

    private String desc;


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


    public static DataSetSyncTypeEnum getEnumType(Integer type) {
        return Arrays.asList(DataSetSyncTypeEnum.values()).stream()
                .filter(typeEnum -> typeEnum.getType() == type)
                .findFirst().orElse(null);
    }
}
