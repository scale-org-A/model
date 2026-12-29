package com.ikas.ai.framework.node.impl.expert;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @Description: and组合判断
 * @Author: qi.yilai
 * @Date: 2023/7/5 20:41
 * @Version: 1.0.0
 **/
public class AndCompositePredictNode extends AbstractCompositePredictNode {

    public AndCompositePredictNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.AND_COMPOSITION_PREDICT;
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {

    }

    @Override
    public String contextUrl() {
        return null;
    }

    @Override
    public JSONObject invokeAlgorithm0() {
        AtomicBoolean r = new AtomicBoolean(true);
        JSONObject inputParams = previousResult.getJSONObject(INPUT_PARAMS);
        inputParams.values().forEach(obj -> {
            r.set(r.get() && (Boolean) obj);
        });
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(R, r.get());
        return jsonObject;
    }
}
