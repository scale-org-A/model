package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @Description: 数据过滤
 * @Author: qi.yilai
 * @Date: 2022年9月7日15:44:36
 * @Version: 1.0.0
 **/
public class DataFilterNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/data/filter";
    private static final String AND_OR_SELECT = "and_or_select";
    private static final String EXPRESSION = "expression";

    private Integer andOrSelect;
    private List<String> expression;

    public DataFilterNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.DATA_FILTER;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, AND_OR_SELECT);
        map.put(2L, EXPRESSION);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.andOrSelect = Integer.valueOf(configMap.get(AND_OR_SELECT).getParamValue());
        this.expression = JSON.parseArray(configMap.get(EXPRESSION).getParamValue(), String.class);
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
        params.put(AND_OR_SELECT, this.andOrSelect);
        params.put(EXPRESSION, this.expression);
        return params;
    }
}
