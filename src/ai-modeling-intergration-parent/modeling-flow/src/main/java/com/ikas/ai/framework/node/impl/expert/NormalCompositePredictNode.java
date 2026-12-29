package com.ikas.ai.framework.node.impl.expert;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.exception.AlgorithmExecutionException;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.Map;

/**
 * @Description: 条件组合判断
 * @Author: qi.yilai
 * @Date: 2023/7/5 20:45
 * @Version: 1.0.0
 **/
public class NormalCompositePredictNode extends AbstractCompositePredictNode {

    private static final String COMPARE_STR = "compare_str";
    private static final String NUM = "num";

    private String compareStr;
    private Integer num;

    public NormalCompositePredictNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap);
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> maps = Maps.newHashMap();
        maps.put(1l, COMPARE_STR);
        maps.put(2l, NUM);
        return maps;
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.compareStr = configMap.get(COMPARE_STR).getParamValue();
        this.num = Integer.parseInt(configMap.get(NUM).getParamValue());
    }

    @Override
    public NodeType type() {
        return NodeType.COMPOSITION_PREDICT;
    }

    @Override
    public String contextUrl() {
        return null;
    }

    @Override
    public Map<String, Object> params() {
        return Maps.newHashMap();
    }

    @Override
    public JSONObject invokeAlgorithm0() throws AlgorithmExecutionException {
        Boolean r;
        JSONObject inputParams = previousResult.getJSONObject(INPUT_PARAMS);
        long count = inputParams.values().stream().filter(t -> (Boolean)t).count();
        if (compareStr.trim().equals(">")) {
            r = count > num;
        } else if (compareStr.trim().equals(">=")) {
            r = count >= num;
        } else if (compareStr.trim().equals("=") || compareStr.trim().equals("==")) {
            r = count == num;
        } else if (compareStr.trim().equals("<")) {
            r = count < num;
        } else if (compareStr.trim().equals("<=")) {
            r = count <= num;
        } else {
            throw new AlgorithmExecutionException("暂时支持 >, >=, =, <, <=");
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(R, r);
        return jsonObject;
    }
}
