package com.ikas.ai.framework.node.impl.zhjp;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;

import java.util.HashMap;
import java.util.Map;

/**
 * @author: xu.yi
 * @create time: 2024/3/4
 * @Description: 死点预警（智慧监盘）
 */
public class DeadPointWarningZHJPNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String LEFT_TABLE_NAME = "left_table_name";
    private static final String RIGHT_TABLE_NAME = "right_table_name";
    private static final String LEFT_DATA_FRAME_NAME = "left_data_frame_name";
    private static final String RIGHT_DATA_FRAME_NAME = "right_data_frame_name";
    private static final String CONTEXT_URL = "/api/algorithm/warn/ims_vbm_dead";

    private static final String CACHE_ID = "cache_id";

    private String cacheId;


    public DeadPointWarningZHJPNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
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
    public NodeType type() {
        return NodeType.DEAD_POINT_WARNING_ZHJP;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        HashMap<Long, String> map = Maps.newHashMap();
        map.put(1L, CACHE_ID);
        return map;
    }

    @Override
    public void doReady() {
    }


    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.cacheId = configMap.get(CACHE_ID).getParamValue();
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
        HashMap<String, Object> map = Maps.newHashMap();
        map.put(CACHE_ID,this.cacheId);
        return map;
    }
}