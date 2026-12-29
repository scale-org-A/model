package com.ikas.ai.framework.node.impl.sync;


import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;

import java.util.Map;

/**
 * @Description: 同步输入
 * @Author: qi.yilai
 * @Date: 2023/2/13 14:51
 * @Version: 1.0.0
 **/
public class SyncInput extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/sync/input";

    private static final String DATA = "data";
    private String data;

    public SyncInput(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.SYNC_INPUT;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, DATA);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.data = configMap.get(DATA).getParamValue();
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
        params.put(DATA, this.data);
        return params;
    }
}
