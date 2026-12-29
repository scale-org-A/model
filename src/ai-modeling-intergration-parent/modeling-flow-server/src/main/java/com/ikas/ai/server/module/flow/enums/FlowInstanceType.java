package com.ikas.ai.server.module.flow.enums;

/**
 * @Description: 流程实例类型
 * @Author: qi.yilai
 * @Date: 2023/8/9 11:38
 * @Version: 1.0.0
 **/
public enum FlowInstanceType {

    NORMAL((byte)1),

    PUBLISH((byte)2),
    ;

    private Byte type;

    FlowInstanceType(Byte type) {
        this.type = type;
    }

    public Byte getType() {
        return type;
    }

    public void setType(Byte type) {
        this.type = type;
    }
}
