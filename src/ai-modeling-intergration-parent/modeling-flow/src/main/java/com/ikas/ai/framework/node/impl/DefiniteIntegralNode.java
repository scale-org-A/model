package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.Converter;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: 定积分算法节点
 * @Author: qi.yilai
 * @Date: 2023/11/21 10:43
 * @Version: 1.0.0
 **/
public class DefiniteIntegralNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/data/definite_integral";

    private static final String X_AXIS = "x_axis";
    private static final String Y_AXIS = "y_axis";

    private String xAxis;
    private List<String> yAxis;

    public DefiniteIntegralNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.DEFINITE_INTEGRAL;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        HashMap<Long,String> map = Maps.newHashMap();
        map.put(1l, X_AXIS);
        map.put(2l, Y_AXIS);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.xAxis = configMap.get(X_AXIS).getParamValue();
        this.yAxis = JSON.parseArray(configMap.get(Y_AXIS).getParamValue(), String.class);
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
        params.put(X_AXIS, this.xAxis);
        params.put(Y_AXIS, this.yAxis);
        return params;
    }
}
