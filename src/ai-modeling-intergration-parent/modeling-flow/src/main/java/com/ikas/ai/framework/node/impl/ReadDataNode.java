package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.VoidConverter;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.enums.Cache;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * @Description: 静态读取数据算法
 * @Author: qi.yilai
 * @Date: 2022/8/11 14:17
 * @Version: 1.0.0
 **/
@Slf4j
public class ReadDataNode extends AbstractAlgorithmNode<Void, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/data/read";
    private static final String COLLECTION_NAME = "table_name";
    private static final String TYPE = "type";

     // clickhouse 表名称
    private String tableName;
    private Integer type;

    public ReadDataNode(String name, Long nodeId, Long nodeInstanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, nodeInstanceId, remoteHost, flow, new VoidConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.READ_DATA;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, COLLECTION_NAME);
        map.put(2L, TYPE);
        return map;
    }

    @Override
    public void doReady() {
        // NO-OP
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.tableName = configMap.get(COLLECTION_NAME).getParamValue();
        this.type = Integer.parseInt(configMap.get(TYPE).getParamValue());
    }

    @Override
    public void doFinish(JSONObject result) {
        // NO-OP
    }

    @Override
    public String contextUrl() {
        return CONTEXT_URL;
    }

    @Override
    public Map<String, Object> params() {
        Map<String, Object> params = Maps.newHashMap();
        params.put(COLLECTION_NAME, this.tableName);
        params.put(TYPE, this.type);
        return params;
    }

    @Override
    public void checkCache() {
        if (cache() != Cache.NOT_SUPPORTED.getCode()) {
            throw new UnsupportedOperationException("静态数据输入不支持缓存操作，请检查配置");
        }
    }
}
