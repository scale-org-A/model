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
 * @Description: 数据库输出
 * @Author: qi.yilai
 * @Date: 2023/9/7 14:59
 * @Version: 1.0.0
 **/
public class DataSourceOutputNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/data/data_source_output";
    private static final String TYPE = "type";
    private static final String TABLE_NAME_TARGET = "table_name_target";
    private static final String INSERT_MODE = "insert_mode";
    private static final String COLUMN_INFO = "column_info";
    private static final String CONFIG = "config";
    private static final String DATA_BASE = "data_base";
    private static final String DATA_SOURCE_ID = "data_source_id";
    private static final String DATA_MODE = "data_mode";

    private String type;
    private String tableNameTarget;
    private String insertMode;
    private JSONArray columnInfo;
    private JSONObject config;
    private String dataBase;
    private Long datasourceId;
    private Integer dataMode;

    public DataSourceOutputNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.DATA_SOURCE_OUTPUT;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1l, TYPE);
        map.put(2l, TABLE_NAME_TARGET);
        map.put(3l, INSERT_MODE);
        map.put(4l, COLUMN_INFO);
        map.put(5l, CONFIG);
        map.put(6l, DATA_BASE);
        map.put(7l, DATA_SOURCE_ID);
        map.put(8l, DATA_MODE);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.type = configMap.get(TYPE).getParamValue();
        this.tableNameTarget = configMap.get(TABLE_NAME_TARGET).getParamValue();
        this.insertMode = configMap.get(INSERT_MODE).getParamValue();
        this.columnInfo = JSON.parseArray(configMap.get(COLUMN_INFO).getParamValue());
        this.config = JSON.parseObject(Base64Util.decodeString(configMap.get(CONFIG).getParamValue()));
        this.dataBase = configMap.get(DATA_BASE).getParamValue();
        this.datasourceId = Long.parseLong(configMap.get(DATA_SOURCE_ID).getParamValue());
        this.dataMode = Integer.parseInt(configMap.get(DATA_MODE).getParamValue());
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
        map.put(TABLE_NAME_TARGET, this.tableNameTarget);
        map.put(INSERT_MODE, this.insertMode);
        map.put(COLUMN_INFO, this.columnInfo);
        map.put(CONFIG, this.config);
        map.put(DATA_BASE, this.dataBase);
        map.put(DATA_SOURCE_ID, this.datasourceId);
        map.put(DATA_MODE, this.dataMode);
        return map;
    }
}
