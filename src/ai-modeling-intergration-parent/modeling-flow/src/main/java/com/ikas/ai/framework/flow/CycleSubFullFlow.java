package com.ikas.ai.framework.flow;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.enums.FlowStatus;
import com.ikas.ai.framework.event.FlowEvent;
import com.ikas.ai.framework.node.ChainNode;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/**
 * @ClassName: CycleSubFullFlow
 * @description: 循环子流程
 * @author: qi.yilai
 * @create: 2025-02-27 17:57
 */
@Slf4j
public abstract class CycleSubFullFlow extends SubFullFlow {
    private static final String LOOP_ROUNDS = "__loopRounds__";
    private static final String LOOP = "loop";
    private static final String PROPS = "props";
    private static final String ROUTES = "routes";
    private static final String DF_PREFIX = "df";
    private static final int MIN_LOOP_TIMES = 1;

    protected volatile long cycleStartTime;
    protected volatile long cycleEndTime;

    protected volatile int currentCycleTimes = 0;
    protected volatile boolean isBreak = false;

    public CycleSubFullFlow(long projectId, String name, long flowId, long instanceId, Long tenantId, String remoteHost, long ownerNodeInstanceId, Map<String, Object> globalProperties) {
        super(projectId, name, flowId, instanceId, tenantId, remoteHost, ownerNodeInstanceId, globalProperties);
    }

    public CycleSubFullFlow(long projectId, String name, long flowId, long instanceId, Long tenantId, String remoteHost, Long appId, long ownerNodeInstanceId, Map<String, Object> globalProperties) {
        super(projectId, name, flowId, instanceId, tenantId, remoteHost, appId, ownerNodeInstanceId, globalProperties);
    }

    @Override
    public synchronized boolean start(ExecutorService executorService) {
        this.currentCycleTimes ++;
        this.cycleStartTime = System.currentTimeMillis();
        return start(executorService, false);
    }

    protected boolean start(ExecutorService executorService, boolean invokeSpark) {
        log.info("start flow {}", getInstanceId());
        startTime = System.currentTimeMillis();
        setStatus(FlowStatus.STARTING);
        FlowEvent flowEvent = createFlowEvent(FlowStatus.STARTING, new JSONObject());
        fireEvent(flowEvent);

        // 从循环组件开始执行(多个输入也是如此)
        addDoingNode(startNode);
        List<Future> results = Lists.newArrayList(executorService.submit(() -> startNode.execute()));
        handlerFutures(results);
        if (isFinish() || isFatal()) {
            log.error("started flow {} error, duration time = {}, flowSnapshot={}", getInstanceId(), System.currentTimeMillis(), getFlowSnapshot().toJSONString());
            return false;
        }
        log.info("started flow {}, duration time = {}", getInstanceId(), System.currentTimeMillis());
        return true;
    }

    @Override
    public void finish(ExecutorService executorService) {
        refreshGlobalProperties();
        // 不调用暂停流程接口
        doFinish();
    }

    @Override
    protected void doFinish() {
        this.cycleEndTime = System.currentTimeMillis();
        super.doFinish();
    }

    @Override
    public synchronized void finishChainNode(ChainNode doneNode, Integer status, String msg, String warning, JSONObject result) {
        if (Objects.equals(status, AlgorithmNodeStatus.SUCCESS.getStatus())) {
            if (Objects.nonNull(result) && result.containsKey(LOOP)) {
                isBreak = !result.getBoolean(LOOP);
                if (!isBreak && doneNode == startNode) {
                    clearChainNode();
                    // 添加流程其他非循环组件开始节点
                    List<ChainNode> nodes = startNodes.stream().filter(node -> node != startNode).collect(Collectors.toList());
                    appendCurrentNodes(nodes);
                }
            }
        }
        if (!isBreak) {
            super.finishChainNode(doneNode, status, msg, warning, result);
        } else {
            removeDoingNode(doneNode);
            doneNode.finish(status, msg, warning, result);
            List<ChainNode> next = doneNode.getNext();
            for (ChainNode node : next) {
                node.markCancel(new ArrayList<>());
            }
        }
    }

    @Override
    public synchronized boolean isFatal() {
        // 如果整个流程跑完，但是中途由于路由造成终止，对于循环流程属于特定故障
        if (isFinish() && endNode.isCancel()) {
            return true;
        }
        return super.isFatal();
    }

    public synchronized boolean isBreak() {
        return isBreak;
    }

    /**
     * 流程执行完成会自动更新全局流程参数
     */
    private void refreshGlobalProperties() {
        List<ChainNode> endNodes = endNodes();
        ChainNode lastNode = null;

        for (ChainNode node : endNodes) {
            if (Objects.isNull(lastNode)) {
                lastNode = node;
            } else if (lastNode.getCurrentNode().endTime() < node.getCurrentNode().endTime()) {
                lastNode = node;
            }
        }
        if (Objects.nonNull(lastNode)) {
            Map<String, Object> properties = globalProperties();
            JSONObject tmpProperties = lastNode.getCurrentNode().props();
            for (String key : tmpProperties.keySet()) {
                properties.computeIfPresent(key, (k, v) -> tmpProperties.get(k));
            }
        }
    }

    /**
     * 打断循环
     */
    public void breakFlow(ExecutorService executorService) {
        log.info("Flow[{}] cycle break", getFlowId());
        endTime = System.currentTimeMillis();
        JSONObject result = (JSONObject)endNode.getCurrentNode().result();
        result = removeTmpFlowParam(result);

        // 至少循环一次
        if ((currentCycleTimes > MIN_LOOP_TIMES && isBreak) || endNode.isCancel()) {
            setStatus(FlowStatus.SUCCESS);
        } else {
            setStatus(FlowStatus.FAILURE);
        }
        FlowStatus status = getStatus();
        if (status == FlowStatus.SUCCESS) {
            // 正常循环结束
            if (currentCycleTimes > MIN_LOOP_TIMES && isBreak) {
                ownerFlow.finishChainNode(ownerChainNode, AlgorithmNodeStatus.SUCCESS.getStatus(), null, null, result);
            } else {
                // 类似数据路由返回false，造成循环提前终止
                String warning = getCancelCause();
                Map<String, Boolean> routeResult = Maps.newHashMap();
                routeResult.put(DF_PREFIX, false);
                result.put(ROUTES, routeResult);
                ownerFlow.finishChainNode(ownerChainNode, AlgorithmNodeStatus.SUCCESS.getStatus(), null, warning, result);
            }
        } else {
            String message = !errors.isEmpty() ? getCause() : "退出循环";
            // 失败result为空
            ownerFlow.finishChainNode(ownerChainNode, AlgorithmNodeStatus.FAILURE.getStatus(), message, null, new JSONObject());
        }
        ownerFlow.execute(executorService);
        synchronized (ownerFlow) {
            if (ownerFlow.isFinish() || ownerFlow.isFatal()) {
                ownerFlow.finish(executorService);
                ownerFlow.getFlowEventLoop().removeFlow(ownerFlow);
            }
        }
    }

    public void clear() {
        setStatus(FlowStatus.CREATED);
        currentNodes.clear();
        errors.clear();
        doingNodes.clear();
        clearStartNode();
    }

    private void clearChainNode() {
        for (ChainNode chainNode : chainNodeMap.values()) {
            if (chainNode == startNode) {
                continue;
            }
            chainNode.setFatal(false);
            chainNode.setCancel(false);
            chainNode.refreshCheckTime();
            chainNode.clear();
        }
    }

    private void clearStartNode() {
        startNode.setFatal(false);
        startNode.setCancel(false);
        startNode.refreshCheckTime();
        startNode.clear();
        mergeFlowParams();
    }

    /**
     * 循环结束之后会把临时流程参数清理掉（移除LOOP_ROUNDS和子流程里面使用临时变量）
     */
    private JSONObject removeTmpFlowParam(JSONObject result) {
        JSONObject jsonObject = new JSONObject();
        if (Objects.nonNull(result)) {
            jsonObject.putAll(result);
        }

        if (jsonObject.containsKey(PROPS)) {
            JSONObject props = jsonObject.getJSONObject(PROPS);
            props.remove(LOOP_ROUNDS);
            JSONObject nodeProperties = ownerChainNode.getCurrentNode().props();
            for (String key : props.keySet()) {
                if (!nodeProperties.containsKey(key)) {
                    props.remove(key);
                }
            }
        }
        return jsonObject;
    }

    /**
     * 循环会把结束节点最后的流程参数更新到开始节点，只有循环开始组件才有LOOP_ROUNDS流程参数
     */
    private void mergeFlowParams() {
        List<ChainNode> endNodes = endNodes();
        startNodes.stream().forEach(node -> {
            List<ChainNode> sortNodes = endNodes.stream().sorted((a, b) -> {
                if (a.getCurrentNode().endTime() > b.getCurrentNode().endTime()) {
                    return 1;
                } else if (a.getCurrentNode().endTime() < b.getCurrentNode().endTime()) {
                    return -1;
                } else {
                    return 0;
                }
            }).collect(Collectors.toList());

            // 最后执行完成覆盖先执行完成的
            JSONObject props = new JSONObject();
            sortNodes.forEach(n -> {
                props.putAll(n.getCurrentNode().props());
            });
            node.getCurrentNode().updateNodePropertiesContainer(props);
            if (startNode == node) {
                node.getCurrentNode().getNodePropertiesContainer().putPropertyForCycle(LOOP_ROUNDS, props.getInteger(LOOP_ROUNDS));
            }
        });
    }

    @Override
    public Integer runningCycleTimes() {
        return currentCycleTimes;
    }
}