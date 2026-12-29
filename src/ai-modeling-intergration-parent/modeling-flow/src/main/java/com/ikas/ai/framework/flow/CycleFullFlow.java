package com.ikas.ai.framework.flow;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.enums.CalculateType;
import com.ikas.ai.framework.flow.http.FlowStopInvoker;

import java.util.Map;
import java.util.concurrent.ExecutorService;

/**
 * @Description: 支持多次循环的全流程（和循环组件没有任何关系）
 * @Author: qi.yilai
 * @Date: 2024/8/15 10:33
 * @Version: 1.0.0
 **/
public class CycleFullFlow extends InferenceFlow {

    private int maxCycleTimes;
    // 流程完成执行
    protected FlowStopInvoker flowStopInvoker;

    public CycleFullFlow(long projectId, String name, long flowId, long instanceId, Long tenantId, String remoteHost, JSONObject flowResource, String mode, Map<String, Object> globalProperties, int maxCycleTimes, CalculateType calcType) {
        super(projectId, name, flowId, instanceId, tenantId, remoteHost, flowResource, mode, Flow.DEFAULT_APP_ID, globalProperties, calcType);
        this.maxCycleTimes = maxCycleTimes;
        this.flowStopInvoker = new FlowStopInvoker(remoteHost);
    }

    @Override
    public FlowType type() {
        return FlowType.CYCLE_FULL_FLOW;
    }

    public boolean isFinishCycle() {
        return currentCycleTimes >= maxCycleTimes;
    }

    public void loopFinish(ExecutorService executorService) {
        super.finish(executorService);
    }

    @Override
    public void finish(ExecutorService executorService) {
        doFinish();
        flowStopInvoker.invoke(tenantId(), getProjectId(), getFlowId(), getInstanceId(), appId, type().name());
    }
}
