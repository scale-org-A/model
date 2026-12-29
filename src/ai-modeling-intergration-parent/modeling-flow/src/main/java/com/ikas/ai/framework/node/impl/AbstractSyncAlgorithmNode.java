package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.enums.AlgorithmType;
import com.ikas.ai.framework.exception.AlgorithmExecutionException;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import org.springframework.http.HttpStatus;

import java.util.Map;

/**
 * @Description: 同步执行的算法(本地执行)
 * @Author: qi.yilai
 * @Date: 2023/7/12 18:46
 * @Version: 1.0.0
 **/
public abstract class AbstractSyncAlgorithmNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String CODE = "code";

    public AbstractSyncAlgorithmNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    public boolean doExecute() throws AlgorithmExecutionException {
        Map<String, NodeConfig> replaceNodeConfigMap = replaceFlowProperty(nodeConfigMap);
        initParams(replaceNodeConfigMap);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(CODE, HttpStatus.OK.value());
        fireEvent(AlgorithmNodeStatus.INVOKED, jsonObject);
        result = invokeAlgorithm0();
        return true;
    }

    public abstract JSONObject invokeAlgorithm0() throws AlgorithmExecutionException;

    @Override
    public AlgorithmType algorithmType() {
        return AlgorithmType.SYNC;
    }

    @Override
    public String contextUrl() {
        throw new UnsupportedOperationException("同步应用不支持远程调用");
    }
}
