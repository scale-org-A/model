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
 * @Description: 缺失值处理
 * @Author: qi.yilai
 * @Date: 2024/7/9 10:34
 * @Version: 1.0.0
 **/
public class MissingValueHandlerNode extends AbstractAlgorithmNode<JSONObject,JSONObject> {

    private static final String CONTEXT_URL = "/api/algorithm/data/missing_value_handler";
    private static final String IMPUTE_INFO = "impute_info";

    private JSONArray imputeInfo;

    public MissingValueHandlerNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.MISSING_VALUE_HANDLER;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map map = Maps.newHashMap();
        map.put(1L, IMPUTE_INFO);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.imputeInfo = JSONArray.parseArray(configMap.get(IMPUTE_INFO).getParamValue());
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
        map.put(IMPUTE_INFO, this.imputeInfo);
        return map;
    }
}
