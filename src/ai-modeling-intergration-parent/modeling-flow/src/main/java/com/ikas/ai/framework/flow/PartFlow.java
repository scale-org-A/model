package com.ikas.ai.framework.flow;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.framework.enums.*;
import com.ikas.ai.framework.event.FlowEvent;
import com.ikas.ai.framework.exception.NoEndChainNodeException;
import com.ikas.ai.framework.node.ChainNode;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

/**
 * @Description: 部分流程
 *
 * <p>
 *     局部流程包含了整体流程，会保存各个节点的完成状态，支持分步骤执行, 执行过的算法({@link #finishedNodes})会直接跳过，
 *     同时可以按照指定要求执行到某个算法({@link #currentEndNode})然后结束
 *     支持的功能可以参考父类 {@link #FullFlow}
 * </p>
 *
 * @Author: qi.yilai
 * @Date: 2022/8/11 10:42
 * @Version: 1.0.0
 **/
@Slf4j
public class PartFlow extends FullFlow {

    // 已经完成的节点
    protected List<ChainNode> finishedNodes = Lists.newArrayList();

    // 当前结束节点
    private ChainNode currentEndNode;


    protected PartFlow(long projectId, String name, long flowId, long instanceId, Long tenantId, String remoteHost, Map<String, Object> globalProperties) {
        super(projectId, name, flowId, instanceId, tenantId, remoteHost, globalProperties);
    }

    public PartFlow(long projectId, String name, long flowId, long instanceId, Long tenantId, String remoteHost, JSONObject flowResource, String mode, Map<String, Object> globalProperties, CalculateType calcType) {
        super(projectId, name, flowId, instanceId, tenantId, remoteHost, flowResource, mode, globalProperties, calcType);
    }

    @Override
    public synchronized boolean start(ExecutorService executorService) {
        return start0(executorService, true);
    }

    protected boolean start0(ExecutorService executorService, boolean invokeSpark) {
        startTime = System.currentTimeMillis();
        if (invokeSpark && !invokeStartRequest()) {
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

    /**
     * 如果节点A执行路径找到另外一个节点B，则清除节点B
     */
    protected void distinctCurrentChainNode() {
        if (currentNodes.size() <= 1) {
            return;
        }
        List<ChainNode> removes = Lists.newArrayList();
        for (ChainNode node1 : currentNodes) {
            for (ChainNode node2 : currentNodes) {
                if (node1 == node2) {
                    continue;
                }
                if (pathContain(node1, node2)) {
                    removes.add(node2);
                }
            }
        }
        currentNodes.removeAll(removes);
    }

    protected void cleanStatus(List<ChainNode> nodes) {
        for (ChainNode chainNode : nodes) {
            chainNode.clear();
            List<ChainNode> nextChainNodes = ((List<ChainNode>)chainNode.getNext()).stream().filter(c -> pathContain(c)).collect(Collectors.toList());
            if (!CollectionUtil.isEmpty(nextChainNodes)) {
                cleanStatus(nextChainNodes);
            }
        }
    }

    /**
     * 从当前执行的节点，向上遍历，找到开启缓存的节点
     */
    protected List<ChainNode> findCacheNode(List<ChainNode> canExecuteNodes) {
        List<ChainNode> cacheNodes = Lists.newArrayList();
        for (ChainNode chainNode : canExecuteNodes) {
            if (support(chainNode)) {
                cacheNodes.add(chainNode);
            } else {
                List<ChainNode> previous = chainNode.getPrevious();
                for (ChainNode pre : previous) {
                    if (pre.getCurrentNode().cache() == Cache.CACHE.getCode()) {
                        continue;
                    }
                    cacheNodes.addAll(findCacheNode(Lists.newArrayList(pre)));
                }
            }
        }
        return cacheNodes;
    }

    private boolean support(ChainNode chainNode) {
        List<ChainNode> previous = chainNode.getPrevious();
        if (CollectionUtil.isEmpty(previous)) {
            return true;
        }
        for (ChainNode cn : previous) {
            if (cn.getCurrentNode().cache() != Cache.CACHE.getCode()) {
                return false;
            }
        }
        return true;
    }

    protected synchronized void fillPreviousResult() {
        for (ChainNode chainNode : currentNodes) {
            chainNode.fillPreviousResultFormPrevious(Lists.newArrayList());
        }
    }

    private List<ChainNode> findCanExecuteNode(ChainNode node) {
        List<ChainNode> appends = Lists.newArrayList();
        if (!pathContain(node)) {
            return appends;
        }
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

    private boolean pathContain(ChainNode node) {
        if (node == currentEndNode) {
            return true;
        }
        List<ChainNode> next = node.getNext();
        for (ChainNode chainNode : next) {
            if (pathContain(chainNode)) {
                return true;
            }
        }
        return false;
    }

    private boolean pathContain(ChainNode node, ChainNode targetNode) {
        if (node == targetNode) {
            return true;
        }
        List<ChainNode> next = node.getNext();
        for (ChainNode chainNode : next) {
            if (pathContain(chainNode, targetNode)) {
                return true;
            }
        }
        return false;
    }

    protected void clear() {
        currentNodes.clear();
        errors.clear();
        doingNodes.clear();
    }

    @Override
    public boolean isFinish() {
        return finishedNodes.contains(currentEndNode) || currentEndNode.isCancel();
    }

    @Override
    public boolean isSuccess() {
        boolean flag = currentNodes.isEmpty() && errors.isEmpty();
        if (!flag) {
            return false;
        }
        for (ChainNode chainNode : finishedNodes) {
            if (chainNode.status() != AlgorithmNodeStatus.SUCCESS) {
                return false;
            }
        }
        return true;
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
                if (pathContain(node)) {
                    node.fillPreviousResultFormPrevious(Lists.newArrayList(doneNode));
                    doAppendCurrentNode(routeResult, doneNode, node);
                }
            }
        } else {
            addFailChainNode(doneNode);
            doneNode.markFatal(this.currentNodes);
        }
    }

    @Override
    public FlowType type() {
        return FlowType.PART;
    }

    public void setCurrentEndNode(Long endNodeId) throws NoEndChainNodeException {
        ChainNode chainNode = chainNodeMap.get(endNodeId);
        if (Objects.isNull(chainNode)) {
            throw new NoEndChainNodeException(String.format("无法找到结束节点%d", endNodeId));
        }
        this.currentEndNode = chainNode;
        if (finishedNodes.contains(currentEndNode)) {
            finishedNodes.remove(currentEndNode);
            currentEndNode.getCurrentNode().setStatus(AlgorithmNodeStatus.CREATED);
        }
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
