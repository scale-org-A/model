package com.ikas.ai.framework.flow;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.enums.CalculateType;
import com.ikas.ai.framework.flow.http.FlowAppClearInvoker;

import java.util.Map;
import java.util.concurrent.ExecutorService;

/**
 * @Description: 同步处理全流程(处理同步应用)
 *
 *      与全流程有2个最大区别：
 *      1. 新增应用id
 *      2. 流程启动和关闭不需要执行创建和销毁sparkSession
 *
 * @Author: qi.yilai
 * @Date: 2023/10/16 11:02
 * @Version: 1.0.0
 **/
public class SyncFullFlow extends  FullFlow {

    private FlowAppClearInvoker flowAppClearInvoker;

    public SyncFullFlow(long projectId, String name, long flowId, long instanceId, Long tenantId, String remoteHost, JSONObject flowResource, String mode, Long appId, Map<String, Object> globalProperties, CalculateType calcType) {
        super(projectId, name, flowId, instanceId, tenantId, remoteHost, flowResource, mode, appId, globalProperties, calcType);
        flowAppClearInvoker = new FlowAppClearInvoker(remoteHost);
    }

    @Override
    public FlowType type() {
        return FlowType.SYNC_FULL_FLOW;
    }

    @Override
    public synchronized boolean start(ExecutorService executorService) {
        return super.start0(executorService, false);
    }

    @Override
    public synchronized void stop() {
        super.stop0();
        flowAppClearInvoker.invoke(tenantId(), getProjectId(), getFlowId(), getInstanceId(), appId, type().name());
    }

    @Override
    public void finish(ExecutorService executorService) {
        super.doFinish();
        flowAppClearInvoker.invoke(tenantId(), getProjectId(), getFlowId(), getInstanceId(), appId, type().name());
    }
}
