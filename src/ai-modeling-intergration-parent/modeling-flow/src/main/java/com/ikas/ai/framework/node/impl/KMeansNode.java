package com.ikas.ai.framework.node.impl;

import com.google.common.collect.Maps;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.Map;

/**
 * @author: xu.yi
 * @create time: 2023/8/17
 * @Description: KMeans聚类算法
 */
public class KMeansNode extends AbstractTemplateNode {
    private static final String CONTEXT_URL = "/api/algorithm/model/kmeans";

    private static final String K = "k";
    private static final String INITMODE = "initMode";
    private static final String DISTANCEMEASURE = "distanceMeasure";
    private static final String SCALER_TYPE = "scaler_type";
    private static final String SEED = "seed";

    private Integer k;
    private String initMode;
    private Integer maxIter;
    private String distanceMeasure;
    private Integer scalerType;
    private Integer seed;

    public KMeansNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap,MODEL_PATH_DIR, MODEL_FILENAME_PREFIX);
    }


    @Override
    public NodeType type() {
        return NodeType.KMEANS;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1l, K);
        map.put(2l, INITMODE);
        map.put(3l, MAX_ITER);
        map.put(4l, DISTANCEMEASURE);
        map.put(5l, SCALER_TYPE);
        map.put(6l, SEED);
        map.put(7l, MODEL_PATH_DIR);
        map.put(8l, MODEL_FILENAME_PREFIX);
        return map;
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        super.initParams(configMap);
        this.k = Integer.valueOf(configMap.get(K).getParamValue());
        this.initMode = configMap.get(INITMODE).getParamValue();
        this.maxIter = Integer.valueOf(configMap.get(MAX_ITER).getParamValue());
        this.distanceMeasure = configMap.get(DISTANCEMEASURE).getParamValue();
        this.scalerType = Integer.valueOf(configMap.get(SCALER_TYPE).getParamValue());
        this.seed = Integer.valueOf(configMap.get(SEED).getParamValue());
    }


    @Override
    public String contextUrl() {
        return CONTEXT_URL;
    }

    @Override
    public Map<String, Object> params() {
        Map<String, Object> map = super.params();
        map.put(K, this.k);
        map.put(INITMODE, this.initMode);
        map.put(MAX_ITER, this.maxIter);
        map.put(DISTANCEMEASURE, this.distanceMeasure);
        map.put(SCALER_TYPE, this.scalerType);
        map.put(SEED, this.seed);
        return map;
    }
}