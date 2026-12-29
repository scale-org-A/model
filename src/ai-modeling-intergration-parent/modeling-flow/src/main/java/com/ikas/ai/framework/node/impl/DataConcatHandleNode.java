package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @Description: 数据拼接
 * @Author: hu.bowei
 * @Date: 2022-9-27 14:47:27
 * @Version: 1.0.0
 **/
@Slf4j
public class DataConcatHandleNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String LEFT_TABLE_NAME = "left_table_name";
    private static final String RIGHT_TABLE_NAME = "right_table_name";

    private static final String LEFT_DATA_FRAME_NAME = "left_data_frame_name";
    private static final String RIGHT_DATA_FRAME_NAME = "right_data_frame_name";

    private static final String CONTEXT_URL = "/api/algorithm/data/concat";

    //左表列字符串列表
    private static final String LEFT_TABLE_SELECT_COLUMNS = "left_table_select_columns";
    //右表列字符串列表
    private static final String RIGHT_TABLE_SELECT_COLUMNS = "right_table_select_columns";
    //非空，是否忽略索引， 如果是， 将重塑索引。默认为True
    private static final String IGNORE_INDEX = "ignore_index";
    //非空，连接方法，取值"outer", "inner"   # 当纵向拼接的时候， 两个表的列名有交集，但不相同的时候选择。默认"outer"
    private static final String JOIN = "join";

    private List<String> leftTableSelectColumns;
    private List<String> rightTableSelectColumns;
    private Boolean ignoreIndex;
    private String join;

    public DataConcatHandleNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.DATA_CONCAT;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map map = Maps.newHashMap();
        map.put(1L, LEFT_TABLE_SELECT_COLUMNS);
        map.put(2L, RIGHT_TABLE_SELECT_COLUMNS);
        map.put(3L, IGNORE_INDEX);
        map.put(4L, JOIN);
        return map;
    }

    @Override
    public void doReady() {
        //N-OP
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.leftTableSelectColumns = Arrays.asList(StringUtils.split(configMap.get(LEFT_TABLE_SELECT_COLUMNS).getParamValue(), ","));
        this.rightTableSelectColumns = Arrays.asList(StringUtils.split(configMap.get(RIGHT_TABLE_SELECT_COLUMNS).getParamValue(), ","));
        this.ignoreIndex = Boolean.valueOf(configMap.get(IGNORE_INDEX).getParamValue());
        this.join = configMap.get(JOIN).getParamValue();
    }

    @Override
    public void doFinish(JSONObject result) {
        //变量设定
    }

    /**
     *  数据拼接输入有2个节点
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
        Map<String, Object> params = Maps.newHashMap();
        params.put(LEFT_TABLE_SELECT_COLUMNS, leftTableSelectColumns);
        params.put(RIGHT_TABLE_SELECT_COLUMNS, rightTableSelectColumns);
        params.put(IGNORE_INDEX, ignoreIndex);
        params.put(JOIN, join);
        return params;
    }
}
