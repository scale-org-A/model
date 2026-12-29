package com.ikas.ai.framework.node.impl.randomForest;

import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractTemplateNode;

import java.util.Map;

/**
 * @Description: 随机森林分类
 * @Author: qi.yilai
 * @Date: 2022/8/19 10:35
 * @Version: 1.0.0
 **/
public abstract class AbstractRandomForestNode extends AbstractTemplateNode {
    private static final String FEATURE_SUBSET_STRATEGY = "featureSubsetStrategy";
    protected static final String MAX_DEPTH = "maxDepth";

    private String featureSubsetStrategy;


    public AbstractRandomForestNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap,
                NUM_TREES,
                MAX_DEPTH,
                MODEL_PATH_DIR,
                MODEL_FILENAME_PREFIX,
                SCALER_TYPE,
                FEATURE_SUBSET_STRATEGY,
                SEED,
                HYPER_PARAMS_CONFIG
                );
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        super.initParams(configMap);
        featureSubsetStrategy = configMap.get(FEATURE_SUBSET_STRATEGY).getParamValue();
    }

    @Override
    public Map<String, Object> params() {
        Map<String, Object> paramsMap = super.params();
        paramsMap.put(FEATURE_SUBSET_STRATEGY, this.featureSubsetStrategy);
        return paramsMap;
    }

}
