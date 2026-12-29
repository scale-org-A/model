package com.ikas.ai.filesystem.minio.enums;

public enum ResultStatus {
    /**
     * 1 开头为判断文件在系统的状态
     */
    IS_HAVE(100, "文件已存在！"),

    NO_HAVE(101, "该文件没有上传过。"),

    ING_HAVE(102, "该文件上传了一部分。"),

    UPLOAD_SUCCESS(200, "该文件上传了一部分。");


    private final int value;

    private final String desc;


    ResultStatus(int value, String reasonPhrase) {
        this.value = value;
        this.desc = reasonPhrase;
    }

    public int getValue() {
        return value;
    }

    public String desc() {
        return desc;
    }
}