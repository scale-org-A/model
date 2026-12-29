package com.ikas.ai.framework.node.impl.smartWarn;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;

import java.util.Map;

/**
 * @author: xu.yi
 * @create time: 2024/3/5
 * @Description: 多选预警
 */
public class MultipleSelectionWarningNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/warn/vbm_smn_predict";
    private static final String N = "n";
    private static final String RULE = "rule";

    private Integer n;
    private Integer rule;

    public MultipleSelectionWarningNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.MULTIPLE_SELECTION_WARNING;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, N);
        map.put(2L, RULE);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.n = Integer.valueOf(configMap.get(N).getParamValue());
        this.rule = Integer.valueOf(configMap.get(RULE).getParamValue());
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
        Map<String, Object>  map = Maps.newHashMap();
        map.put(N, this.n);
        map.put(RULE, this.rule);
        return map;
    }
}