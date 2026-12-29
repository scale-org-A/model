package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @author: xu.yi
 * @create time: 2023/8/17
 * @Description: 聚类评估器
 */
public class ClusterEvaluationNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/model/evaluator_clustering";

    private static final String PREDICTION_COL = "prediction_col";
    private static final String FEATURES_COL = "features_col";
    private static final String METRICS_NAME = "metrics_name";
    private static final String DISTANCE_MEASURE = "distanceMeasure";

    private String predictionCol;
    private String featuresCol;
    private List<String> metricsName;
    private String distanceMeasure;

    public ClusterEvaluationNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }


    @Override
    public NodeType type() {
        return NodeType.CLUSTER_EVALUATION;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1l, PREDICTION_COL);
        map.put(2l, FEATURES_COL);
        map.put(3l, METRICS_NAME);
        map.put(4l, DISTANCE_MEASURE);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.predictionCol = configMap.get(PREDICTION_COL).getParamValue();
        this.featuresCol = configMap.get(FEATURES_COL).getParamValue();
        this.metricsName = Arrays.asList(configMap.get(METRICS_NAME).getParamValue().split(","));
        this.distanceMeasure = configMap.get(DISTANCE_MEASURE).getParamValue();
    }

    @Override
    public void doFinish(JSONObject result) {

    }

    @Override
    public String contextUrl() {
        return CONTEXT_URL;
    }

    @Override
    public Map<String, Object> params() {
        Map<String, Object> map = Maps.newHashMap();
        map.put(PREDICTION_COL, this.predictionCol);
        map.put(FEATURES_COL, this.featuresCol);
        map.put(METRICS_NAME, this.metricsName);
        map.put(DISTANCE_MEASURE, this.distanceMeasure);
        return map;
    }
}