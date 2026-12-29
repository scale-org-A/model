package com.ikas.ai.framework.node.impl.catboost;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.Map;

public class CatboostRegressionNode extends AbstractCatboostNode {

    protected final static String CONTEXT_URL = "";

    public CatboostRegressionNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap);
    }

    /**
     * 节点类型
     *
     * @return
     */
    @Override
    public NodeType type() {
        return NodeType.CATBOOST_REGRESSION;
    }

    @Override
    public String contextUrl() {
        return this.CONTEXT_URL;
    }
}
