package com.ikas.ai.framework.node.impl.smartWarn;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: VBM预测
 *
 * @Author: qi.yilai
 * @Date: 2023/11/16 13:45
 * @Version: 1.0.0
 **/
public class VbmPredictNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String LEFT_TABLE_NAME = "left_table_name";
    private static final String RIGHT_TABLE_NAME = "right_table_name";

    private static final String LEFT_DATA_FRAME_NAME = "left_data_frame_name";
    private static final String RIGHT_DATA_FRAME_NAME = "right_data_frame_name";

    private static final String CONTEXT_URL = "/api/algorithm/warn/vbm_predict";
    private static final String DIST_METRIC = "dist_metric";
    private static final String IN_TAGS = "in_tags";

    private String distMetric;
    private List<String> inTags;

    public VbmPredictNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.VBM_PREDICT;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1l, DIST_METRIC);
        map.put(2l, IN_TAGS);
        return map;
    }

    /**
     *  输入有2个节点，
     *  1：一个节点作为数据合并的左表
     *  2：另一个表作为数据合并的右表
     *
     * @param inFlowDirection
     * @param jsonObject
     */
    @Override
    public void handlerInFlowDirection(FlowDirection inFlowDirection, JSONObject jsonObject) {
        String tableName = (String)jsonObject.remove(TABLE_NAME);
        String dataFrameName = (String)jsonObject.remove(DATA_FRAME_NAME);

        if (inFlowDirection.equals(FlowDirection.LEFT_TABLE_NAME) || inFlowDirection.equals(FlowDirection.RIGHT_TABLE_NAME)) {
            if (inFlowDirection.equals(FlowDirection.LEFT_TABLE_NAME)) {
                jsonObject.put(LEFT_TABLE_NAME, tableName);
                jsonObject.put(LEFT_DATA_FRAME_NAME, dataFrameName);
            } else {
                jsonObject.put(RIGHT_TABLE_NAME, tableName);
                jsonObject.put(RIGHT_DATA_FRAME_NAME, dataFrameName);
            }
        }
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.distMetric = configMap.get(DIST_METRIC).getParamValue();
        JSONArray jsonArray = JSON.parseArray(configMap.get(IN_TAGS).getParamValue());
        this.inTags = jsonArray.stream().filter(obj -> ((JSONObject)obj).getString("select").equals("true")).map(obj -> ((JSONObject)obj).getString("predictColumn")).collect(Collectors.toList());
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
        Map<String, Object> paramMap = Maps.newHashMap();
        paramMap.put(DIST_METRIC, this.distMetric);
        paramMap.put(IN_TAGS, this.inTags);
        return paramMap;
    }
}
