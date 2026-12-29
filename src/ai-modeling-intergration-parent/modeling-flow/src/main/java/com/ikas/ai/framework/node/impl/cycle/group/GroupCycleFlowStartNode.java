package com.ikas.ai.framework.node.impl.cycle.group;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;

import java.util.Map;

/**
 * @ClassName: GroupCycleFlowStartNode
 * @description: 分组循环开始节点
 * @author: qi.yilai
 * @create: 2025-02-10 11:29
 */
public class GroupCycleFlowStartNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String CONTEXT_URL = "/api/algorithm/loop/grouping/start";
    private static final String GROUP_BY = "group_by";

    private JSONArray groupBy;

    public GroupCycleFlowStartNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, GROUP_BY);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.groupBy = JSONArray.parseArray(configMap.get(GROUP_BY).getParamValue());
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
        params.put(GROUP_BY, this.groupBy);
        return params;
    }

    @Override
    public NodeType type() {
        return NodeType.GROUP_CYCLE_START;
    }

    @Override
    public void clear() {
        clearFroLoopStart();
    }
}