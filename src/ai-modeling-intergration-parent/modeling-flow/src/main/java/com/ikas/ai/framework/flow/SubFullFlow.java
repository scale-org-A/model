package com.ikas.ai.framework.flow;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.enums.FlowStatus;
import com.ikas.ai.framework.event.FlowEvent;
import com.ikas.ai.framework.node.ChainNode;
import com.ikas.ai.framework.node.impl.subFlow.SubFlowInputNode;
import com.ikas.ai.framework.node.impl.subFlow.SubFlowOutputNode;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

/**
 * @Description: 子流程
 *      子流程归属于父流程
 *
 * @Author: qi.yilai
 * @Date: 2023/7/7 15:50
 * @Version: 1.0.0
 **/
public class SubFullFlow extends FullFlow implements SubFlow {

    private static final String ROUTES = "routes";
    private static final String DF_PREFIX = "df";

    private Long ownerNodeInstanceId;

    protected Flow ownerFlow;

    protected ChainNode ownerChainNode;

    protected ChainNode startNode;

    protected ChainNode endNode;

    public SubFullFlow(long projectId, String name, long flowId, long instanceId, Long tenantId, String remoteHost, long ownerNodeInstanceId, Map<String, Object> globalProperties) {
        super(projectId, name, flowId, instanceId, tenantId, remoteHost, globalProperties);
        this.ownerNodeInstanceId = ownerNodeInstanceId;
    }

    public SubFullFlow(long projectId, String name, long flowId, long instanceId, Long tenantId, String remoteHost, Long appId, long ownerNodeInstanceId, Map<String, Object> globalProperties) {
        this(projectId, name, flowId, instanceId, tenantId, remoteHost, ownerNodeInstanceId, globalProperties);
        this.appId = appId;
    }

    private void initNodes() {
        if (!startNodes.isEmpty()) {
            startNode = startNodes.stream().filter(node -> node.getCurrentNode() instanceof SubFlowInputNode).findFirst().get();
        }
        if (!endNodes.isEmpty()) {
            endNode = endNodes.stream().filter(node -> node.getCurrentNode() instanceof SubFlowOutputNode).findFirst().get();
        }
    }

    @Override
    public void setChainNodeMap(Map<Long, ChainNode> chainNodeMap) {
        super.setChainNodeMap(chainNodeMap);
        initNodes();
    }

    @Override
    public synchronized boolean start(ExecutorService executorService) {
        return start0(executorService, false);
    }

    @Override
    public void finish(ExecutorService executorService) {
        // 不调用暂停流程接口
        doFinish();
        Object result = endNode.getCurrentNode().result();
        FlowStatus status = getStatus();
        if (status == FlowStatus.SUCCESS) {
            if (endNode.isCancel()) {
                String warning = getCancelCause();
                // 如果子流程出现数据路由，路由结果返回false, 那么主流程节点设置路由false
                Map<String, Boolean> routeResult = Maps.newHashMap();
                routeResult.put(DF_PREFIX, false);
                if (Objects.isNull(result)) {
                    result = new JSONObject();
                }
                ((JSONObject)result).put(ROUTES, routeResult);
                ownerFlow.finishChainNode(ownerChainNode, AlgorithmNodeStatus.SUCCESS.getStatus(), null, warning,  (JSONObject) result);
            } else {
                ownerFlow.finishChainNode(ownerChainNode, AlgorithmNodeStatus.SUCCESS.getStatus(), null, null,  (JSONObject) result);
            }
        } else {
            String message = getCause();
            // 失败result为空
            ownerFlow.finishChainNode(ownerChainNode, AlgorithmNodeStatus.FAILURE.getStatus(), message, null, new JSONObject());
        }
        ownerFlow.execute(executorService);
        synchronized (ownerFlow) {
            if (ownerFlow.isFinish() || ownerFlow.isFatal()) {
                ownerFlow.finish(executorService);
                ownerFlow.getFlowEventLoop().removeFlow(ownerFlow);
            }
        }
    }

    @Override
    protected void doFinish() {
        endTime = System.currentTimeMillis();
        if (!started) {
            // 流程无法正常启动直接失败处理
            setStatus(FlowStatus.FAILURE);
            FlowEvent flowEvent = createFlowEvent(FlowStatus.FAILURE, "调用服务【流程启动】接口异常");
            fireEvent(flowEvent);
            return;
        }

        // 子流程如果输出节点被取消，那么该子流程所属的父节点做成功处理，主流程做成功处理
        if (errors.isEmpty()) {
            setStatus(FlowStatus.SUCCESS);
            FlowEvent flowEvent = createFlowEvent(FlowStatus.SUCCESS, new JSONObject());
            fireEvent(flowEvent);
        } else {
            setStatus(FlowStatus.FAILURE);
            FlowEvent flowEvent = createFlowEvent(FlowStatus.FAILURE, getCause());
            fireEvent(flowEvent);
        }
    }

    protected String getCancelCause() {
        List<ChainNode> cancelNodes = chainNodeMap.values().stream().filter(ChainNode::isCancel).collect(Collectors.toList());
        String errorTips = "%s 被取消执行";
        List<String> chainNodeNames = cancelNodes.stream().map(node -> "【" + node.getCurrentNode().name() + "】").collect(Collectors.toList());
        return String.format(errorTips, StringUtils.join(chainNodeNames, "、"));
    }

    @Override
    public synchronized void stop() {
        stop0();
        getFlowEventLoop().removeFlow(this);
    }

    @Override
    public void setOwner(Flow flow) {
        this.ownerFlow = flow;
    }

    @Override
    public Flow getOwner() {
        return ownerFlow;
    }

    @Override
    public void setOwnerChainNode(ChainNode chainNode) {
        this.ownerChainNode = chainNode;
    }

    @Override
    public ChainNode getOwnerChainNode() {
        return ownerChainNode;
    }

    @Override
    public void clear() {
        currentNodes.clear();
        errors.clear();
        doingNodes.clear();
        clearFatal();
    }

    private void clearFatal() {
        for (ChainNode chainNode : chainNodeMap.values()) {
            chainNode.setFatal(false);
            chainNode.refreshCheckTime();
            chainNode.clear();
        }
    }

    @Override
    public FlowType type() {
        return FlowType.SUB_FULL;
    }

    @Override
    public Long getOwnerNodeInstanceId() {
        return ownerNodeInstanceId;
    }
}
