package com.ikas.ai.framework.flow;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.enums.CalculateType;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.enums.FlowStatus;
import com.ikas.ai.framework.event.FlowEvent;
import com.ikas.ai.framework.node.ChainNode;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

/**
 * @Description: 从缓存节点开始执行
 *
 * <p>
 *     从缓存开始执行的流程继承 FullFlow，会保存各个节点的完成状态，执行过程中， 已经执行过的算法({@link #finishedNodes})会直接跳过，
 *     找到所有的缓存节点，从缓存节点执行到末尾，如果未找到从最开始执行
 *     支持的功能可以参考父类 {@link #FullFlow} 和 {@link #PartFlow}
 * </p>
 *
 * @Author: qi.yilai
 * @Date: 2022/11/17 15:49
 * @Version: 1.0.0
 **/
public class PartFromCachedFlow extends PartFlow {

    // 已经完成的节点
    private List<ChainNode> finishedNodes = Lists.newArrayList();

    public PartFromCachedFlow(long projectId, String name, long flowId, long instanceId, Long tenantId, String remoteHost, JSONObject flowResource, String mode, Map<String, Object> globalProperties, CalculateType calcType) {
        super(projectId, name, flowId, instanceId, tenantId, remoteHost, flowResource, mode, globalProperties, calcType);
    }

    @Override
    public synchronized boolean start(ExecutorService executorService) {
        startTime = System.currentTimeMillis();
        if (!invokeStartRequest()) {
            return false;
        }
        clear();
        setStatus(FlowStatus.STARTING);
        FlowEvent flowEvent = createFlowEvent(FlowStatus.STARTING, new JSONObject());
        fireEvent(flowEvent);
        return doStart(executorService);
    }

    private boolean doStart(ExecutorService executorService) {
        List<ChainNode> canExecuteNodes = Lists.newArrayList();
        for (ChainNode node : startNodes) {
            canExecuteNodes.addAll(findCanExecuteNode(node));
        }
        // 避免重复找到相同节点
        canExecuteNodes = canExecuteNodes.stream().distinct().collect(Collectors.toList());
        appendCurrentNodes(findCacheNode(canExecuteNodes));
        distinctCurrentChainNode();
        cleanStatus(currentNodes);
        if (!currentNodes.isEmpty()) {
            // 第一次执行需要填充上一个节点结果作为入参
            fillPreviousResult();
            execute(executorService);
            if (isFinish() || isFatal()) {
                return false;
            }
            return true;
        }
        return false;
    }

    private List<ChainNode> findCanExecuteNode(ChainNode node) {
        List<ChainNode> appends = Lists.newArrayList();
        if (!finishedNodes.contains(node)) {
            appends.add(node);
            return appends;
        }
        List<ChainNode> nexts = node.getNext();
        for (ChainNode chainNode : nexts) {
            appends.addAll(findCanExecuteNode(chainNode));
        }
        return appends;
    }

    @Override
    public boolean isFinish() {
        boolean executing = currentNodes.isEmpty();
        if (!executing) {
            return false;
        }
        for (ChainNode chainNode : chainNodeMap.values()) {
            if (chainNode.status() != AlgorithmNodeStatus.FAILURE
                    && chainNode.status() != AlgorithmNodeStatus.SUCCESS
                    && !chainNode.isCancel()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean isSuccess() {
        boolean flag = currentNodes.isEmpty() && errors.isEmpty();
        if (!flag) {
            return false;
        }
        for (ChainNode chainNode : chainNodeMap.values()) {
            if (chainNode.status() != AlgorithmNodeStatus.SUCCESS) {
                return false;
            }
        }
        return true;
    }

    protected void cleanStatus(List<ChainNode> nodes) {
        for (ChainNode chainNode : nodes) {
            chainNode.clear();
            cleanStatus(chainNode.getNext());
        }
    }

    @Override
    public synchronized void finishChainNode(ChainNode doneNode, Integer status, String msg, String warning, JSONObject result) {
        // 检查，避免checkFlowChainNode 已经调用过 finishChainNode
        if (!doingNodes.contains(doneNode)) {
            return;
        }
        finishedNodes.add(doneNode);
        removeDoingNode(doneNode);
        Map<FlowDirection, Boolean> routeResult = doneNode.finish(status, msg, warning, result);
        if (doneNode.status() == AlgorithmNodeStatus.SUCCESS) {
            List<ChainNode> nexts = doneNode.getNext();
            for (ChainNode node : nexts) {
                node.fillPreviousResultFormPrevious(Lists.newArrayList(doneNode));
                doAppendCurrentNode(routeResult, doneNode, node);
            }
        } else {
            addFailChainNode(doneNode);
            doneNode.markFatal(this.currentNodes);
        }
    }

    @Override
    public void setCurrentEndNode(Long endNodeId) {
        throw new UnsupportedOperationException(("从缓存开始执行流程不支持该操作"));
    }

    @Override
    public FlowType type() {
        return FlowType.PART_FROM_CACHED;
    }

    @Override
    public void setChainNodeMap(Map<Long, ChainNode> chainNodeMap) {
        super.setChainNodeMap(chainNodeMap);
        for (ChainNode chainNode : chainNodeMap.values()) {
            if (chainNode.isSuccess()) {
                finishedNodes.add(chainNode);
            }
        }
    }
}
