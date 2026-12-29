package com.ikas.ai.framework.node.impl.smartWarn;

import com.alibaba.fastjson.JSON;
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

/**
 * @author: xu.yi
 * @create time: 2024/3/4
 * @Description: 实际值预警
 */
public class ActualValueAlertNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String LEFT_TABLE_NAME = "left_table_name";
    private static final String RIGHT_TABLE_NAME = "right_table_name";

    private static final String LEFT_DATA_FRAME_NAME = "left_data_frame_name";
    private static final String RIGHT_DATA_FRAME_NAME = "right_data_frame_name";
    private static final String CONTEXT_URL = "/api/algorithm/warn/vbm_warn";

    private static final String IN_TAGS = "in_tags";
    private static final String CURVE_TYPE = "curve_type";

    private List<String> inTags;
    private String curveType;

    public ActualValueAlertNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.ACTUAL_VALUE_ALERT;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, IN_TAGS);
        map.put(2L, CURVE_TYPE);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.inTags = JSON.parseArray(configMap.get(IN_TAGS).getParamValue()).toJavaList(String.class);
        this.curveType = configMap.get(CURVE_TYPE).getParamValue();
    }

    @Override
    public void doFinish(JSONObject result) {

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
    public String contextUrl() {
        return CONTEXT_URL;
    }

    @Override
    public Map<String, Object> params() {
        Map<String, Object> map = Maps.newHashMap();
        map.put(IN_TAGS, this.inTags);
        map.put(CURVE_TYPE, this.curveType);
        return map;
    }
}