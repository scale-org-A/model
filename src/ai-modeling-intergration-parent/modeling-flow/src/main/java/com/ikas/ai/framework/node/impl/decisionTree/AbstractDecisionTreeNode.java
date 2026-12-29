package com.ikas.ai.framework.node.impl.decisionTree;

import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractTemplateNode;

import java.util.Map;

public abstract class AbstractDecisionTreeNode extends AbstractTemplateNode {

    private static final String IMPURITY = "impurity";
    private static final String MIN_INFO_GAIN = "min_info_gain";
    private static final String MIN_INSTANCE_PER_NODE = "min_instance_per_node";

    private String impurity;
    private Float minInfoGain;
    private Integer minInstancePerNode;

    public AbstractDecisionTreeNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap,
                IMPURITY,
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
    public void initParams(Map<String, NodeConfig> configMap) {
        super.initParams(configMap);
        this.impurity = configMap.get(IMPURITY).getParamValue();
        this.minInfoGain = Float.valueOf(configMap.get(MIN_INFO_GAIN).getParamValue());
        this.minInstancePerNode = Integer.valueOf(configMap.get(MIN_INSTANCE_PER_NODE).getParamValue());
    }

    @Override
    public Map<String, Object> params() {
        Map<String,Object> map = super.params();
        map.put(IMPURITY,impurity);
        map.put(MIN_INFO_GAIN,minInfoGain);
        map.put(MIN_INSTANCE_PER_NODE,minInstancePerNode);
        return map;
    }

}
