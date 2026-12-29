package com.ikas.ai.server.module.data.enums;

import java.util.Arrays;

/**
 * 文件上传来源
 */
public enum FileUploadTypeEnum {

    PROJECT_HEAD(1, "projectheadimg"),

    /**
     * 业务图片
     */
    BUSSINESS_IMG(2, "bussinessimg");

    FileUploadTypeEnum(Integer type, String desc) {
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

    public static FileUploadTypeEnum getDesc(Integer type) {
        return Arrays.asList(FileUploadTypeEnum.values()).stream()
                .filter(typeEnum -> typeEnum.getType() == type)
                .findFirst().orElse(null);
    }
}
