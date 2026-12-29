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
import java.util.List;
import java.util.Map;

/**
 * @Description: 表格透视
 * @Author: qi.yilai
 * @Date: 2022年9月7日15:44:36
 * @Version: 1.0.0
 **/
public class TablePivotNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/data/pivot";

    private static final String INDEX = "index";
    private static final String COLUMNS = "columns";
    private static final String VALUES = "values";

    private List<String> index;
    private String columns;
    private List<String> values;


    public TablePivotNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.TABLE_PIVOT;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, INDEX);
        map.put(2L, COLUMNS);
        map.put(3L, VALUES);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.index = Arrays.asList(StringUtils.split(configMap.get(INDEX).getParamValue(), ","));
        this.columns = configMap.get(COLUMNS).getParamValue();
        this.values = Arrays.asList(StringUtils.split(configMap.get(VALUES).getParamValue(), ","));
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
        params.put(INDEX, this.index);
        params.put(COLUMNS, this.columns);
        params.put(VALUES, this.values);
        return params;
    }
}
