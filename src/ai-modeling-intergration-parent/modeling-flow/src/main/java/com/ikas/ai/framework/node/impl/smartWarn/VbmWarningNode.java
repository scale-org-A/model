package com.ikas.ai.framework.node.impl.smartWarn;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.Converter;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;

import java.util.Map;

/**
 * @Description: vbm告警
 * @Author: qi.yilai
 * @Date: 2023/11/16 14:01
 * @Version: 1.0.0
 **/
public class VbmWarningNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/warn/vbm_warn";
    private static final String CURVE_TYPE = "curve_type";
    private static final String INPUT_VARIABLES = "input_variables";
    private static final String LOWER_THRESHOLD = "lower_threshold";
    private static final String UPPER_THRESHOLD = "upper_threshold";

    private static final String LEFT_TABLE_NAME = "left_table_name";
    private static final String RIGHT_TABLE_NAME = "right_table_name";

    private static final String LEFT_DATA_FRAME_NAME = "left_data_frame_name";
    private static final String RIGHT_DATA_FRAME_NAME = "right_data_frame_name";

    private String curveType;
    private String inputVariables;
    private Double lowerThreshold;
    private Double upperThreshold;

    public VbmWarningNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.VBM_WARNING;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1l, CURVE_TYPE);
        map.put(2l, INPUT_VARIABLES);
        map.put(3l, LOWER_THRESHOLD);
        map.put(4l, UPPER_THRESHOLD);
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
        this.curveType = configMap.get(CURVE_TYPE).getParamValue();
        this.inputVariables = configMap.get(INPUT_VARIABLES).getParamValue();
        this.lowerThreshold = Double.parseDouble(configMap.get(LOWER_THRESHOLD).getParamValue());
        this.upperThreshold = Double.parseDouble(configMap.get(UPPER_THRESHOLD).getParamValue());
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
        paramMap.put(CURVE_TYPE, this.curveType);
        paramMap.put(INPUT_VARIABLES, this.inputVariables);
        paramMap.put(LOWER_THRESHOLD, this.lowerThreshold);
        paramMap.put(UPPER_THRESHOLD, this.upperThreshold);
        return paramMap;
    }
}
