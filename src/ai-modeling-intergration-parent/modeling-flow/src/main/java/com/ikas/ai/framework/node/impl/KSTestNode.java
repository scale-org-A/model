package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.Converter;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.HashMap;
import java.util.Map;

public class KSTestNode extends AbstractAlgorithmNode<JSONObject,JSONObject>{

    private final static String CONTEXT_URL = "";

    private final static String SELECT_COLS = "select_cols";
    private final static String MODE = "mode";

    private JSONArray selectCols;
    private String mode;

    public KSTestNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow,Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    /**
     * 节点类型
     *
     * @return
     */
    @Override
    public NodeType type() {
        return NodeType.KS_TEST;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        HashMap<Long, String> map = Maps.newHashMap();
        map.put(1l,SELECT_COLS);
        map.put(2l,MODE);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.selectCols = JSONArray.parseArray(configMap.get(SELECT_COLS).getParamValue());
        this.mode = configMap.get(MODE).getParamValue();
    }

    @Override
    public void doFinish(JSONObject result) {

    }

    @Override
    public String contextUrl() {
        return this.CONTEXT_URL;
    }

    @Override
    public Map<String, Object> params() {
        HashMap<String, Object> map = Maps.newHashMap();
        map.put(SELECT_COLS,this.selectCols);
        map.put(MODE,this.mode);
        return map;
    }
}
