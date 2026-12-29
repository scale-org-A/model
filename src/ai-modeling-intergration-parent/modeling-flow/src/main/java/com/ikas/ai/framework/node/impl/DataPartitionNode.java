package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import org.apache.commons.lang3.StringUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Description: 数据分割
 * @Author: qi.yilai
 * @Date: 2022/8/19 10:57
 * @Version: 1.0.0
 **/
public class DataPartitionNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    protected static final String TRAIN_DATA_FRAME_NAME = "train_data_frame_name";
    protected static final String TEST_DATA_FRAME_NAME = "test_data_frame_name";

    private static final String CONTEXT_URL = "/api/algorithm/data/split";

    private static final String SPLIT_RATIO = "split_ratio";
    private static final String SEED = "seed";

    private static final String TRAIN_TABLE_NAME = "train_table_name";
    private static final String TEST_TABLE_NAME = "test_table_name";

    private Float splitRatio;  //分割比例
    private int seed;  //随机数

    public DataPartitionNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }


    @Override
    public NodeType type() {
        return NodeType.DATA_PARTITION;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, SPLIT_RATIO);
        map.put(2L, SEED);
        return map;
    }

    @Override
    public void doReady() {
        // NO-OP
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.splitRatio = Float.valueOf(configMap.get(SPLIT_RATIO).getParamValue());
        this.seed = Integer.parseInt(configMap.get(SEED).getParamValue());
    }

    @Override
    public Collection<String> resultCollections() {
        List<String> collections = Lists.newArrayList();
        if (Objects.isNull(result)) {
            return collections;
        }
        String trainTable = result.getString(TRAIN_TABLE_NAME);
        String testTable = result.getString(TEST_TABLE_NAME);
        if (StringUtils.isNotEmpty(trainTable)) {
            collections.add(trainTable);
        }
        if (StringUtils.isNotEmpty(testTable)) {
            collections.add(testTable);
        }
        return collections;
    }

    @Override
    public void doFinish(JSONObject result) {
        // NO-OP
    }

    @Override
    public void handlerOutFlowDirection(FlowDirection outFlowDirection, JSONObject jsonObject) {

        if (!outFlowDirection.equals(FlowDirection.TRAIN) && !outFlowDirection.equals(FlowDirection.TEST)) {
            return;
        }

        String tableName;
        String dataFrameName;

        if (outFlowDirection.equals(FlowDirection.TRAIN)) {
            tableName = jsonObject.getString(TRAIN_TABLE_NAME);
            dataFrameName = jsonObject.getString(TRAIN_DATA_FRAME_NAME);
        } else {
            tableName = jsonObject.getString(TEST_TABLE_NAME);
            dataFrameName = jsonObject.getString(TEST_DATA_FRAME_NAME);
        }
        jsonObject.remove(TRAIN_TABLE_NAME);
        jsonObject.remove(TRAIN_DATA_FRAME_NAME);
        jsonObject.remove(TEST_TABLE_NAME);
        jsonObject.remove(TEST_DATA_FRAME_NAME);

        jsonObject.put(TABLE_NAME, tableName);
        jsonObject.put(DATA_FRAME_NAME, dataFrameName);
    }

    @Override
    public String contextUrl() {
        return CONTEXT_URL;
    }

    @Override
    public Map<String, Object> params() {
        Map<String, Object> params = Maps.newHashMap();
        params.put(SPLIT_RATIO, this.splitRatio);
        params.put(SEED, this.seed);
        return params;
    }
}
