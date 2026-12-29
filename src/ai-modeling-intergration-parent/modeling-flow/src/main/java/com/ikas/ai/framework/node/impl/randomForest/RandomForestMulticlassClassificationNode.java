package com.ikas.ai.framework.node.impl.randomForest;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.Map;

public class RandomForestMulticlassClassificationNode extends AbstractRandomForestNode{

    private static final String CONTEXT_URL = "/api/algorithm/model/random_forest_classify_multi";
    public RandomForestMulticlassClassificationNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.RANDOM_FOREST_MULTICLASS_CLASSIFICATION;
    }

    @Override
    public String contextUrl() {
        return this.CONTEXT_URL;
    }
}
