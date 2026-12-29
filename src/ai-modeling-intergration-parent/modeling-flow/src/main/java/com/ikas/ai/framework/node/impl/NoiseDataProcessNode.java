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
 * @Description: 噪音数据处理节点
 * @Author: qi.yilai
 * @Date: 2022/8/19 10:35
 * @Version: 1.0.0
 **/
public class NoiseDataProcessNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String CONTEXT_URL = "/api/algorithm/data/drop";

    private static final String COLUMNS = "columns";
    private static final String PRE_TYPE = "pre_type";
    private static final String IMPUTE_METHOD = "impute_method";
    private static final String WEIGHT = "weight";

    private List<String> columns;
    private List<Integer> preType;
    private List<String> imputeMethod;
    private List<Double> weight;

    public NoiseDataProcessNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.NOISE_DATA_PROCESS;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map map = Maps.newHashMap();
        map.put(1L, COLUMNS);
        map.put(2L, PRE_TYPE);
        map.put(3L, IMPUTE_METHOD);
        map.put(4L, WEIGHT);
        return map;
    }

    @Override
    public void doReady() {
        //N-OP
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.columns = JSONObject.parseArray(configMap.get(COLUMNS).getParamValue(), String.class);
        this.preType = JSONObject.parseArray(configMap.get(PRE_TYPE).getParamValue(), Integer.class);
        this.imputeMethod = JSONObject.parseArray(configMap.get(IMPUTE_METHOD).getParamValue(), String.class);
        this.weight = JSONObject.parseArray(configMap.get(WEIGHT).getParamValue(), Double.class);
    }

    @Override
    public void doFinish(JSONObject result) {
        //变量设定
    }

    @Override
    public String contextUrl() {
        return CONTEXT_URL;
    }

    @Override
    public Map<String, Object> params() {
        Map<String, Object> params = Maps.newHashMap();
        params.put(COLUMNS, columns);
        params.put(PRE_TYPE, preType);
        params.put(IMPUTE_METHOD, imputeMethod);
        params.put(WEIGHT, weight);
        return params;
    }
}
