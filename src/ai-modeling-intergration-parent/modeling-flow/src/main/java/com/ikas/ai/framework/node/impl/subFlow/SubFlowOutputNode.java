package com.ikas.ai.framework.node.impl.subFlow;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.Node;
import com.ikas.ai.framework.node.impl.AbstractSyncAlgorithmNode;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 * @Description: 子流程输出
 * @Author: qi.yilai
 * @Date: 2023/7/12 18:44
 * @Version: 1.0.0
 **/
public class SubFlowOutputNode extends AbstractSyncAlgorithmNode {

    public SubFlowOutputNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.SUB_FLOW_OUTPUT;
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
    public void initParams(Map<String, NodeConfig> configMap) {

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
    public JSONObject invokeAlgorithm0() {
        JSONObject result = new JSONObject();
        result.putAll(previousResult);
        result.put(PROPS, this.props());
        return result;
    }

    public void fillPreviousResult(Node previous, JSONObject result) {
        if (Objects.isNull(this.previousResult)) {
            previousResult = converter.convert(result);
        } else {
            previousResult = converter.concat(previousResult, result);
        }

        // 不能移除 COLUMN_INFO 和 TABLE_INFO，传递顺序：子流程输出前置算法 -> 子流程输出 -> 子流程

        // RETURN_CODE_STDOUT_STDERR 对下一个节点毫无意义
        if (previousResult instanceof JSONObject && ((JSONObject) previousResult).containsKey(RETURN_CODE_STDOUT_STDERR)) {
            previousResult.remove(RETURN_CODE_STDOUT_STDERR);
        }
        // ROUTES 对下一个节点毫无意义
        if (previousResult instanceof JSONObject && ((JSONObject) previousResult).containsKey(ROUTES)) {
            previousResult.remove(ROUTES);
        }
    }

    @Override
    public Collection<String> resultCollections() {
        return Collections.emptyList();
    }
}
