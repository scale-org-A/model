package com.ikas.ai.framework.node.impl.decisionTree;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractTemplateNode;

import java.util.Map;

public class DecisionTreeRegressionNode extends AbstractTemplateNode {
    private static final String CONTEXT_URL = "/api/algorithm/model/decision_tree_regressor";

    private static final String MIN_INFO_GAIN = "min_info_gain";
    private static final String MIN_INSTANCE_PER_NODE = "min_instance_per_node";

    public DecisionTreeRegressionNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap,
                MAX_DEPTH,
                MIN_INFO_GAIN,
                MIN_INSTANCE_PER_NODE,
                MODEL_PATH_DIR,
                MODEL_FILENAME_PREFIX,
                SCALER_TYPE,
                HYPER_PARAMS_CONFIG,
                SEED
                );
    }


    @Override
    public NodeType type() {
        return NodeType.DECISION_TREE_REGRESSION;
    }

    @Override
    public String contextUrl() {
        return CONTEXT_URL;
    }

}
