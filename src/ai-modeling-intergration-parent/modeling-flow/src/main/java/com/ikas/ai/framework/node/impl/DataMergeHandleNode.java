package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.Node;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Description: 数据合并
 * @Author: hu.bowei
 * @Date: 2022-9-27 14:47:27
 * @Version: 1.0.0
 **/
public class DataMergeHandleNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String LEFT_TABLE_NAME = "left_table_name";
    private static final String RIGHT_TABLE_NAME = "right_table_name";
    private static final String LEFT_DATA_FRAME_NAME = "left_data_frame_name";
    private static final String RIGHT_DATA_FRAME_NAME = "right_data_frame_name";

    private static final String CONTEXT_URL = "/api/algorithm/data/merge";

    //左表列字符串列表
    private static final String LEFT_TABLE_SELECT_COLUMNS = "left_table_select_columns";
    //右表列字符串列表
    private static final String RIGHT_TABLE_SELECT_COLUMNS = "right_table_select_columns";
    //合并方式 。"left", "right", "outer", "inner"，默认"inner"
    private static final String HOW = "how";
    //如果两个表表名没有交集。 则可以使用left_on : 左表拼接的字段, right_on ：右表拼接的字段，列表。
    //【注意】
    //1.若连接所需要的左索引（left_on），或者右索引(right_on)存在不为空的情况，则必须同时不为空。
    //2.连接所依赖的索引长度，左边必须等于右边, len(left_on) == len(right_on)
    //3.on 与left_on 或者right_on不能同时存在
    //4.left_on, right_on ,on中的值必须在列名中存在
    private static final String LEFT_ON = "left_on";

    private static final String RIGHT_ON = "right_on";

    private List<String> leftTableSelectColumns;
    private List<String> rightTableSelectColumns;
    private String how;
    private List<String> leftOn;
    private List<String> rightOn;

    public DataMergeHandleNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);

    }

    @Override
    public NodeType type() {
        return NodeType.DATA_MERGE;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map map = Maps.newHashMap();
        map.put(1L, LEFT_TABLE_SELECT_COLUMNS);
        map.put(2L, RIGHT_TABLE_SELECT_COLUMNS);
        map.put(3L, HOW);
        map.put(4L, LEFT_ON);
        map.put(5L, RIGHT_ON);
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
        this.how = configMap.get(HOW).getParamValue();
        this.leftOn = Arrays.asList(StringUtils.split(configMap.get(LEFT_ON).getParamValue(), ","));
        this.rightOn = Arrays.asList(StringUtils.split(configMap.get(RIGHT_ON).getParamValue(), ","));
    }

    @Override
    public void doFinish(JSONObject result) {
        //变量设定
    }

    /**
     *  数据合并输入有2个节点，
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
        params.put(HOW, how);
        params.put(LEFT_ON, leftOn);
        params.put(RIGHT_ON, rightOn);
        return params;
    }
}
