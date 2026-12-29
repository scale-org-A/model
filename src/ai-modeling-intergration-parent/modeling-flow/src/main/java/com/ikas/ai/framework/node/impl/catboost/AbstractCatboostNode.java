package com.ikas.ai.framework.node.impl.catboost;

import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractTemplateNode;

import java.util.Map;

public abstract class AbstractCatboostNode extends AbstractTemplateNode {

    protected static final String ITERATIONS = "iterations";
    protected static final String L2_LEAF_REG = "l2LeafReg";
    protected static final String SUBSMAPLE = "subsample";
    protected static final String BORDER_COUNT = "borderCount";
    protected static final String RANDOM_STRENGTH = "randomStrength";

    protected Integer iterations;
    protected Float l2LeafReg;
    protected Float subsample;
    protected Integer borderCount;
    protected Integer randomStrength;

    public AbstractCatboostNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap,
                MAX_DEPTH,
                LEARNING_RATE,
                HYPER_PARAMS_CONFIG,
                ITERATIONS,
                L2_LEAF_REG,
                SUBSMAPLE,
                BORDER_COUNT,
                RANDOM_STRENGTH,
                SCALER_TYPE,
                MODEL_PATH_DIR,
                MODEL_FILENAME_PREFIX
                );
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        super.initParams(configMap);
        this.iterations = Integer.valueOf(configMap.get(ITERATIONS).getParamValue());
        this.l2LeafReg = Float.valueOf(configMap.get(L2_LEAF_REG).getParamValue());
        this.subsample = Float.valueOf(configMap.get(SUBSMAPLE).getParamValue());
        this.borderCount = Integer.valueOf(configMap.get(BORDER_COUNT).getParamValue());
        this.randomStrength = Integer.valueOf(configMap.get(RANDOM_STRENGTH).getParamValue());
    }

    @Override
    public Map<String, Object> params() {
        Map<String,Object> map = super.params();
        map.put(ITERATIONS,iterations);
        map.put(L2_LEAF_REG,l2LeafReg);
        map.put(SUBSMAPLE,subsample);
        map.put(BORDER_COUNT,borderCount);
        map.put(RANDOM_STRENGTH,randomStrength);
        return map;
    }
}
