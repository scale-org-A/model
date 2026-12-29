package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import org.apache.commons.lang3.StringUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @Description: 回归预测节点
 * @Author: qi.yilai
 * @Date: 2022/8/19 10:35
 * @Version: 1.0.0
 **/
public class PredictorAndScorerNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String CONTEXT_URL = "/api/algorithm/model/predict_regress";
    private static final String SCORE_TABLE_NAME = "score_table_name";

    public PredictorAndScorerNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.PREDICTOR_AND_SCORER;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map map = Maps.newHashMap();
        return map;
    }

    @Override
    public void doReady() {
        //N-OP
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        //N-OP
    }

    @Override
    public void doFinish(JSONObject result) {
        //NO-OP
    }

    @Override
    public String contextUrl() {
        return CONTEXT_URL;
    }

    @Override
    public Map<String, Object> params() {
        Map<String, Object> params = Maps.newHashMap();
        return params;
    }

    @Override
    public Collection<String> resultCollections() {
        List<String> collections = Lists.newArrayList();
        String tableName = result.getString(TABLE_NAME);
        String scoreTable = result.getString(SCORE_TABLE_NAME);
        if (StringUtils.isNotEmpty(tableName)) {
            collections.add(tableName);
        }
        if (StringUtils.isNotEmpty(scoreTable)) {
            collections.add(scoreTable);
        }
        return collections;
    }
}
