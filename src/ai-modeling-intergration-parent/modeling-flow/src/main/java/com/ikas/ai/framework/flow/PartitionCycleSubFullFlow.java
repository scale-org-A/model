package com.ikas.ai.framework.flow;

import com.ikas.ai.framework.node.ChainNode;
import com.ikas.ai.framework.node.impl.cycle.partition.PartitionCycleFlowEndNode;
import com.ikas.ai.framework.node.impl.cycle.partition.PartitionCycleFlowStartNode;

import java.util.Map;

/**
 * @ClassName: CycleSubFlowFlow
 * @description: 分块循环的子流程
 * @author: qi.yilai
 * @create: 2025-02-10 10:24
 */
public class PartitionCycleSubFullFlow extends CycleSubFullFlow {

    public PartitionCycleSubFullFlow(long projectId, String name, long flowId, long instanceId, Long tenantId, String remoteHost, Long appId, long ownerNodeInstanceId, Map<String, Object> globalProperties) {
        super(projectId, name, flowId, instanceId, tenantId, remoteHost, appId, ownerNodeInstanceId, globalProperties);
    }

    public PartitionCycleSubFullFlow(long projectId, String name, long flowId, long instanceId, Long tenantId, String remoteHost, long ownerNodeInstanceId, Map<String, Object> globalProperties) {
        super(projectId, name, flowId, instanceId, tenantId, remoteHost, ownerNodeInstanceId, globalProperties);
    }

    @Override
    public void setChainNodeMap(Map<Long, ChainNode> chainNodeMap) {
        this.chainNodeMap = chainNodeMap;
        initNodes();
    }

    private void initNodes() {
        if (!startNodes.isEmpty()) {
            startNode = startNodes.stream().filter(node -> node.getCurrentNode() instanceof PartitionCycleFlowStartNode).findFirst().get();
        }
        if (!endNodes.isEmpty()) {
            endNode = endNodes.stream().filter(node -> node.getCurrentNode() instanceof PartitionCycleFlowEndNode).findFirst().get();
        }
    }

    @Override
    public FlowType type() {
        return FlowType.PARTITION_CYCLE_SUB_FLOW;
    }
}