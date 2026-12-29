package com.ikas.ai.framework.node.impl.cycle.group;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.flow.SubFlow;
import com.ikas.ai.framework.flowLoop.impl.SubFlowEventLoop;
import com.ikas.ai.framework.node.AbstractSubFlowNode;
import com.ikas.ai.framework.node.ChainNode;

import java.util.List;

/**
 * @ClassName: GroupCycleFlowNode
 * @description: 分组循环节点
 * @author: qi.yilai
 * @create: 2025-02-10 14:32
 */
public class GroupCycleFlowNode extends AbstractSubFlowNode {

    public GroupCycleFlowNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, SubFlow subFlow, SubFlowEventLoop flowEventLoop) {
        super(name, nodeId, instanceId, remoteHost, flow, subFlow, flowEventLoop);
    }

    @Override
    public NodeType type() {
        return NodeType.GROUP_CYCLE;
    }

    @Override
    public void init() {
        List<ChainNode> startNodes = subFlow.startNodes();
        if (!startNodes.isEmpty()) {
            startNode = startNodes.stream().filter(node -> node.getCurrentNode() instanceof GroupCycleFlowStartNode).findFirst().get();
        }

        List<ChainNode> endNodes = subFlow.endNodes();
        if (!endNodes.isEmpty()) {
            endNode = endNodes.stream().filter(node -> node.getCurrentNode() instanceof GroupCycleFlowEndNode).findFirst().get();
        }
    }
}