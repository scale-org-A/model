package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.List;
import java.util.Map;

/**
 * @author: xu.yi
 * @create time: 2023/8/16
 * @Description: 二分类评估器
 */
public class BinaryClassifierEvaluatorNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/model/evaluator_binary_class";

    private static final String TRUE_LABEL = "true_label";
    private static final String POSITIVE_SAMPLE_LABEL = "positive_sample_label";
    private static final String PROBABILITY = "probability";
    private static final String PREDICTION = "prediction";
    private static final String METRICS_NAME = "metrics_name";

    private String trueLabel;
    private Integer positiveSampleLabel;
    private String probability;
    private String prediction;
    private List<String> metricsName;

    public BinaryClassifierEvaluatorNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }


    @Override
    public NodeType type() {
        return NodeType.BINARY_CLASSIFIER_EVALUATOR;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1l, TRUE_LABEL);
        map.put(2l, POSITIVE_SAMPLE_LABEL);
        map.put(3l, PROBABILITY);
        map.put(4l, PREDICTION);
        map.put(5l, METRICS_NAME);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.trueLabel = configMap.get(TRUE_LABEL).getParamValue();
        this.positiveSampleLabel = Integer.valueOf(configMap.get(POSITIVE_SAMPLE_LABEL).getParamValue());
        this.probability = configMap.get(PROBABILITY).getParamValue();
        this.prediction = configMap.get(PREDICTION).getParamValue();
        this.metricsName = JSONObject.parseArray(configMap.get(METRICS_NAME).getParamValue(), String.class);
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
        map.put(TRUE_LABEL, this.trueLabel);
        map.put(POSITIVE_SAMPLE_LABEL, this.positiveSampleLabel);
        map.put(PROBABILITY, this.probability);
        map.put(PREDICTION, this.prediction);
        map.put(METRICS_NAME, this.metricsName);
        return map;
    }
}