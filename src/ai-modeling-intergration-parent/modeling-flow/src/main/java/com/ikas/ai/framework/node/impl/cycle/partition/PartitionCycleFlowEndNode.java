package com.ikas.ai.framework.node.impl.cycle.partition;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;

import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName: PartitionCycleFlowEndNode
 * @description: 分块循环结束节点
 * @author: qi.yilai
 * @create: 2025-02-10 11:29
 */
public class PartitionCycleFlowEndNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String CONTEXT_URL = "/api/algorithm/loop/blocking/end";
    private static final String ADD_LOOP_COLUMN = "add_loop_column";
    private static final String SUMMARY_STRATEGY = "summary_strategy";

    private Integer addLoopColumn;
    private String summaryStrategy;

    public PartitionCycleFlowEndNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> nodeConfigs = new HashMap<>();
        nodeConfigs.put(1l, ADD_LOOP_COLUMN);
        nodeConfigs.put(2l, SUMMARY_STRATEGY);
        return nodeConfigs;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.addLoopColumn = Integer.parseInt(configMap.get(ADD_LOOP_COLUMN).getParamValue());
        this.summaryStrategy = configMap.get(SUMMARY_STRATEGY).getParamValue();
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
        Map<String, Object> maps = Maps.newHashMap();
        maps.put(ADD_LOOP_COLUMN, this.addLoopColumn);
        maps.put(SUMMARY_STRATEGY, this.summaryStrategy);
        return maps;
    }

    @Override
    public NodeType type() {
        return NodeType.PARTITION_CYCLE_END;
    }
}