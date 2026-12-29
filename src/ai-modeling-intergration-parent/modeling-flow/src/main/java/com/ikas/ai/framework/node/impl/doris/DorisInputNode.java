package com.ikas.ai.framework.node.impl.doris;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;

import java.util.Map;

/**
 * @Description: Doris输入组件
 * @Author: qi.yilai
 * @Date: 2023/2/10 11:28
 * @Version: 1.0.0
 **/
public class DorisInputNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/doris/input";

    private static final String DORIS_IP = "doris_ip";
    private static final String HTTP_PORT = "http_port";
    private static final String QUERY_PORT = "query_port";
    private static final String USER_NAME = "user_name";
    private static final String PASSWORD = "password";
    private static final String DATABASE_NAME = "database_name";
    private static final String SQL_STATEMENT = "sql_statement";
    private static final String COLUMN_TYPES = "column_types";
    private static final String IS_FORMAT = "is_format";

    private String dorisIp;
    private Integer httpPort;
    private Integer queryPort;
    private String userName;
    private String password;
    private String databaseName;
    private String sqlStatement;
    private String columnTypes;
    private Boolean isFormat;

    public DorisInputNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.DORIS_INPUT;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, DORIS_IP);
        map.put(2L, HTTP_PORT);
        map.put(3L, QUERY_PORT);
        map.put(4L, USER_NAME);
        map.put(5L, PASSWORD);
        map.put(6L, DATABASE_NAME);
        map.put(7L, SQL_STATEMENT);
        map.put(8l, COLUMN_TYPES);
        map.put(9l, IS_FORMAT);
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
        this.sqlStatement = configMap.get(SQL_STATEMENT).getParamValue();
        this.columnTypes = configMap.get(COLUMN_TYPES).getParamValue();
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
        params.put(DORIS_IP, this.dorisIp);
        params.put(HTTP_PORT, this.httpPort);
        params.put(QUERY_PORT, this.queryPort);
        params.put(USER_NAME, this.userName);
        params.put(PASSWORD, this.password);
        params.put(DATABASE_NAME, this.databaseName);
        params.put(SQL_STATEMENT, this.sqlStatement);
        params.put(COLUMN_TYPES, this.columnTypes);
        params.put(IS_FORMAT, this.isFormat);
        return params;
    }
}
