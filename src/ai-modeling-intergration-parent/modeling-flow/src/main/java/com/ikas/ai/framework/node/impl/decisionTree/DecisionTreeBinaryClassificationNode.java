package com.ikas.ai.framework.node.impl.decisionTree;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.Map;

public class DecisionTreeBinaryClassificationNode extends AbstractDecisionTreeNode{
    private static final String CONTEXT_URL = "/api/algorithm/model/decision_tree_classify_binary";

    public DecisionTreeBinaryClassificationNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap);
    }

    /**
     * 节点类型
     *
     * @return
     */
    @Override
    public NodeType type() {
        return NodeType.DECISION_TREE_BINARY_CLASSIFICATION;
    }

    @Override
    public String contextUrl() {
        return this.CONTEXT_URL;
    }

}
