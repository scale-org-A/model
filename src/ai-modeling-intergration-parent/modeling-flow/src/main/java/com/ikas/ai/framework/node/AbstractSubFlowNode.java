package com.ikas.ai.framework.node;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.Cache;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.flow.SubFlow;
import com.ikas.ai.framework.flowLoop.impl.SubFlowEventLoop;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;
import com.ikas.ai.framework.util.FlowDirectionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

import java.util.Map;
import java.util.Objects;

/**
 * @ClassName: AbstractSubFlowNode
 * @description: 子类抽象类
 * @author: qi.yilai
 * @create: 2025-02-28 17:24
 */
@Slf4j
public abstract class AbstractSubFlowNode extends AbstractAlgorithmNode<JSONObject, JSONObject> implements SubNode {

    private static final String CODE = "code";

    private SubFlowEventLoop bindFlowEventLoop;

    protected SubFlow subFlow;

    protected ChainNode startNode;

    protected ChainNode endNode;

    public AbstractSubFlowNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, SubFlow subFlow, SubFlowEventLoop flowEventLoop) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), Maps.newHashMap());
        this.subFlow = subFlow;
        this.bindFlowEventLoop = flowEventLoop;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> maps = Maps.newHashMap();
        return maps;
    }

    @Override
    public void setOwnerChainNode(ChainNode chainNode) {
        super.setOwnerChainNode(chainNode);
        this.subFlow.setOwnerChainNode(chainNode);
    }

    public void doReady() {
        this.init();
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {

    }

    public void doFinish(JSONObject result) {
        log.info("{}", result.toJSONString());
    }

    public void fillPreviousResult(Node previous, JSONObject result) {
        super.fillPreviousResult(previous, result);
    }

    @Override
    public String contextUrl() {
        return null;
    }

    @Override
    public Map<String, Object> params() {
        return null;
    }

    protected JSONObject invokeAlgorithm() {
        JSONObject result = new JSONObject();
        result.putAll(previousResult);
        startNode.getCurrentNode().setPreviousResult(result);
        startNode.getCurrentNode().setNodePropertiesContainer(nodePropertiesContainer.copy());
        bindFlowEventLoop.addFlow(subFlow);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(CODE, HttpStatus.OK.value());
        return jsonObject;
    }

    @Override
    public void checkCache() {
        if (cache() != Cache.NOT_SUPPORTED.getCode()) {
            throw new UnsupportedOperationException("子流程不支持缓存操作，请检查配置");
        }
    }

    public void init() {}

    @Override
    public SubFlow getSubFlow() {
        return subFlow;
    }

    @Override
    public SubFlowEventLoop getBindFlowEventLoop() {
        return bindFlowEventLoop;
    }

    @Override
    public void clear() {
        super.clear();
        subFlow.clear();
    }

    @Override
    public synchronized Map<FlowDirection, Boolean> finish(Integer statusCode, String message, String warning, JSONObject result) {
        super.finish(statusCode, message, warning, result);
        if (!result.containsKey(ROUTES)) {
            return Maps.newHashMap();
        }
        JSONObject tmpResult = result.getJSONObject(ROUTES);
        Map<FlowDirection, Boolean> routeResult = Maps.newHashMap();
        tmpResult.keySet().forEach(key -> {
            FlowDirection flowDirection = FlowDirectionUtils.convertOutputForD(key);
            if (Objects.nonNull(flowDirection)) {
                routeResult.put(flowDirection, tmpResult.getBoolean(key));
            }
        });
        return routeResult;
    }
}