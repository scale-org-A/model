package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @Description: 时间重采样
 * @Author: qi.yilai
 * @Date: 2022年9月7日15:44:36
 * @Version: 1.0.0
 **/
public class TimeResampleNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/data/resample";
    private static final String TIME_VALUE = "time_value";
    private static final String UNIT = "unit";
    private static final String AGG_METHOD = "agg_method";
    private static final String FILL_METHOD = "fill_method";
    private static final String RESAMPLE_COLUMN = "resample_column";
    private static final String SELECT_COLUMNS = "select_columns";

    private Integer timeValue;
    private String unit;
    private String aggMethod;
    private String fillMethod;
    private String resampleColumn;
    private List<String> selectColumns;

    public TimeResampleNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.TIME_RESAMPLE;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, TIME_VALUE);
        map.put(2L, UNIT);
        map.put(3L, AGG_METHOD);
        map.put(4L, FILL_METHOD);
        map.put(5L, RESAMPLE_COLUMN);
        map.put(6L, SELECT_COLUMNS);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.timeValue = Integer.parseInt(configMap.get(TIME_VALUE).getParamValue());
        this.unit = configMap.get(UNIT).getParamValue();
        this.aggMethod = configMap.get(AGG_METHOD).getParamValue();
        this.fillMethod = configMap.get(FILL_METHOD).getParamValue();
        this.resampleColumn = configMap.get(RESAMPLE_COLUMN).getParamValue();
        this.selectColumns = Arrays.asList(StringUtils.split(configMap.get(SELECT_COLUMNS).getParamValue(), ","));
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
        params.put(TIME_VALUE, this.timeValue);
        params.put(UNIT, this.unit);
        params.put(AGG_METHOD, this.aggMethod);
        params.put(FILL_METHOD, this.fillMethod);
        params.put(RESAMPLE_COLUMN, this.resampleColumn);
        params.put(SELECT_COLUMNS, this.selectColumns);
        return params;
    }
}
