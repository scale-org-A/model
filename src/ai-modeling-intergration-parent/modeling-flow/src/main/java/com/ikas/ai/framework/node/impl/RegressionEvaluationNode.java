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
 * @create time: 2023/8/17
 * @Description: 回归评估器
 */
public class RegressionEvaluationNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/model/evaluator_regressor";

    private static final String PREDICTIONCOL = "predictionCol";
    private static final String LABELCOL = "labelCol";
    private static final String METRICS_NAME = "metrics_name";

    private String predictionCol;
    private String labelCol;
    private List<String> metricsName;

    public RegressionEvaluationNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }


    @Override
    public NodeType type() {
        return NodeType.REGRESSION_EVALUATION;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1l, PREDICTIONCOL);
        map.put(2l, LABELCOL);
        map.put(3l, METRICS_NAME);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.predictionCol = configMap.get(PREDICTIONCOL).getParamValue();
        this.labelCol = configMap.get(LABELCOL).getParamValue();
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
        map.put(PREDICTIONCOL, this.predictionCol);
        map.put(LABELCOL, this.labelCol);
        map.put(METRICS_NAME, this.metricsName);
        return map;
    }
}