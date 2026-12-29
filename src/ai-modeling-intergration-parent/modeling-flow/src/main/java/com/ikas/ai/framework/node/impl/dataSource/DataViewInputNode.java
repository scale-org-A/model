package com.ikas.ai.framework.node.impl.dataSource;

import com.alibaba.fastjson.JSON;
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
 * @Description: 动态数据输入(实现逻辑和数据库输入一样，只是前端交互不一样)
 * @Author: qi.yilai
 * @Date: 2023/9/7 14:59
 * @Version: 1.0.0
 **/
public class DataViewInputNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/data/data_view_input";
    private static final String TYPE = "type";
    private static final String CONFIG = "config";
    private static final String SQL_STATEMENT = "sql_statement";
    private static final String DATA_BASE = "data_base";
    private static final String DATA_VIEW_ID = "data_view_id";

    private String type;
    private JSONObject config;
    private String sqlStatement;
    private String dataBase;
    private Long dataViewId;

    public DataViewInputNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1l, TYPE);
        map.put(2l, CONFIG);
        map.put(3l, SQL_STATEMENT);
        map.put(4l, DATA_BASE);
        map.put(5l, DATA_VIEW_ID);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.type = configMap.get(TYPE).getParamValue();
        this.config = JSON.parseObject(Base64Util.decodeString(configMap.get(CONFIG).getParamValue()));
        this.sqlStatement = Base64Util.decodeString(configMap.get(SQL_STATEMENT).getParamValue());
        this.dataBase = configMap.get(DATA_BASE).getParamValue();
        this.dataViewId = Long.parseLong(configMap.get(DATA_VIEW_ID).getParamValue());
    }

    @Override
    public void doFinish(JSONObject result) {

    }

    @Override
    public NodeType type() {
        return NodeType.DATA_VIEW_INPUT;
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
        map.put(SQL_STATEMENT, this.sqlStatement);
        map.put(DATA_BASE, this.dataBase);
        map.put(DATA_VIEW_ID, this.dataViewId);
        return map;
    }
}
