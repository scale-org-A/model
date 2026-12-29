package com.ikas.ai.framework.flow;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.node.ChainNode;
import com.ikas.ai.framework.node.impl.subFlow.SubFlowInputNode;
import com.ikas.ai.framework.node.impl.subFlow.SubFlowOutputNode;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

/**
 * @Description: 子局部流程
 * @Author: qi.yilai
 * @Date: 2023/7/11 21:10
 * @Version: 1.0.0
 **/
public class SubPartFlow extends PartFlow implements SubFlow {

    private Long ownerNodeInstanceId;

    private Flow ownerFlow;

    private ChainNode ownerChainNode;

    protected ChainNode startNode;

    protected ChainNode endNode;

    public SubPartFlow(long projectId, String name, long flowId, long instanceId, Long tenantId, String remoteHost, long ownerNodeInstanceId, Map<String, Object> globalProperties) {
        super(projectId, name, flowId, instanceId, tenantId, remoteHost, globalProperties);
        this.ownerNodeInstanceId = ownerNodeInstanceId;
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
    public synchronized boolean start(ExecutorService executorService) {
        return start0(executorService, false);
    }

    @Override
    public void finish(ExecutorService executorService) {
        // 不调用暂停流程接口
        doFinish();
        ownerFlow.finishChainNode(ownerChainNode, AlgorithmNodeStatus.FAILURE.getStatus(), "子流程终止", null, new JSONObject());
        ownerFlow.finish(executorService);
        ownerFlow.getFlowEventLoop().removeFlow(ownerFlow);
    }

    @Override
    public synchronized void stop() {
        stop0();
    }

    protected void cleanStatus(List<ChainNode> nodes) {
        nodes = nodes.stream().filter(chainNode -> !(chainNode.getCurrentNode() instanceof SubFlowInputNode)).collect(Collectors.toList());
        super.cleanStatus(nodes);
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

    }

    @Override
    public FlowType type() {
        return FlowType.SUB_PART;
    }

    @Override
    public Long getOwnerNodeInstanceId() {
        return ownerNodeInstanceId;
    }

    @Override
    public void setChainNodeMap(Map<Long, ChainNode> chainNodeMap) {
        super.setChainNodeMap(chainNodeMap);
        initNodes();
    }
}
