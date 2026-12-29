package com.ikas.ai.server.module.model.enums;

/**
 * @author: xu.yi
 * @create time: 2023/11/17
 * @Description: 结果监测处理异常
 */
public enum ResultMonitoringEnum {
    RUNNING(0, "任务开始"),
    SUCCESS(1, "结果数据拉取并保存成功"),
    FAILED(2, "结果数据拉取并保存失败，请检查应用状态"),
    NOT_SUPPORTED(3, "不支持的应用类型"),
    CANCELLED(4, "任务取消");


    int type;
    String message;

    ResultMonitoringEnum(int type, String message){
        this.type = type;
        this.message = message;
    }

    public int getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }
}
