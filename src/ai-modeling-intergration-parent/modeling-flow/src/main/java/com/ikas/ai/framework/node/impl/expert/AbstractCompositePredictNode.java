package com.ikas.ai.framework.node.impl.expert;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.exception.AlgorithmExecutionException;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.Node;
import com.ikas.ai.framework.node.impl.AbstractSyncAlgorithmNode;
import com.ikas.ai.framework.util.FlowDirectionUtils;
import org.springframework.http.HttpStatus;

import java.util.Map;
import java.util.Objects;

/**
 * @Description: 组合判断抽象
 * @Author: qi.yilai
 * @Date: 2023/7/5 20:12
 * @Version: 1.0.0
 **/
public abstract class AbstractCompositePredictNode extends AbstractSyncAlgorithmNode {

    protected static final String INPUT_PARAMS = "input_params";
    protected static final String R = "r";

    public AbstractCompositePredictNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap);
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> maps = Maps.newHashMap();
        return maps;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void doFinish(JSONObject result) {

    }

    @Override
    public Map<String, Object> params() {
        Map<String, Object> params = Maps.newHashMap();
        return params;
    }

    @Override
    public void fillPreviousResult(Node previous, JSONObject result) {
        if (Objects.isNull(this.previousResult)) {
            previousResult = converter.convert(result);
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
    public void handlerInFlowDirection(FlowDirection inFlowDirection, JSONObject jsonObject) {
        Boolean r = (Boolean)jsonObject.remove(R);
        if (Objects.isNull(r)) {
            return;
        }

        // 条件判断处理
        if (FlowDirection.isInputREnum(inFlowDirection)) {
            FlowDirectionUtils.handlerInputForR(inFlowDirection, jsonObject, r);
        }
    }
}
