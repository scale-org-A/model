package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.HashMap;
import java.util.Map;

/**
 * @Description: 分布式pmml算法
 * @Author: qi.yilai
 * @Date: 2023/8/16 17:37
 * @Version: 1.0.0
 **/
public class DistributePmmlNode extends AbstractAlgorithmNode<JSONObject, JSONObject>{

    public DistributePmmlNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.DISTRIBUTE_PMML;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        HashMap<Long,String> map = Maps.newHashMap();
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {

    }

    @Override
    public void doFinish(JSONObject result) {

    }

    @Override
    public String contextUrl() {
        return null;
    }

    @Override
    public Map<String, Object> params() {
        HashMap<String, Object> map = Maps.newHashMap();
        return map;
    }
}
