package com.ikas.ai.framework.enums;

/**
 * @Description: 缓存状态
 * @Author: qi.yilai
 * @Date: 2022/11/7 15:05
 * @Version: 1.0.0
 **/
public enum Cache {

    NO_CACHE((byte)0, "未开启"),

    CACHE((byte)1, "开启"),

    NOT_SUPPORTED((byte)-1, "不支持");

    Byte code;

    private String desc;

    private Cache(Byte code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Byte getCode() {
        return code;
    }

    public void setCode(Byte code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
