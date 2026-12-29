package com.ikas.ai.framework.flow;

import com.ikas.ai.framework.node.ChainNode;
import com.ikas.ai.framework.node.impl.cycle.group.GroupCycleFlowEndNode;
import com.ikas.ai.framework.node.impl.cycle.group.GroupCycleFlowStartNode;

import java.util.Map;

/**
 * @Description: 分组循环子局部流程
 * @Author: qi.yilai
 * @Date: 2023/7/11 21:10
 * @Version: 1.0.0
 **/
public class GroupCycleSubPartFlow extends SubPartFlow implements SubFlow {

    public GroupCycleSubPartFlow(long projectId, String name, long flowId, long instanceId, Long tenantId, String remoteHost, long ownerNodeInstanceId, Map<String, Object> globalProperties) {
        super(projectId, name, flowId, instanceId, tenantId, remoteHost, ownerNodeInstanceId, globalProperties);
    }

    @Override
    public FlowType type() {
        return FlowType.GROUP_SUB_PART_FLOW;
    }

    @Override
    public void setChainNodeMap(Map<Long, ChainNode> chainNodeMap) {
        this.chainNodeMap = chainNodeMap;
        for (ChainNode chainNode : chainNodeMap.values()) {
            if (chainNode.isSuccess()) {
                finishedNodes.add(chainNode);
            }
        }
        initNodes();
    }

    private void initNodes() {
        if (!startNodes.isEmpty()) {
            startNode = startNodes.stream().filter(node -> node.getCurrentNode() instanceof GroupCycleFlowStartNode).findFirst().get();
        }
        if (!endNodes.isEmpty()) {
            endNode = endNodes.stream().filter(node -> node.getCurrentNode() instanceof GroupCycleFlowEndNode).findFirst().get();
        }
    }
}
