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
 * @Description: 分组汇总
 * @Author: qi.yilai
 * @Date: 2023/2/13 15:12
 * @Version: 1.0.0
 **/
public class GroupCollectNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/data/group_by/agg";

    private static final String GROUP_COLS = "group_cols";
    private static final String COL_METHOD_DICT = "col_method_dict";

    private List<String> groupCols;
    private JSONObject colMethodDict;

    public GroupCollectNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.GROUP_COLLECT;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map map = Maps.newHashMap();
        map.put(1L, GROUP_COLS);
        map.put(2L, COL_METHOD_DICT);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.groupCols = Arrays.asList(StringUtils.split(configMap.get(GROUP_COLS).getParamValue(), ","));
        this.colMethodDict = JSONObject.parseObject(configMap.get(COL_METHOD_DICT).getParamValue());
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
        params.put(GROUP_COLS, this.groupCols);
        params.put(COL_METHOD_DICT, this.colMethodDict);
        return params;
    }
}
