package com.ikas.ai.server.module.flow.enums;

/**
 * @Description: 自定义组件类型
 * @Author: qi.yilai
 * @Date: 2023/7/8 11:05
 * @Version: 1.0.0
 **/
public enum UserDefinedComponentType {

    SHARED((byte)1, "已分享"),

    IMPORT((byte)2, "外部导入"),

    ;

    public Byte getType() {
        return type;
    }

    public void setType(Byte type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    UserDefinedComponentType(Byte type, String name) {
        this.type = type;
        this.name = name;
    }

    private Byte type;

    private String name;
}
