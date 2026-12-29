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
 * @author: xu.yi
 * @create time: 2023/8/16
 * @Description: 卡方检验算法
 */
public class ChiSquareTestNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/data/chi_squared";

    private static final String SELECT_COLUMNS = "select_columns";
    private static final String LABEL = "label";

    private List<String> selectColumns;
    private String label;

    public ChiSquareTestNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.CHI_SQUARED_TEST;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1l, SELECT_COLUMNS);
        map.put(2l, LABEL);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.selectColumns = JSONObject.parseArray(configMap.get(SELECT_COLUMNS).getParamValue(), String.class);
        this.label = configMap.get(LABEL).getParamValue();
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
        map.put(SELECT_COLUMNS, this.selectColumns);
        map.put(LABEL, this.label);
        return map;
    }
}


