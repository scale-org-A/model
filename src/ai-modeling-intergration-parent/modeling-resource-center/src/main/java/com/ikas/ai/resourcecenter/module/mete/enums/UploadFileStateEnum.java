package com.ikas.ai.resourcecenter.module.mete.enums;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/10/23 11:35
 * @version: V1.0
 */
public enum UploadFileStateEnum {

    UPLOADING(0, "上传中"),
    PROCESSING(0, "处理中"),
    SUCCESS(1, "成功"),
    FAIL(2, "失败"),
    CANCEL(3, "已取消");

    private int code;
    private String desc;

    UploadFileStateEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
