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
 * @Description: 同步输出
 * @Author: qi.yilai
 * @Date: 2023/2/13 14:51
 * @Version: 1.0.0
 **/
public class SyncOutput extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/sync/output";

    private static final String DATA = "data";
    private static final String IS_FORMAT = "is_format";

    private String data;
    private Boolean isFormat;

    public SyncOutput(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.SYNC_OUTPUT;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, DATA);
        map.put(2l, IS_FORMAT);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.data = configMap.get(DATA).getParamValue();
        this.isFormat = Boolean.valueOf(configMap.get(IS_FORMAT).getParamValue());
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
        params.put(IS_FORMAT, this.isFormat);
        return params;
    }
}
