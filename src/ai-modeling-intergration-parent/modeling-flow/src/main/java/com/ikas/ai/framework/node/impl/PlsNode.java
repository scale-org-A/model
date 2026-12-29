package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.Converter;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Map;

/**
 * @Description: PLS算法(偏最小二乘回归)
 * @Author: qi.yilai
 * @Date: 2023/2/13 14:26
 * @Version: 1.0.0
 **/
public class PlsNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/model/pls";

    private static final String N_COMPONENTS = "n_components";
    private static Integer nComponents;

    public PlsNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.PLS;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> configs = Maps.newHashMap();
        configs.put(1l, N_COMPONENTS);
        return configs;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.nComponents = Integer.parseInt(configMap.get(N_COMPONENTS).getParamValue());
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
        params.put(N_COMPONENTS, this.nComponents);
        return params;
    }
}
