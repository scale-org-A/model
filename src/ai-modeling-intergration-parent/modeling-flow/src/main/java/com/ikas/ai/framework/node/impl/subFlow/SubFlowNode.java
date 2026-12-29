package com.ikas.ai.framework.node.impl.subFlow;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.flow.SubFlow;
import com.ikas.ai.framework.flowLoop.impl.SubFlowEventLoop;
import com.ikas.ai.framework.node.AbstractSubFlowNode;
import com.ikas.ai.framework.node.ChainNode;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @Description: 子流程节点
 * @Author: qi.yilai
 * @Date: 2023/7/7 14:18
 * @Version: 1.0.0
 **/
@Slf4j
public class SubFlowNode extends AbstractSubFlowNode {

    public SubFlowNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, SubFlow subFlow, SubFlowEventLoop flowEventLoop) {
        super(name, nodeId, instanceId, remoteHost, flow, subFlow, flowEventLoop);
    }

    @Override
    public NodeType type() {
        return NodeType.SUB_FLOW;
    }


    @Override
    public void init() {
        List<ChainNode> startNodes = subFlow.startNodes();
        if (!startNodes.isEmpty()) {
            startNode = startNodes.stream().filter(node -> node.getCurrentNode() instanceof SubFlowInputNode).findFirst().get();
        }

        List<ChainNode> endNodes = subFlow.endNodes();
        if (!endNodes.isEmpty()) {
            endNode = endNodes.stream().filter(node -> node.getCurrentNode() instanceof SubFlowOutputNode).findFirst().get();
        }
    }
}
