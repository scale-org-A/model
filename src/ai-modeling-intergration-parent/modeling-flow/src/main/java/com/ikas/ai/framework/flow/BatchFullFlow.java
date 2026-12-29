package com.ikas.ai.framework.flow;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.enums.CalculateType;

import java.util.Map;

/**
 * @Description: 批处理全流程(处理批处理应用)
 *
 *      逻辑行为和全流程一致，
 *      1.新增了应用id
 *      2.流程启动和关闭不需要执行创建和销毁sparkSession
 *
 * @Author: qi.yilai
 * @Date: 2023/10/16 11:02
 * @Version: 1.0.0
 **/
public class BatchFullFlow extends  SyncFullFlow {

    public BatchFullFlow(long projectId, String name, long flowId, long instanceId, long tenantId, String remoteHost, JSONObject flowResource, String mode, Long appId, Map<String, Object> globalProperties, CalculateType calcType) {
        super(projectId, name, flowId, instanceId, tenantId, remoteHost, flowResource, mode, appId, globalProperties, calcType);
    }

    @Override
    public FlowType type() {
        return FlowType.BATCH_FULL_FLOW;
    }
}
