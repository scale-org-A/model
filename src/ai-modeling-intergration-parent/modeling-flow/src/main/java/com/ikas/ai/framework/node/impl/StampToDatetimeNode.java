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
 * @Description: 时间戳 (int64) 转日期时间类型组件
 * @Author: qi.yilai
 * @Date: 2022/11/14 14:47
 * @Version: 1.0.0
 **/
public class StampToDatetimeNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/data/format/stamp_to_datetime";

    private static final String SELECT_COLUMNS = "select_columns";
    private static final String POST_PROCESS = "post_process";
    private static final String SUFFIX = "suffix";
    private static final String LOCALE = "locale";
    private static final String UNIT = "unit";

    private List<String> selectColumns;
    private String postProcess;
    private String suffix;
    private String locale;
    private String unit;

    public StampToDatetimeNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.STAMP_TO_DATETIME;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, SELECT_COLUMNS);
        map.put(2L, POST_PROCESS);
        map.put(3L, SUFFIX);
        map.put(4L, LOCALE);
        map.put(5L, UNIT);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.selectColumns = Arrays.asList(StringUtils.split(configMap.get(SELECT_COLUMNS).getParamValue(), ","));
        this.postProcess = configMap.get(POST_PROCESS).getParamValue();
        this.suffix = configMap.get(SUFFIX).getParamValue();
        this.locale = configMap.get(LOCALE).getParamValue();
        this.unit = configMap.get(UNIT).getParamValue();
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
        params.put(SELECT_COLUMNS, this.selectColumns);
        params.put(POST_PROCESS, this.postProcess);
        params.put(SUFFIX, this.suffix);
        params.put(LOCALE, this.locale);
        params.put(UNIT, this.unit);
        return params;
    }
}
