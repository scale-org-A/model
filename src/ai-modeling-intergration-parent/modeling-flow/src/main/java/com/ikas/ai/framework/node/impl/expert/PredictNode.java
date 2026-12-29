package com.ikas.ai.framework.node.impl.expert;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;
import org.apache.commons.compress.utils.Lists;

import java.util.List;
import java.util.Map;

/**
 * @Description: 条件判断节点
 * @Author: qi.yilai
 * @Date: 2023/7/5 19:58
 * @Version: 1.0.0
 **/
public class PredictNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String CONTEXT_URL = "/api/algorithm/data/condition_judge";

    private static final String EXPRESSIONS = "expressions";
    private static final String LOGICAL_OPERATOR = "logical_operator";
    private static final String LEAST_COUNT = "least_count";

    private JSONArray expressions;
    private String logicalOperator;
    private Integer leastCount;

    public PredictNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.PREDICT;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map map = Maps.newHashMap();
        map.put(1L, EXPRESSIONS);
        map.put(2L, LOGICAL_OPERATOR);
        map.put(3L, LEAST_COUNT);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.expressions = JSON.parseArray(configMap.get(EXPRESSIONS).getParamValue());
        this.logicalOperator = configMap.get(LOGICAL_OPERATOR).getParamValue();
        this.leastCount = Integer.parseInt(configMap.get(LEAST_COUNT).getParamValue());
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
        params.put(EXPRESSIONS, this.expressions);
        params.put(LOGICAL_OPERATOR, this.logicalOperator);
        params.put(LEAST_COUNT, this.leastCount);
        return params;
    }
}
