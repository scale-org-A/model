package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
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
 * @Description: 变量设定节点
 * @Author: qi.yilai
 * @Date: 2022/8/19 10:35
 * @Version: 1.0.0
 **/
public class VariableSetNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/variable/set";
    private static final String VARIABLE_SETTINGS = "variable_settings";

    private JSONObject variableSettings;

    public VariableSetNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.VARIABLE_SET;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, VARIABLE_SETTINGS);
        return map;
    }

    @Override
    public void doReady() {
        //N-OP
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.variableSettings = JSONObject.parseObject(configMap.get(VARIABLE_SETTINGS).getParamValue());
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
        params.put(VARIABLE_SETTINGS, variableSettings);
        return params;
    }
}
