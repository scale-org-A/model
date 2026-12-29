package com.ikas.ai.framework.node.impl.cycle.partition;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;

import java.util.Map;

/**
 * @ClassName: PartitionCycleFlowStartNode
 * @description: 分块循环开始节点
 * @author: qi.yilai
 * @create: 2025-02-10 11:29
 */
public class PartitionCycleFlowStartNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String CONTEXT_URL = "/api/algorithm/loop/blocking/start";
    private static final String TYPE = "type";
    private static final String VALUE = "value";

    private Integer type;
    private Integer value;

    public PartitionCycleFlowStartNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, TYPE);
        map.put(2l, VALUE);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.type = Integer.parseInt(configMap.get(TYPE).getParamValue());
        this.value = Integer.parseInt(configMap.get(VALUE).getParamValue());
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
        params.put(TYPE, this.type);
        params.put(VALUE, this.value);
        return params;
    }

    @Override
    public NodeType type() {
        return NodeType.PARTITION_CYCLE_START;
    }

    @Override
    public void clear() {
        clearFroLoopStart();
    }
}