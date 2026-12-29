package com.ikas.ai.framework.enums;

/**
 * @Description: 消息的状态
 * @Author: qi.yilai
 * @Date: 2022/8/24 20:23
 * @Version: 1.0.0
 **/
public enum MessageStatus {

    SUCCESS(0),

    FAILURE(-1);

    private int status;

    MessageStatus(int status) {
        this.status = status;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }
}
