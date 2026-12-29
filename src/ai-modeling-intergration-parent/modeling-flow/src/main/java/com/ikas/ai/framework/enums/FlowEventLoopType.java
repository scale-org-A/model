package com.ikas.ai.framework.enums;

/**
 * @Description: 流处理器类型
 * @Author: qi.yilai
 * @Date: 2023/8/9 14:27
 * @Version: 1.0.0
 **/
public enum FlowEventLoopType {
    // 建模流程处理器
    NORMAL(1),

    // 发布流程处理器
    PUBLISH(2),

    // 子流程处理器
    SUB(3);
    ;

    private Integer type;

    FlowEventLoopType(Integer type) {
        this.type = type;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }
}
