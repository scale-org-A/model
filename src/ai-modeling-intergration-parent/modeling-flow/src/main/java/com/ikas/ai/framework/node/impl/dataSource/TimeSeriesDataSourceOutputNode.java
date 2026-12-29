package com.ikas.ai.framework.node.impl.dataSource;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.common.utils.Base64Util;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;

import java.util.Map;

/**
 * @Description: 时序数据库输出
 * @Author: qi.yilai
 * @Date: 2024/5/23 13:54
 * @Version: 1.0.0
 **/
public class TimeSeriesDataSourceOutputNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/data/time_series_datasource_out";

    private static final String TYPE = "type";
    private static final String CONFIG = "config";
    private static final String SUPER_TABLE = "super_table";
    private static final String DF_TIME_COLUMN = "df_time_column";
    private static final String SUPER_TABLE_TIME_COLUMN = "super_table_time_column";
    private static final String SUB_TABLE_NAME_MAPPING = "sub_table_name_mapping";
    private static final String SUPER_TABLE_VALUE_COLUMN = "super_table_value_column";
    private static final String TAG_NAME = "tag_name";
    private static final String OUTPUT_TYPE = "output_type";

    private String type;
    private JSONObject config;
    private String superTable;
    private String dfTimeColumn;
    private String superTableTimeColumn;
    private JSONArray subTableNameMapping;
    private String superTableValueColumn;
    private String tagName;
    private String outputType;

    public TimeSeriesDataSourceOutputNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.TIME_SERIES_DATA_SOURCE_OUT;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1l, TYPE);
        map.put(2l, CONFIG);
        map.put(3l, SUPER_TABLE);
        map.put(4l, DF_TIME_COLUMN);
        map.put(5l, SUPER_TABLE_TIME_COLUMN);
        map.put(6l, SUB_TABLE_NAME_MAPPING);
        map.put(7l, SUPER_TABLE_VALUE_COLUMN);
        map.put(8l, TAG_NAME);
        map.put(9l, OUTPUT_TYPE);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.type = configMap.get(TYPE).getParamValue();
        this.config = JSONObject.parseObject(Base64Util.decodeString(configMap.get(CONFIG).getParamValue()));
        this.superTable = configMap.get(SUPER_TABLE).getParamValue();
        this.dfTimeColumn = configMap.get(DF_TIME_COLUMN).getParamValue();
        this.superTableTimeColumn = configMap.get(SUPER_TABLE_TIME_COLUMN).getParamValue();
        this.subTableNameMapping = JSON.parseArray(configMap.get(SUB_TABLE_NAME_MAPPING).getParamValue());
        this.superTableValueColumn = configMap.get(SUPER_TABLE_VALUE_COLUMN).getParamValue();
        this.tagName = configMap.get(TAG_NAME).getParamValue();
        this.outputType = configMap.get(OUTPUT_TYPE).getParamValue();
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
        map.put(TYPE, this.type);
        map.put(CONFIG, this.config);
        map.put(SUPER_TABLE, this.superTable);
        map.put(DF_TIME_COLUMN, this.dfTimeColumn);
        map.put(SUPER_TABLE_TIME_COLUMN, this.superTableTimeColumn);
        map.put(SUB_TABLE_NAME_MAPPING, this.subTableNameMapping);
        map.put(SUPER_TABLE_VALUE_COLUMN, this.superTableValueColumn);
        map.put(TAG_NAME, this.tagName);
        map.put(OUTPUT_TYPE, this.outputType);
        return map;
    }
}
