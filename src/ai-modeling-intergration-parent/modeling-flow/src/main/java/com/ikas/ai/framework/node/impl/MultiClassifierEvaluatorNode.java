package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONArray;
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
 * @Description: 多分类评估器
 */
public class MultiClassifierEvaluatorNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/model/evaluator_multi_class";

    private static final String TRUE_LABEL = "true_label";
    private static final String PROBABILITY = "probability";
    private static final String PREDICTION = "prediction";
    private static final String METRICS_NAME = "metrics_name";

    private String trueLabel;
    private String probability;
    private String prediction;
    private JSONArray metricsName;

    public MultiClassifierEvaluatorNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.MULTI_CLASSIFIER_EVALUATOR;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1l, TRUE_LABEL);
        map.put(2l, PROBABILITY);
        map.put(3l, PREDICTION);
        map.put(4l,METRICS_NAME);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.trueLabel = configMap.get(TRUE_LABEL).getParamValue();
        this.probability = configMap.get(PROBABILITY).getParamValue();
        this.prediction = configMap.get(PREDICTION).getParamValue();
        this.metricsName = JSONArray.parseArray(configMap.get(METRICS_NAME).getParamValue());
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
        map.put(PROBABILITY, this.probability);
        map.put(PREDICTION, this.prediction);
        map.put(METRICS_NAME,this.metricsName);
        return map;
    }
}