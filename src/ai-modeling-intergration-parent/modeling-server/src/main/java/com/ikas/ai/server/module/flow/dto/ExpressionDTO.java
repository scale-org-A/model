package com.ikas.ai.server.module.flow.dto;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

@Data
public class ExpressionDTO {

    /**
     * 流程id
     */
    private Long modelProcDefId;

    /**
     * 前置节点的运行时流程参数
     */
    private JSONObject runtimeFlowParam;

    private String expression;
}
