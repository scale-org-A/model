package com.ikas.ai.framework.node.impl.smartWarn;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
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
 * @Description: 稳定工况识别
 * @Author: qi.yilai
 * @Date: 2024/5/30 14:18
 * @Version: 1.0.0
 **/
public class StableConditionIdentificationNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/warn/stable_filter";
    private static final String TABLE_NAME_FORMAT = "df%d_table_name";

    private static final String LOGICAL_OPERATOR = "logical_operator";
    private static final String LEAST_COUNT = "least_count";
    private static final String CONDITIONS = "conditions";
    private static final String TIME_DURATION = "time_duration";
    private static final String SEQ_LEN = "seq_len";
    private static final String CACHE_ID = "cache_id";

    private String logicalOperator;
    private Integer leastCount;
    private JSONArray conditions;
    private Integer timeDuration;
    private Integer seqLen;
    private String cacheId;

    public StableConditionIdentificationNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.STABLE_CONDITION_IDENTIFICATION;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, LOGICAL_OPERATOR);
        map.put(2L, LEAST_COUNT);
        map.put(3L, CONDITIONS);
        map.put(4l, TIME_DURATION);
        map.put(5l, SEQ_LEN);
        map.put(6l, CACHE_ID);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.logicalOperator = configMap.get(LOGICAL_OPERATOR).getParamValue();
        this.leastCount = Integer.parseInt(configMap.get(LEAST_COUNT).getParamValue());
        this.conditions = JSON.parseArray(configMap.get(CONDITIONS).getParamValue());
        this.timeDuration = Integer.parseInt(configMap.get(TIME_DURATION).getParamValue());
        this.seqLen = Integer.parseInt(configMap.get(SEQ_LEN).getParamValue());
        this.cacheId = configMap.get(CACHE_ID).getParamValue();
    }

    @Override
    public void doFinish(JSONObject result) {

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


    /**
     * 输出2种数据类型
     * 1 ：DF1 ~ DF100 最多100个数据集输出 -》 转换成 table_name 、data_frame_name 作为下一个算法的输入
     * 2 ：M1 ~ M100 最多100个模型输出 -》 转换成 model_path 作为下一个算法的输入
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
    public String contextUrl() {
        return CONTEXT_URL;
    }

    @Override
    public Map<String, Object> params() {
        Map<String, Object> map = Maps.newHashMap();
        map.put(LOGICAL_OPERATOR, this.logicalOperator);
        map.put(LEAST_COUNT, this.leastCount);
        map.put(CONDITIONS, this.conditions);
        map.put(TIME_DURATION, this.timeDuration);
        map.put(SEQ_LEN, this.seqLen);
        map.put(CACHE_ID, this.cacheId);
        return map;
    }
}
