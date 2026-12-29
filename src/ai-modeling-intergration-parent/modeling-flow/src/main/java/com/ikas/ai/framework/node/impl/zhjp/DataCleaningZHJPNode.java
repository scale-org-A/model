package com.ikas.ai.framework.node.impl.zhjp;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;
import com.ikas.ai.framework.util.FlowDirectionUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author: xu.yi
 * @create time: 2024/3/13
 * @Description: 数据清洗（智慧监盘）
 */
public class DataCleaningZHJPNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String LEFT_TABLE_NAME = "left_table_name";
    private static final String RIGHT_TABLE_NAME = "right_table_name";

    private static final String TABLE_NAME_FORMAT = "df%d_table_name";

    private static final String LEFT_DATA_FRAME_NAME = "left_data_frame_name";
    private static final String RIGHT_DATA_FRAME_NAME = "right_data_frame_name";
    private static final String CONTEXT_URL = "/api/algorithm/warn/ims_vbm_clean";


    public DataCleaningZHJPNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.DATA_CLEANING_ZHJP;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        return Maps.newHashMap();
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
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

    /**
     * 输出2个数据表
     * 1 ：DF1 ~ DF100 最多100个数据集输出 -》 转换成 table_name 、data_frame_name 作为下一个算法的输入
     *
     * @param outFlowDirection
     * @param jsonObject
     */
    @Override
    public void handlerOutFlowDirection(FlowDirection outFlowDirection, JSONObject jsonObject) {
        if (FlowDirection.isOutputDEnum(outFlowDirection)) {
            FlowDirectionUtils.handlerOutputForD(outFlowDirection, jsonObject);
        } else if (FlowDirection.isOutputMEnum(outFlowDirection)) {
            FlowDirectionUtils.handlerOutputForM(outFlowDirection, jsonObject);
        }
    }

    @Override
    public Collection<String> resultCollections() {
        if (Objects.isNull(result)) {
            return Lists.newArrayList();
        }
        if (result instanceof JSONObject) {
            List<String> collections = Lists.newArrayList();
            for (int i = 1; i <= 100; i++) {
                String tableNameKey = String.format(TABLE_NAME_FORMAT, i);
                if (result.containsKey(tableNameKey)) {
                    collections.add(result.getString(tableNameKey));
                }
            }
            return collections;
        }
        return Lists.newArrayList();
    }

    @Override
    public String contextUrl() {
        return CONTEXT_URL;
    }

    @Override
    public Map<String, Object> params() {
        return Maps.newHashMap();
    }
}