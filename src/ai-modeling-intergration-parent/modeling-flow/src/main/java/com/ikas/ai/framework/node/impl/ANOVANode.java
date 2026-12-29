package com.ikas.ai.framework.node.impl;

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
 * @Description: 方差分析算法
 * @Author: qi.yilai
 * @Date: 2023/2/13 11:46
 * @Version: 1.0.0
 **/
public class ANOVANode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/variance/analysis";

    private static final String FACTORY = "factor";
    private static final String VALUE = "value";
    private static final String INTERACTION = "interaction";

    private List<String> factor;
    private String value;
    private Boolean interaction;

    public ANOVANode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.ANOVA;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1l, FACTORY);
        map.put(2l, VALUE);
        map.put(3l, INTERACTION);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.factor = Arrays.asList(StringUtils.split(configMap.get(FACTORY).getParamValue(), ","));
        this.value = configMap.get(VALUE).getParamValue();
        this.interaction = Boolean.valueOf(configMap.get(INTERACTION).getParamValue());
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
        map.put(FACTORY, this.factor);
        map.put(VALUE, this.value);
        map.put(INTERACTION, this.interaction);
        return map;
    }
}
