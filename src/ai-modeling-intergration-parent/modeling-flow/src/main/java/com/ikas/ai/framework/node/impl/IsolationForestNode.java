package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.Converter;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.HashMap;
import java.util.Map;

public class IsolationForestNode extends AbstractAlgorithmNode<JSONObject,JSONObject>{

    private static final String CONTEXT_URL = "";

    private final static String HYPER_PARAMS_CONFIG = "hyper_params_config";
    private final static String CONTAMINATION = "contamination";
    private final static String MAX_FEATURES = "max_features";
    private final static String MAX_SAMPLES = "max_samples";
    private final static String NUM_ESTIMATORS = "num_estimators";
    private final static String RANDOM_SEED = "random_seed";
    private final static String SCALER_TYPE = "scaler_type";

    private JSONObject hyperParamsConfig;
    private Float contamination;
    private Float maxFeatures;
    private Float maxSamples;
    private Integer numEstimators;
    private Integer randomSeed;
    private Integer scalerType;

    public IsolationForestNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow,  Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    /**
     * 节点类型
     *
     * @return
     */
    @Override
    public NodeType type() {
        return NodeType.ISOLATION_FOREST;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        HashMap<Long, String> map = Maps.newHashMap();
        map.put(1l,HYPER_PARAMS_CONFIG);
        map.put(2l,CONTAMINATION);
        map.put(3l,MAX_FEATURES);
        map.put(4l,MAX_SAMPLES);
        map.put(4l,NUM_ESTIMATORS);
        map.put(5l,RANDOM_SEED);
        map.put(6l,SCALER_TYPE);
        return map;
    }

    @Override
    public Map<String, Object> params() {
        HashMap<String, Object> map = Maps.newHashMap();
        map.put(HYPER_PARAMS_CONFIG,this.hyperParamsConfig);
        map.put(CONTAMINATION,this.contamination);
        map.put(MAX_FEATURES,this.maxFeatures);
        map.put(MAX_SAMPLES,this.maxSamples);
        map.put(NUM_ESTIMATORS,this.numEstimators);
        map.put(RANDOM_SEED,this.randomSeed);
        map.put(SCALER_TYPE,this.scalerType);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.hyperParamsConfig = JSONObject.parseObject(configMap.get(HYPER_PARAMS_CONFIG).getParamValue());
        this.contamination = Float.valueOf(configMap.get(CONTAMINATION).getParamValue());
        this.maxFeatures = Float.valueOf(configMap.get(MAX_FEATURES).getParamValue());
        this.maxSamples = Float.valueOf(configMap.get(MAX_SAMPLES).getParamValue());
        this.randomSeed = Integer.valueOf(configMap.get(RANDOM_SEED).getParamValue());
        this.numEstimators = Integer.valueOf(configMap.get(NUM_ESTIMATORS).getParamValue());
        this.scalerType = Integer.valueOf(configMap.get(SCALER_TYPE).getParamValue());
    }

    @Override
    public void doFinish(JSONObject result) {

    }

    @Override
    public String contextUrl() {
        return this.CONTEXT_URL;
    }

}
