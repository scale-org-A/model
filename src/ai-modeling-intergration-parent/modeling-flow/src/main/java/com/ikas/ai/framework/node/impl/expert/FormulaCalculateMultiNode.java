package com.ikas.ai.framework.node.impl.expert;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;

import java.util.List;
import java.util.Map;

/**
 * @Description: 多行公式计算
 *
 * @Author: qi.yilai
 * @Date: 2023/7/5 19:40
 * @Version: 1.0.0
 **/
public class FormulaCalculateMultiNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/data/batch_line_formula";

    private static final String EXPRESSIONS = "expressions";
    private static final String FLAG = "flag";
    private static final String MERGE_OUTPUT = "merge_output";

    private List<String> expressions;
    private String flag;
    private Boolean mergeOutput;

    public FormulaCalculateMultiNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.FORMULA_CALCULATE_MULTI;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1l, EXPRESSIONS);
        map.put(2l, FLAG);
        map.put(3l, MERGE_OUTPUT);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        expressions = JSON.parseArray(configMap.get(EXPRESSIONS).getParamValue(), String.class);
        flag = configMap.get(FLAG).getParamValue();
        mergeOutput = Boolean.valueOf(configMap.get(MERGE_OUTPUT).getParamValue());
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
        map.put(EXPRESSIONS, this.expressions);
        map.put(FLAG, this.flag);
        map.put(MERGE_OUTPUT, this.mergeOutput);
        return map;
    }
}
