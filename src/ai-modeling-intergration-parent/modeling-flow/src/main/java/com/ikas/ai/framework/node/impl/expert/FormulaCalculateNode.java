package com.ikas.ai.framework.node.impl.expert;

import com.alibaba.fastjson.JSON;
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
import org.apache.commons.compress.utils.Lists;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Description: 公式计算
 *
 * @Author: qi.yilai
 * @Date: 2023/7/5 19:40
 * @Version: 1.0.0
 **/
public class FormulaCalculateNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String INPUT_PARAMS = "input_params";

    private static final String CONTEXT_URL = "/api/algorithm/data/formula";

    private static final String EXPRESSIONS = "expressions";
    private static final String MERGE_OUTPUT = "merge_output";
    private List<String> expressions;
    private Boolean mergeOutput;

    public FormulaCalculateNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.FORMULA_CALCULATE;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1l, EXPRESSIONS);
        map.put(2l, MERGE_OUTPUT);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        expressions = JSON.parseArray(configMap.get(EXPRESSIONS).getParamValue(), String.class);
        mergeOutput = Boolean.valueOf(configMap.get(MERGE_OUTPUT).getParamValue());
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
        Map<String, Object> map = Maps.newHashMap();
        map.put(EXPRESSIONS, this.expressions);
        map.put(MERGE_OUTPUT, this.mergeOutput);
        return map;
    }
}
