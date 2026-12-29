package com.ikas.ai.framework.flow;

/**
 * @Description: 流程类型
 * @Author: qi.yilai
 * @Date: 2022/9/28 15:49
 * @Version: 1.0.0
 **/
public enum FlowType {

    // 自动全流程执行
    FULL("全流程"),

    // 指定节点部分执行(执行至该节点)
    PART("分步流程"),

    // 从缓存节点执行
    PART_FROM_CACHED("缓存执行流程"),

    SUB_FULL("全子流程"),

    SUB_PART("局部子流程"),

    BATCH_FULL_FLOW("批处理应用-流程"),

    // 推理流程（发布的流处理）
    INFERENCE("流处理应用-流程"),

    SYNC_FULL_FLOW("同步处理应用-流程"),

    CYCLE_FULL_FLOW("循环全流程"),

    FOR_CYCLE_SUB_FLOW("for循环子流程"),

    WHILE_CYCLE_SUB_FLOW("while循环子流程"),

    FOR_SUB_PART_FLOW("for循环局部子流程"),

    WHILE_SUB_PART_FLOW("while循环局部子流程"),

    GROUP_CYCLE_SUB_FLOW("分组循环子流程"),

    GROUP_SUB_PART_FLOW("分组循环局部子流程"),

    PARTITION_CYCLE_SUB_FLOW("分块循环子流程"),

    PARTITION_SUB_PART_FLOW("分块循环局部子流程"),
    ;

    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    private FlowType(String name) {
        this.name = name;
    }

    public static FlowType of(String name) {
        for (FlowType flowType : FlowType.values()) {
            if (flowType.name().equals(name)) {
                return flowType;
            }
        }
        return null;
    }
}
