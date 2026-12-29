package com.ikas.ai.framework.flow;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.enums.CalculateType;
import com.ikas.ai.framework.enums.FlowStatus;
import com.ikas.ai.framework.flow.http.FlowAppClearInvoker;
import com.ikas.ai.framework.node.ChainNode;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;

/**
 * @Description: 推理流程
 *  <p>
 *      推理流程和全流程功能基本保持一致， 相对于全流程有以下几个不同特征：
 *      1： 流程属于常驻 PublishFlowEventLoop， 执行完毕之后流程引擎不会主动清除该流程， 需要用户发起清理操作(例如，重新发布推理流程，取消发布推理流程)
 *      2： 推理流程执行完之后，清理流程状态和各个节点的状态、入参、出参等
 *      3： 推理流程启动之后，后续重新执行，由第一个节点数据流自动发起，也就是说第一个节点属于推流的算子（例如kafka），启动推流算子，产生新的数据，会一直循环执行流程
 *  </p>
 *
 * @Author: qi.yilai
 * @Date: 2022/10/27 14:23
 * @Version: 1.0.0
 **/
public class InferenceFlow extends FullFlow {
    protected volatile long inferStartTime;
    protected volatile long inferEndTime;

    private FlowAppClearInvoker flowAppClearInvoker;

    protected volatile int currentCycleTimes = 1;

    public InferenceFlow(long projectId, String name, long flowId, long instanceId, Long tenantId, String remoteHost, JSONObject flowResource, String mode, Long appId, Map<String, Object> globalProperties, CalculateType calcType) {
        super(projectId, name, flowId, instanceId, tenantId, remoteHost, flowResource, mode, appId, globalProperties, calcType);
        flowAppClearInvoker = new FlowAppClearInvoker(remoteHost);
    }

    @Override
    public FlowType type() {
        return FlowType.INFERENCE;
    }

    /**
     * 第一次启动（创建spark session）
     *
     * @param executorService
     * @return
     */
    @Override
    public synchronized boolean start(ExecutorService executorService) {
        inferStartTime = System.currentTimeMillis();
        return super.start(executorService);
    }

    /**
     * 循环启动(不执行创建spark session)
     *
     * @param executorService
     * @return
     */
    public synchronized boolean loopStart(ExecutorService executorService) {
        this.currentCycleTimes ++;
        return super.start0(executorService, false);
    }

    public void clear() {
        setStatus(FlowStatus.CREATED);
        currentNodes.clear();
        errors.clear();
        doingNodes.clear();
        clearFatal();
    }

    private void clearFatal() {
        for (ChainNode chainNode : chainNodeMap.values()) {
            chainNode.setFatal(false);
            chainNode.setCancel(false);
            chainNode.refreshCheckTime();
            chainNode.clear();
        }
    }

    @Override
    public void finish(ExecutorService executorService) {
        inferEndTime = System.currentTimeMillis();
        refreshGlobalProperties();
        super.doFinish();
        flowAppClearInvoker.invoke(tenantId(), getProjectId(), getFlowId(), getInstanceId(), appId, type().name());
    }

    /**
     * 流程执行完成会自动更新全局流程参数
     */
    private void refreshGlobalProperties() {
        List<ChainNode> endNodes = endNodes();
        ChainNode lastNode = null;

        for (ChainNode node : endNodes) {
            if (Objects.isNull(lastNode)) {
                lastNode = node;
            } else if (lastNode.getCurrentNode().endTime() < node.getCurrentNode().endTime()) {
                lastNode = node;
            }
        }
        if (Objects.nonNull(lastNode)) {
            Map<String, Object> properties = globalProperties();
            JSONObject tmpProperties = lastNode.getCurrentNode().props();
            for (String key : tmpProperties.keySet()) {
                properties.computeIfPresent(key, (k, v) -> tmpProperties.get(k));
            }
        }
    }

    @Override
    public Integer runningCycleTimes() {
        return currentCycleTimes;
    }

    @Override
    public synchronized void stop() {
        inferEndTime = System.currentTimeMillis();
        super.stop();
    }

    public long getInferStartTime() {
        return inferStartTime;
    }

    public long getInferEndTime() {
        return inferEndTime;
    }
}
