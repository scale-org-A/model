package com.ikas.ai.framework.node.impl.doris;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;

import java.util.List;
import java.util.Map;

/**
 * @Description: Doris输入组件
 * @Author: qi.yilai
 * @Date: 2023/2/10 11:28
 * @Version: 1.0.0
 **/
public class DorisOutputNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/doris/output";

    private static final String DORIS_IP = "doris_ip";
    private static final String HTTP_PORT = "http_port";
    private static final String QUERY_PORT = "query_port";
    private static final String USER_NAME = "user_name";
    private static final String PASSWORD = "password";
    private static final String DATABASE_NAME = "database_name";
    private static final String DORIS_TABLE = "doris_table";
    private static final String COLUMN_TYPES = "column_types";
    private static final String MODE = "mode";
    private static final String IS_FORMAT = "is_format";
    private static final String TABLE_TYPE = "table_type";
    private static final String KEY_COLUMN = "key_column";
    private static final String VALUE_COLUMN = "value_column";

    private String dorisIp;
    private Integer httpPort;
    private Integer queryPort;
    private String userName;
    private String password;
    private String databaseName;
    private String dorisTable;
    private String columnTypes;
    private String mode;
    private Boolean isFormat;
    private String tableType;
    private List<String> keyColumn;
    private Map<String,String> valueColumn;

    public DorisOutputNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.DORIS_OUTPUT;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, DORIS_IP);
        map.put(2l, HTTP_PORT);
        map.put(3L, QUERY_PORT);
        map.put(4L, USER_NAME);
        map.put(5L, PASSWORD);
        map.put(6L, DATABASE_NAME);
        map.put(7L, DORIS_TABLE);
        map.put(8l, COLUMN_TYPES);
        map.put(9l, MODE);
        map.put(10l, IS_FORMAT);
        map.put(11l, TABLE_TYPE);
        map.put(12l, KEY_COLUMN);
        map.put(13l, VALUE_COLUMN);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.dorisIp = configMap.get(DORIS_IP).getParamValue();
        this.httpPort = Integer.parseInt(configMap.get(HTTP_PORT).getParamValue());
        this.queryPort = Integer.parseInt(configMap.get(QUERY_PORT).getParamValue());
        this.userName = configMap.get(USER_NAME).getParamValue();
        this.password = configMap.get(PASSWORD).getParamValue();
        this.databaseName = configMap.get(DATABASE_NAME).getParamValue();
        this.dorisTable = configMap.get(DORIS_TABLE).getParamValue();
        this.columnTypes = configMap.get(COLUMN_TYPES).getParamValue();
        this.mode = configMap.get(MODE).getParamValue();
        this.isFormat = Boolean.valueOf(configMap.get(IS_FORMAT).getParamValue());
        this.tableType = configMap.get(TABLE_TYPE).getParamValue();
        this.keyColumn = JSONObject.parseArray(configMap.get(KEY_COLUMN).getParamValue(),String.class);
        this.valueColumn = JSONObject.parseObject(configMap.get(VALUE_COLUMN).getParamValue(),Map.class);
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
        params.put(DORIS_IP, this.dorisIp);
        params.put(HTTP_PORT, this.httpPort);
        params.put(QUERY_PORT, this.queryPort);
        params.put(USER_NAME, this.userName);
        params.put(PASSWORD, this.password);
        params.put(DATABASE_NAME, this.databaseName);
        params.put(DORIS_TABLE, this.dorisTable);
        params.put(COLUMN_TYPES, this.columnTypes);
        params.put(MODE, this.mode);
        params.put(IS_FORMAT, this.isFormat);
        params.put(TABLE_TYPE, this.tableType);
        params.put(KEY_COLUMN, this.keyColumn);
        params.put(VALUE_COLUMN, this.valueColumn);
        return params;
    }
}
