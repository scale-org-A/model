package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.HashMap;
import java.util.Map;

public class TTestNode extends AbstractAlgorithmNode<JSONObject,JSONObject>{

    private final static String CONTEXT_URL = "";

    private final static String ALPHA = "alpha";
    private final static String TEST_TYPE = "test_type";
    private final static String SELECT_COLUMN = "select_column";
    private final static String POPMEAN = "popmean";
    private final static String ALTERNATIVE = "alternative";
    private final static String EQUAL_VAR = "equal_var";
    private final static String NAN_POLICY = "nan_policy";

    private Float alpha;
    private String testType;
    private JSONArray selectColumn;
    private JSONArray popmean;
    private String alternative;
    private Boolean equalVar;
    private String nanPolicy;


    public TTestNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    /**
     * 节点类型
     *
     * @return
     */
    @Override
    public NodeType type() {
        return NodeType.T_TEST;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        HashMap<Long, String> map = Maps.newHashMap();
        map.put(1l,ALPHA);
        map.put(2l,TEST_TYPE);
        map.put(3l,SELECT_COLUMN);
        map.put(4l,POPMEAN);
        map.put(5l,ALTERNATIVE);
        map.put(6l,EQUAL_VAR);
        map.put(7l,NAN_POLICY);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.alpha = Float.valueOf(configMap.get(ALPHA).getParamValue());
        this.testType = configMap.get(TEST_TYPE).getParamValue();
        this.selectColumn = JSONArray.parseArray(configMap.get(SELECT_COLUMN).getParamValue());
        this.popmean = JSONArray.parseArray(configMap.get(POPMEAN).getParamValue());
        this.alternative = configMap.get(ALTERNATIVE).getParamValue();
        this.equalVar = Boolean.valueOf(configMap.get(EQUAL_VAR).getParamValue());
        this.nanPolicy = configMap.get(NAN_POLICY).getParamValue();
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
        map.put(ALPHA,this.alpha);
        map.put(TEST_TYPE,this.testType);
        map.put(SELECT_COLUMN,this.selectColumn);
        map.put(POPMEAN,this.popmean);
        map.put(ALTERNATIVE,this.alternative);
        map.put(EQUAL_VAR,this.equalVar);
        map.put(NAN_POLICY,this.nanPolicy);
        return map;
    }
}
