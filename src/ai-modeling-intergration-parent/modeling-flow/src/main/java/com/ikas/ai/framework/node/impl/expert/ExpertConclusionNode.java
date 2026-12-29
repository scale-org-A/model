package com.ikas.ai.framework.node.impl.expert;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.model.NodeLine;
import com.ikas.ai.framework.node.Node;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;
import com.ikas.ai.framework.util.FlowDirectionUtils;

import java.util.Map;
import java.util.Objects;

/**
 * @Description: 专家结论算法节点
 * @Author: qi.yilai
 * @Date: 2023/7/5 20:51
 * @Version: 1.0.0
 **/
public class ExpertConclusionNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String CONTEXT_URL = "/api/algorithm/data/expert_knowledge";

    private static final String BRIEF = "brief";
    private static final String EXPATIATE = "expatiate";

    protected static final String INPUT_PARAMS = "input_params";
    protected static final String R = "r";
    private static final String R_PROB_PREFIX = "r%d_prob";

    private String brief;
    private String expatiate;

    public ExpertConclusionNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.EXPERT_CONCLUSION;
    }

    @Override
    public String contextUrl() {
        return CONTEXT_URL;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> maps = Maps.newHashMap();
        maps.put(1l, BRIEF);
        maps.put(2l, EXPATIATE);
        return maps;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.brief = configMap.get(BRIEF).getParamValue();
        this.expatiate = configMap.get(EXPATIATE).getParamValue();
    }

    @Override
    public void doFinish(JSONObject result) {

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
    public void handlerInFlowDirection(FlowDirection inFlowDirection, JSONObject jsonObject) {
        Boolean r = (Boolean)jsonObject.remove(R);

        // 条件判断处理
        if (FlowDirection.isInputREnum(inFlowDirection)) {
            FlowDirectionUtils.handlerInputForR(inFlowDirection, jsonObject, r);
        }
    }

    private String getProbKey(FlowDirection inFlowDirection) {
       if (FlowDirection.isInputREnum(inFlowDirection))  {
           String numberStr = inFlowDirection.name().substring(7);
           int number = Integer.parseInt(numberStr);
           return String.format(R_PROB_PREFIX, number);
       }
       throw new UnsupportedOperationException(String.format("不支持FlowDirection枚举[%s]", inFlowDirection.name()));
    }

    @Override
    public void handlerNodeLineAttach(NodeLine nodeLine, JSONObject jsonObject) {
        // 条件判断处理
        if (FlowDirection.isInputREnum(nodeLine.getIn())) {
            JSONObject oldInputParams = (JSONObject) jsonObject.remove(INPUT_PARAMS);
            if (Objects.isNull(oldInputParams)) {
                oldInputParams = new JSONObject();
            }
            oldInputParams.put(getProbKey(nodeLine.getIn()), Double.parseDouble(nodeLine.getAttachValue().toString()));
            jsonObject.put(INPUT_PARAMS, oldInputParams);
        }
    }

    @Override
    public Map<String, Object> params() {
        Map<String, Object> params = Maps.newHashMap();
        params.put(BRIEF, this.brief);
        params.put(EXPATIATE, this.expatiate);
        return params;
    }
}
