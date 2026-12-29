package com.ikas.ai.framework.node.impl.zhjp;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.Node;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;
import com.ikas.ai.framework.util.FlowDirectionUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @Description: 故障诊断-智慧监盘
 * @Author: qi.yilai
 * @Date: 2024/8/16 17:25
 * @Version: 1.0.0
 **/
public class FaultDiagNosisZHJPNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String INPUT_PARAMS = "input_params";
    private static final String CACHE_ID = "cache_id";
    private static final String CONTEXT_URL = "/api/algorithm/warn/fault_diagnosis_zhjp";

    private String cahceId;

    public FaultDiagNosisZHJPNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.FAULT_DIAGNOSIS_ZHJP;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, CACHE_ID);
        return Maps.newHashMap();
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.cahceId = configMap.get(CACHE_ID).getParamValue();
    }

    @Override
    public void doFinish(JSONObject result) {

    }

    @Override
    public void handlerInFlowDirection(FlowDirection inFlowDirection, JSONObject jsonObject) {
        String tableName = (String)jsonObject.remove(TABLE_NAME);
        String dataFrameName = (String)jsonObject.remove(DATA_FRAME_NAME);

        if (FlowDirection.isInputDEnum(inFlowDirection)) {
            FlowDirectionUtils.handlerInputForD(inFlowDirection, jsonObject, tableName, dataFrameName);
        }
    }

    @Override
    public void fillPreviousResult(Node previous, JSONObject result) {
        if (Objects.isNull(this.previousResult)) {
            previousResult = converter.convert(result);;
        } else {
            JSONObject oldInputParams = (JSONObject) previousResult.remove(INPUT_PARAMS);
            if (Objects.isNull(oldInputParams)) {
                oldInputParams = new JSONObject();
            }
            JSONObject newInputParams = (JSONObject) result.remove(INPUT_PARAMS);
            if (Objects.nonNull(newInputParams)) {
                oldInputParams.putAll(newInputParams);
            }

            previousResult = converter.concat(previousResult, result);
            previousResult.put(INPUT_PARAMS, oldInputParams);
        }
        removeUselessProperties();
    }

    @Override
    public String contextUrl() {
        return CONTEXT_URL;
    }

    @Override
    public Map<String, Object> params() {
        HashMap<String, Object> map = Maps.newHashMap();
        map.put(CACHE_ID, this.cahceId);
        return map;
    }
}
