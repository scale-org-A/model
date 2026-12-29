package com.ikas.ai.framework.node;

import com.google.common.collect.Maps;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.enums.AlgorithmType;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.model.ChainNodeResultPair;
import com.ikas.ai.framework.model.NodeLine;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;
import com.ikas.ai.framework.node.impl.subFlow.SubFlowNode;
import org.apache.commons.compress.utils.Lists;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Description: 算法链节点
 * @Author: qi.yilai
 * @Date: 2022/8/11 15:37
 * @Version: 1.0.0
 **/
public class ChainNode<I, R> {
    private static final long DEFAULT_TIME_OUT = 180000; //3min
    // 当前节点
    private AbstractAlgorithmNode<I, R> currentNode;

    // 前置节点
    private List<ChainNode> previous = Lists.newArrayList();

    // 后置节点
    private List<ChainNode> next = Lists.newArrayList();

    // 下一级节点流向
    private Map<ChainNode, NodeLine> nextDirectionMap = Maps.newHashMap();

    // 已经故障无法继续执行
    private volatile boolean fatal = false;

    // 算法是否已经取消
    private volatile boolean cancel = false;

    private volatile long lastCheckTimeStamp = System.currentTimeMillis();

    public ChainNode(AbstractAlgorithmNode<I, R> currentNode) {
        this.currentNode = currentNode;
        currentNode.setOwnerChainNode(this);
    }

    public ChainNodeResultPair execute() {
        refreshCheckTime();
        boolean success = currentNode.execute();
        ChainNodeResultPair chainNodeResultPair = ChainNodeResultPair.builder().node(this).success(success)
                .algorithmType(currentNode.algorithmType()).message(currentNode.exception()).warning(currentNode.waring()).build();
        if (chainNodeResultPair.getAlgorithmType() == AlgorithmType.ASYNC) {
            return chainNodeResultPair;
        } else {
            chainNodeResultPair.setResult(currentNode.result());
            return chainNodeResultPair;
        }
    }

    public boolean canExecute() {
        for (ChainNode chainNode : previous) {
            if (chainNode.status() != AlgorithmNodeStatus.SUCCESS) {
                return false;
            }
        }
        return true;
    }

    /**
     * 节点异常，标记下游的节点故障，无法继续执行
     */
    public void markFatal(List<ChainNode> excludes) {
        if (excludes.contains(this)) {
            excludes.remove(this);
        }
        for (ChainNode chainNode : next) {
            if (chainNode.isFatal()) {
                continue;
            }
            chainNode.setFatal(true);
            chainNode.markFatal(excludes);
        }
    }

    /**
     * 当一个节点被取消，下游节点全部取消
     */
    public void markCancel(List<ChainNode> excludes) {
        setCancel(true);
        if (excludes.contains(this)) {
            excludes.remove(this);
        }
        for (ChainNode chainNode : next) {
            if (chainNode.isCancel()) {
                continue;
            }
            chainNode.markCancel(excludes);
        }
    }

    public boolean isSuccess() {
        return status() == AlgorithmNodeStatus.SUCCESS;
    }

    public boolean isCancel() {
        return cancel;
    }

    public boolean allSuccess() {
        boolean finish = isSuccess();
        if (!finish) {
            return false;
        }
        for (ChainNode subChainNode : next) {
            finish = finish && subChainNode.allSuccess();
            if (!finish) {
                return false;
            }
        }
        return finish;
    }

    public Map<FlowDirection, Boolean> finish(Integer status, String message, String warning, R result) {
        if (status == AlgorithmNodeStatus.SUCCESS.getStatus()) {
            fillPreviousResult(result);
        }
        return currentNode.finish(status, message, warning, result);
    }

    private void fillPreviousResult(R result) {
        for (ChainNode chainNode : next) {
            NodeLine nodeLine = nextDirectionMap.get(chainNode);
            if (Objects.nonNull(nodeLine)) {
                chainNode.getCurrentNode().fillPreviousResult(this.currentNode, result, nodeLine);
            } else {
                chainNode.getCurrentNode().fillPreviousResult(this.currentNode, result);
            }
        }
    }

    public void fillPreviousResultFormPrevious(List<ChainNode> excludes) {
        for (ChainNode chainNode : previous) {
            if (!chainNode.isSuccess()) {
                continue;
            }
            if (excludes.contains(chainNode)) {
                continue;
            }
            R result =  (R)chainNode.getCurrentNode().result();
            if (Objects.isNull(result)) {
                continue;
            }
            NodeLine nodeLine = chainNode.getNodeLine(this);
            if (Objects.nonNull(nodeLine)) {
                this.currentNode.fillPreviousResult(chainNode.getCurrentNode(), result, nodeLine);
            } else {
                this.currentNode.fillPreviousResult(chainNode.getCurrentNode(), result);
            }
        }
    }

    public AlgorithmNodeStatus status() {
        return currentNode.status();
    }

    public boolean appendPrevious(ChainNode<I, R> chainNode) {
        return previous.add(chainNode);
    }

    public boolean appendNext(ChainNode<I, R> chainNode, NodeLine nodeLine) {
        if (Objects.nonNull(nodeLine)) {
            nextDirectionMap.put(chainNode, nodeLine);
        }
        return next.add(chainNode);
    }

    public boolean appendNext(ChainNode<I, R> chainNode) {
        return next.add(chainNode);
    }

    public AbstractAlgorithmNode<I, R> getCurrentNode() {
        return currentNode;
    }

    public void setCurrentNode(AbstractAlgorithmNode<I, R> currentNode) {
        this.currentNode = currentNode;
    }

    public List<ChainNode> getPrevious() {
        return previous;
    }

    public void setPrevious(List<ChainNode> previous) {
        this.previous = previous;
    }

    public List<ChainNode> getNext() {
        return next;
    }

    public void setNext(List<ChainNode> next) {
        this.next = next;
    }

    public boolean isTimeout() {
        return System.currentTimeMillis() - lastCheckTimeStamp > DEFAULT_TIME_OUT;
    }

    public void refreshCheckTime() {
        this.lastCheckTimeStamp = System.currentTimeMillis();
    }

    public boolean isFatal() {
        return fatal;
    }

    public boolean isAsync() {
        return currentNode.algorithmType() == AlgorithmType.ASYNC;
    }

    public boolean isSubFlowNode() {
        return currentNode instanceof SubFlowNode;
    }

    public void setFatal(boolean fatal) {
        this.fatal = fatal;
    }

    public void setCancel(boolean cancel) {
        this.cancel = cancel;
    }

    public NodeLine getNodeLine(ChainNode chainNode) {
        return nextDirectionMap.get(chainNode);
    }

    public void clear() {
        currentNode.clear();
    }

    public List<ChainNode> getAllPrevious() {
        List<ChainNode> previous = Lists.newArrayList();
        previous.addAll(getPrevious());
        for (ChainNode chainNode : getPrevious()) {
            previous.addAll(chainNode.getAllPrevious());
        }
        // 去重操作
        previous = previous.stream().distinct().collect(Collectors.toList());
        return previous;
    }

    public List<ChainNode> getAllNext() {
        List<ChainNode> next = Lists.newArrayList();
        next.addAll(getNext());
        for (ChainNode chainNode : getNext()) {
            next.addAll(chainNode.getAllNext());
        }
        next = next.stream().distinct().collect(Collectors.toList());
        return next;
    }
}
