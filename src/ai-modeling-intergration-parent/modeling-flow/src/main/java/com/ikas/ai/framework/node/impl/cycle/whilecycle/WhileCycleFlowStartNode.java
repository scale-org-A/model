package com.ikas.ai.framework.node.impl.cycle.whilecycle;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;
import com.ikas.ai.framework.node.impl.route.AbstractRouteAlgorithmNode;

import java.util.Map;

/**
 * @ClassName: WhileCycleFlowStartNode
 * @description: while循环开始节点
 * @author: qi.yilai
 * @create: 2025-02-10 11:29
 */
public class WhileCycleFlowStartNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String CONTEXT_URL = "/api/algorithm/loop/condition/start";
    private static final String LOGICAL_OPERATOR = "logical_operator";
    private static final String EXPRESSIONS = "expressions";

    private String logicalOperator;
    private JSONArray expressions;

    public WhileCycleFlowStartNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, LOGICAL_OPERATOR);
        map.put(2l, EXPRESSIONS);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.logicalOperator = configMap.get(LOGICAL_OPERATOR).getParamValue();
        this.expressions = JSONArray.parseArray(configMap.get(EXPRESSIONS).getParamValue());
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
        params.put(LOGICAL_OPERATOR, this.logicalOperator);
        params.put(EXPRESSIONS, this.expressions);
        return params;
    }

    @Override
    public NodeType type() {
        return NodeType.FOR_CYCLE_START;
    }

    @Override
    public void clear() {
        clearFroLoopStart();
    }
}