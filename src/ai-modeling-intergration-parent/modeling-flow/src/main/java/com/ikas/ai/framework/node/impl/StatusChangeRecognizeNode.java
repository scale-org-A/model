package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.Map;

/**
 * @Description: 设备状态识别
 * @Author: qi.yilai
 * @Date: 2024年9月9日11:37:36
 * @Version: 1.0.0
 **/
public class StatusChangeRecognizeNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/data/status_change_recognize";

    private static final String START_LOGICAL_OPERATOR = "start_logical_operator";
    private static final String START_LEAST_COUNT = "start_least_count";
    private static final String START_CONDITIONS = "start_conditions";
    private static final String END_LOGICAL_OPERATOR = "end_logical_operator";
    private static final String END_LEAST_COUNT = "end_least_count";
    private static final String END_CONDITIONS = "end_conditions";
    private static final String DESCRIPTION = "description";
    private static final String CACHE_ID = "cache_id";
    private static final String ANOMALY_LOGICAL_OPERATOR = "anomaly_logical_operator";
    private static final String ANOMALY_LEAST_COUNT = "anomaly_least_count";
    private static final String ANOMALY_CONDITIONS = "anomaly_conditions";
    private static final String DELAY = "delay";

    private String startLogicalOperator;
    private Integer startLeastCount;
    private JSONArray startConditions;
    private String endLogicalOperator;
    private Integer endLeastCount;
    private JSONArray endConditions;
    private String description;
    private String cacheId;
    private String anomalyLogicalOperator;
    private Integer anomalyLeastCount;
    private JSONArray anomalyConditions;
    private Integer delay;

    public StatusChangeRecognizeNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.STATUS_CHANGE_RECOGNIZE;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, START_LOGICAL_OPERATOR);
        map.put(2L, START_LEAST_COUNT);
        map.put(3L, START_CONDITIONS);
        map.put(4L, END_LOGICAL_OPERATOR);
        map.put(5L, END_LEAST_COUNT);
        map.put(6L, END_CONDITIONS);
        map.put(7L, DESCRIPTION);
        map.put(8L, CACHE_ID);
        map.put(9L, ANOMALY_LOGICAL_OPERATOR);
        map.put(10L, ANOMALY_LEAST_COUNT);
        map.put(11L, ANOMALY_CONDITIONS);
        map.put(12L, DELAY);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.startLogicalOperator = configMap.get(START_LOGICAL_OPERATOR).getParamValue();
        this.startLeastCount = Integer.parseInt(configMap.get(START_LEAST_COUNT).getParamValue());
        this.startConditions = JSONArray.parseArray(configMap.get(START_CONDITIONS).getParamValue());
        this.endLogicalOperator = configMap.get(END_LOGICAL_OPERATOR).getParamValue();
        this.endLeastCount = Integer.parseInt(configMap.get(END_LEAST_COUNT).getParamValue());
        this.endConditions = JSONArray.parseArray(configMap.get(END_CONDITIONS).getParamValue());
        this.description = configMap.get(DESCRIPTION).getParamValue();
        this.cacheId = configMap.get(CACHE_ID).getParamValue();
        this.anomalyLogicalOperator = configMap.get(ANOMALY_LOGICAL_OPERATOR).getParamValue();
        this.anomalyLeastCount = Integer.parseInt(configMap.get(ANOMALY_LEAST_COUNT).getParamValue());
        this.anomalyConditions = JSONArray.parseArray(configMap.get(ANOMALY_CONDITIONS).getParamValue());
        this.delay = Integer.parseInt(configMap.get(DELAY).getParamValue());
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
        Map<String, Object> params = Maps.newHashMap();
        params.put(START_LOGICAL_OPERATOR, this.startLogicalOperator);
        params.put(START_LEAST_COUNT, this.startLeastCount);
        params.put(START_CONDITIONS, this.startConditions);
        params.put(END_LOGICAL_OPERATOR, this.endLogicalOperator);
        params.put(END_LEAST_COUNT, this.endLeastCount);
        params.put(END_CONDITIONS, this.endConditions);
        params.put(DESCRIPTION, this.description);
        params.put(CACHE_ID, this.cacheId);
        params.put(ANOMALY_LOGICAL_OPERATOR, this.anomalyLogicalOperator);
        params.put(ANOMALY_LEAST_COUNT, this.anomalyLeastCount);
        params.put(ANOMALY_CONDITIONS, this.anomalyConditions);
        params.put(DELAY, this.delay);
        return params;
    }
}
