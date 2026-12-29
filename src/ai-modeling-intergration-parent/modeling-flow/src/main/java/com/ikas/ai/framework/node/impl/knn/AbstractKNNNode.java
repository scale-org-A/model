package com.ikas.ai.framework.node.impl.knn;

import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractTemplateNode;

import java.util.Map;

public abstract class AbstractKNNNode extends AbstractTemplateNode {

    protected static final String K_VALUE = "k_value";
    protected static final String P_VALUE = "p_value";
    protected static final String WEIGHT = "weight";
    protected static final String ALGORITHM = "algorithm";

    protected Integer kValue;
    protected Integer pValue;
    protected String weight;
    protected String algorithm;


    public AbstractKNNNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap,
                K_VALUE,
                P_VALUE,
                WEIGHT,
                ALGORITHM,
                SCALER_TYPE,
                MODEL_PATH_DIR,
                MODEL_FILENAME_PREFIX
                );
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        super.initParams(configMap);
        this.kValue = Integer.valueOf(configMap.get(K_VALUE).getParamValue());
        this.pValue = Integer.valueOf(configMap.get(P_VALUE).getParamValue());
        this.weight = configMap.get(WEIGHT).getParamValue();
        this.algorithm = configMap.get(ALGORITHM).getParamValue();
    }

    @Override
    public Map<String, Object> params() {
        Map<String, Object> params = super.params();
        params.put(K_VALUE, kValue);
        params.put(P_VALUE, pValue);
        params.put(WEIGHT, weight);
        params.put(ALGORITHM, algorithm);
        return params;
    }
}
