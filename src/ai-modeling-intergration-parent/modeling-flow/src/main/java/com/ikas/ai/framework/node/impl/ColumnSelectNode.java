package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.route.AbstractRouteAlgorithmNode;

import java.util.Map;

/**
 * @author: xu.yi
 * @create time: 2024/3/14
 * @Description: 列选择
 */
public class ColumnSelectNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/data/column_select";

    private static final String SELECT_COLUMNS = "select_columns";
    private static final String MODE = "mode";

    private JSONArray selectColumns;
    private Integer mode;

    public ColumnSelectNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.COLUMN_SELECT;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, SELECT_COLUMNS);
        map.put(2L, MODE);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.selectColumns = JSON.parseArray(configMap.get(SELECT_COLUMNS).getParamValue());
        this.mode = Integer.parseInt(configMap.get(MODE).getParamValue());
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
        map.put(MODE, this.mode);
        return map;
    }
}