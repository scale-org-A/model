package com.ikas.ai.framework.flow;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.common.model.BinaryTuple;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.framework.enums.*;
import com.ikas.ai.framework.event.FlowEvent;
import com.ikas.ai.framework.event.listener.FlowListener;
import com.ikas.ai.framework.event.listener.FlowLogListener;
import com.ikas.ai.framework.flow.http.FlowStartInvoker;
import com.ikas.ai.framework.flow.http.FlowStopInvoker;
import com.ikas.ai.framework.flow.http.NodeExecutingChecker;
import com.ikas.ai.framework.flow.http.NodeForceStopInvoker;
import com.ikas.ai.framework.flowLoop.FlowEventLoop;
import com.ikas.ai.framework.model.ChainNodeResultPair;
import com.ikas.ai.framework.model.HttpInvokeResult;
import com.ikas.ai.framework.model.NodeLine;
import com.ikas.ai.framework.node.ChainNode;
import com.ikas.ai.framework.node.Node;
import com.ikas.ai.framework.node.SubNode;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/**
 * @Description: 全流程
 *
 * <p>
 *   全流程是针对整个流程进行全部执行，流程支持从头开始执行直至结束
 *   功能如下：
 *          开始： {@link #start(ExecutorService)}
 *          停止： {@link #stop()}
 *          停止某个节点 ： {@link #stop(Long)}
 *          完成 ： {@link #finish(ExecutorService)}
 *          完成某个算法节点： {@link #finishChainNode(ChainNode, Integer, String, String, JSONObject)}
 *          是否完成： {@link #isFinish()}
 *          是否故障： {@link #isFatal()}
 *          是否成功：{@link  #isSuccess()}
 *          是否暂停： {@link #isPause()}
 *          绑定附加物： {@link #attach(Object)}
 * </p>
 *
 *
 * @Author: qi.yilai
 * @Date: 2022/8/11 10:42
 * @Version: 1.0.0
 **/
@Slf4j
public class FullFlow implements Flow {

    private Long projectId;

    private Long flowId;

    private Long instanceId;

    private String name;

    private Long tenantId;

    protected Long appId = Flow.DEFAULT_APP_ID;

    private Object attachment;

    protected volatile long startTime;

    protected volatile long endTime;

    protected FlowEventLoop flowEventLoop;

    protected volatile boolean started = true;

    private volatile FlowStatus status = FlowStatus.CREATED;

    private CalculateType calcType = CalculateType.SPARK;

    private Map<String, Object> globalProperties;

    protected Map<Long, ChainNode> chainNodeMap = Maps.newHashMap();

    // 开始节点
    protected List<ChainNode> startNodes = Lists.newArrayList();

    // 结束节点
    protected List<ChainNode> endNodes = Lists.newArrayList();

    // 下一步需要执行的节点
    protected LinkedList<ChainNode> currentNodes = Lists.newLinkedList();

    // 处理失败的节点
    protected List<ChainNode> errors = Lists.newArrayList();

    // 正在执行的节点
    protected List<ChainNode> doingNodes = Lists.newArrayList();

    // 子流程
    protected List<SubFlow> subFlows = Lists.newArrayList();

    // 暂停算法 invoker
    private NodeForceStopInvoker nodeForceStopInvoker;

    // 流程启动的时候执行
    protected FlowStartInvoker flowStartInvoker;

    // 流程完成执行
    protected FlowStopInvoker flowStopInvoker;

    /**
     * 监听器
     */
    protected List<FlowListener> listeners = Lists.newArrayList();

    private FullFlow(long projectId, String name, long flowId, long instanceId, Long tenantId, Map<String, Object> globalProperties) {
        this.projectId = projectId;
        this.name = name;
        this.flowId = flowId;
        this.instanceId = instanceId;
        this.tenantId = tenantId;
        this.globalProperties = globalProperties;
        listeners.add(new FlowLogListener());
    }

    protected FullFlow(long projectId, String name, long flowId, long instanceId, Long tenantId, String remoteHost, Map<String, Object> globalProperties) {
        this(projectId, name, flowId, instanceId, tenantId, globalProperties);
        nodeForceStopInvoker = new NodeForceStopInvoker(remoteHost);
    }

    public FullFlow(long projectId, String name, long flowId, long instanceId, Long tenantId, String remoteHost, JSONObject flowResource, String mode, Map<String, Object> globalProperties, CalculateType calcType) {
        this(projectId, name, flowId, instanceId, tenantId, globalProperties);
        this.calcType = calcType;
        nodeForceStopInvoker = new NodeForceStopInvoker(remoteHost);
        flowStartInvoker = new FlowStartInvoker(remoteHost, flowResource, mode);
        flowStopInvoker = new FlowStopInvoker(remoteHost);
    }

    protected FullFlow(long projectId, String name, long flowId, long instanceId, Long tenantId, String remoteHost, JSONObject flowResource, String mode, Long appId, Map<String, Object> globalProperties, CalculateType calcType) {
        this(projectId, name, flowId, instanceId, tenantId, remoteHost, flowResource, mode, globalProperties, calcType);
        this.appId = appId;
    }

    protected FlowEvent createFlowEvent(FlowStatus status, Object target) {
        FlowEvent flowEvent = new FlowEvent();
        flowEvent.setTarget(target);
        flowEvent.setStatus(status);
        flowEvent.setNow(System.currentTimeMillis());
        flowEvent.setOwner(this);
        return flowEvent;
    }

    protected void fireEvent(FlowEvent flowEvent) {
        listeners.forEach(flowListener -> {
            try {
                long start = System.currentTimeMillis();
                flowListener.fireEvent(flowEvent);
                long end = System.currentTimeMillis();
                long spendTime = end - start;
                if (spendTime > 100) {
                    log.warn("flow[{}], event[{}] fire event spend={}", getClass().getSimpleName(), flowListener.getClass().getSimpleName(), (end - start));
                }
            } catch (Exception exception) {
                log.error("flow fire event error", exception);
            }
        });
    }

    @Override
    public Flow ready() {
        setStatus(FlowStatus.READY);
        FlowEvent flowEvent = createFlowEvent(FlowStatus.READY, new JSONObject());
        fireEvent(flowEvent);
        return this;
    }

    @Override
    public synchronized boolean start(ExecutorService executorService) {
        return start0(executorService, true);
    }

    protected boolean start0(ExecutorService executorService, boolean invokeSpark) {
        log.info("start flow {}", instanceId);
        startTime = System.currentTimeMillis();
        if (invokeSpark && !invokeStartRequest()) {
            return false;
        }

        setStatus(FlowStatus.STARTING);
        FlowEvent flowEvent = createFlowEvent(FlowStatus.STARTING, new JSONObject());
        fireEvent(flowEvent);

        List<Future> results = Lists.newArrayList();
        List<ChainNode> starts = startNodes;
        for (ChainNode chainNode : starts) {
            addDoingNode(chainNode);
            results.add(executorService.submit(() -> chainNode.execute()));
        }
        handlerFutures(results);
        if (isFinish() || isFatal()) {
            log.error("started flow {} error, duration time = {}, flowSnapshot={}", instanceId, System.currentTimeMillis(), getFlowSnapshot().toJSONString());
            return false;
        }
        log.info("started flow {}, duration time = {}", instanceId, System.currentTimeMillis());
        return true;
    }

    protected boolean invokeStartRequest() {
        HttpInvokeResult<Void> httpInvokeResult = flowStartInvoker.invoke(tenantId, projectId, flowId, instanceId, appId, calcType.name(), type().name());
        if (httpInvokeResult.getCode() == HttpStatus.SC_OK) {
            started = true;
            return true;
        } else {
            started = false;
            return false;
        }
    }

    @Override
    public synchronized void stop() {
        stop0();
        flowStopInvoker.invoke(tenantId, projectId, flowId, instanceId, appId, type().name());
    }

    protected void stop0() {
        setStatus(FlowStatus.STOP);
        endTime = System.currentTimeMillis();
        String cause = "用户终止流程";
        List<ChainNode> doingNodes = getAsyncDoingNodes();
        for (ChainNode chainNode : doingNodes) {
            stopChainNode(chainNode, cause);
        }
        FlowEvent flowEvent = createFlowEvent(FlowStatus.STOP, cause);
        fireEvent(flowEvent);
    }

    @Override
    public synchronized boolean stop(Long nodeId) {
        Optional<ChainNode> optionalChainNode = findDoingNode(nodeId);
        boolean flag = false;
        if (optionalChainNode.isPresent()) {
            ChainNode chainNode = optionalChainNode.get();
            stopChainNode(chainNode, "用户终止算法节点");
            afterStop(chainNode);
            flag = true;
        } else {
            // 可能位于子流程
            for (SubFlow subFlow : subFlows) {
                if (subFlow.getStatus() == FlowStatus.STARTING && subFlow.stop(nodeId)) {
                    checkSubFlow(subFlow);
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    private void checkSubFlow(SubFlow subFlow) {
        if (subFlow.isFinish() || subFlow.isFatal()) {
            stopChainNode(subFlow.getOwnerChainNode(), "用户终止流程");
        }
    }

    @Override
    public synchronized Map<Long, Boolean> stopToNode(Long nodeId) {
        BinaryTuple<Flow, ChainNode> binaryTuple = findTargetChainNode(this, nodeId);
        if (Objects.isNull(binaryTuple)) {
            return Maps.newHashMap();
        }
        ChainNode currentNode = binaryTuple.getData2();
        Flow flow = binaryTuple.getData1();
        return stopToNode(flow, currentNode);
    }

    private Map<Long, Boolean> stopToNode(Flow flow, ChainNode currentNode) {
        Map<Long, Boolean> stopMap = Maps.newHashMap();
        List<ChainNode> allPrevious = currentNode.getAllPrevious();
        allPrevious.add(currentNode);

        // 移除下一步需要执行的算法
        List<ChainNode> removeNodes = allPrevious.stream().filter(p -> flow.currentNodes().contains(p)).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(removeNodes)) {
            remove(removeNodes);
        }
        allPrevious.stream().forEach(n -> {
            n.setCancel(true);
        });
        List<ChainNode> stopNodes = allPrevious.stream().filter(n -> n.isAsync() && flow.doingNodes().contains(n)).collect(Collectors.toList());
        /**
         * 当前流程找不到运行节点，可能在父流程里面, 如果找到，那么父流程必然是执行成功的
         */
        if (!CollectionUtil.isEmpty(stopNodes)) {
            for (ChainNode chainNode : stopNodes) {
                stopMap.put(currentNode.getCurrentNode().nodeId(), stopChainNode(chainNode, "用户终止算法节点"));
                afterStop(chainNode);
            }
            if (flow instanceof SubFlow) {
                SubFlow subFlow = (SubFlow) flow;
                checkSubFlow(subFlow);
            }
        } else {
            if (flow instanceof SubFlow) {
                SubFlow subFlow = (SubFlow) flow;
                stopMap.putAll(stopToNode(subFlow.getOwner(), ((SubFlow) flow).getOwnerChainNode()));
            }
        }
        return stopMap;
    }

    private BinaryTuple<Flow, ChainNode> findTargetChainNode(Flow flow, Long nodeId) {
        ChainNode chainNode = flow.getChainNodeMap().get(nodeId);
        if (Objects.nonNull(chainNode)) {
            return BinaryTuple.of(flow, chainNode);
        } else {
            for (SubFlow subFlow : flow.getSubFlows()) {
                BinaryTuple<Flow, ChainNode> binaryTuple = findTargetChainNode(subFlow, nodeId);
                if (Objects.nonNull(binaryTuple)) {
                    return binaryTuple;
                }
            }
        }
        return null;
    }

    @Override
    public Map<Long, Boolean> stopFromNode(Long nodeId) {
        BinaryTuple<Flow, ChainNode> binaryTuple = findTargetChainNode(this, nodeId);
        if (Objects.isNull(binaryTuple)) {
            return Maps.newHashMap();
        }
        ChainNode currentNode = binaryTuple.getData2();
        Flow flow = binaryTuple.getData1();
        return stopFromNode(flow, currentNode);
    }

    private Map<Long, Boolean> stopFromNode(Flow flow, ChainNode currentNode) {
        Map<Long, Boolean> stopMap = Maps.newHashMap();
        List<ChainNode> allNext = currentNode.getAllNext();
        allNext.add(currentNode);

        // 移除下一步需要执行的算法
        List<ChainNode> removeNodes = allNext.stream().filter(p -> flow.currentNodes().contains(p)).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(removeNodes)) {
            remove(removeNodes);
        }
        allNext.stream().forEach(n -> {
            n.setCancel(true);
        });
        List<ChainNode> stopNodes = allNext.stream().filter(n -> n.isAsync() && flow.doingNodes().contains(n)).collect(Collectors.toList());
        /**
         * 当前流程找不到运行节点，可能在父流程里面, 如果找到，那么父流程必然是执行成功的
         */
        if (!CollectionUtil.isEmpty(stopNodes)) {
            for (ChainNode chainNode : stopNodes) {
                stopMap.put(currentNode.getCurrentNode().nodeId(), stopChainNode(chainNode, "用户终止算法节点"));
                afterStop(chainNode);
            }
            if (flow instanceof SubFlow) {
                SubFlow subFlow = (SubFlow) flow;
                checkSubFlow(subFlow);
            }
        }
        return stopMap;
    }

    @Override
    public synchronized Map<Long, Boolean> stop(List<Long> nodeIds) {
        Map<Long, Boolean> stopMap = Maps.newHashMap();
        for (Long nodeId : nodeIds) {
            stopMap.put(nodeId, stop(nodeId));
        }
        return stopMap;
    }

    @Override
    public boolean stopChainNode(ChainNode chainNode, String cause) {
        AbstractAlgorithmNode algorithmNode = chainNode.getCurrentNode();
        if (algorithmNode instanceof SubNode) {
            // 先停子流程，再停节点
            SubFlow subFlow = ((SubNode) algorithmNode).getSubFlow();
            subFlow.stop();
            chainNode.finish(AlgorithmNodeStatus.FAILURE.getStatus(), cause, null, new JSONObject());
            return true;
        } else {
            HttpInvokeResult<Boolean> httpInvokeResult = nodeForceStopInvoker.invoke(this, algorithmNode);
            if (httpInvokeResult.getData()) {
                log.info("stop node：{} success", chainNode.getCurrentNode().name());
            } else {
                log.error("stop node：{} error, cause: {}", chainNode.getCurrentNode().name(), httpInvokeResult.getMessage());
            }
            chainNode.finish(AlgorithmNodeStatus.FAILURE.getStatus(), cause, null, new JSONObject());
            return httpInvokeResult.getData();
        }
    }

    private synchronized void afterStop(ChainNode chainNode) {
        removeDoingNode(chainNode);
        chainNode.markFatal(this.currentNodes);
        addFailChainNode(chainNode);
    }

    @Override
    public void pause() {
        setStatus(FlowStatus.PAUSE);
        FlowEvent flowEvent = createFlowEvent(FlowStatus.PAUSE, new JSONObject());
        fireEvent(flowEvent);
    }

    @Override
    public void goOn() {
        setStatus(FlowStatus.STARTING);
        FlowEvent flowEvent = createFlowEvent(FlowStatus.STARTING, new JSONObject());
        fireEvent(flowEvent);
    }

    protected synchronized void addDoingNode(ChainNode chainNode) {
        doingNodes.add(chainNode);
    }

    protected synchronized void removeDoingNode(ChainNode chainNode) {
        doingNodes.remove(chainNode);
    }

    /**
     * 执行下一步流程节点
     *
     * @param executorService
     * @return
     */
    @Override
    public synchronized void execute(ExecutorService executorService) {
        List<ChainNode> currentNodes = this.currentNodes;
        List<ChainNode> removes = Lists.newArrayList();

        List<Future> results = Lists.newArrayList();
        for (ChainNode chainNode : currentNodes) {
            if (chainNode.canExecute()) {
                removes.add(chainNode);
                addDoingNode(chainNode);
                results.add(executorService.submit(() -> chainNode.execute()));
            }
        }
        remove(removes);
        handlerFutures(results);
    }

    protected void handlerFutures(List<Future> futures) {
        for (Future future : futures) {
            try {
                ChainNodeResultPair chainNodeResultPair = (ChainNodeResultPair)future.get();
                if (!chainNodeResultPair.isSuccess()) {
                    invokeFailure(chainNodeResultPair.getNode());
                } else if (chainNodeResultPair.getAlgorithmType() == AlgorithmType.SYNC) {
                    // 流程处理器推送本地执行的消息
                    Integer status;
                    if (chainNodeResultPair.isSuccess()) {
                        status = MessageStatus.SUCCESS.getStatus();
                    } else {
                        status = MessageStatus.FAILURE.getStatus();
                    }
                    Node node = chainNodeResultPair.getNode().getCurrentNode();
                    flowEventLoop.put(node.flowId(), flowEventLoop.type().getType(), node.flowInstanceId(), node.nodeId(),
                            node.projectId(), node.instanceId(), node.parentInstanceId(), status,
                            chainNodeResultPair.getMessage(), chainNodeResultPair.getWarning(), (JSONObject)chainNodeResultPair.getResult());
                }
            } catch (Exception e) {
                log.error("handlerFutures error", e);
            }
        }
    }

    protected synchronized void addFailChainNode(ChainNode chainNode) {
        if (!errors.contains(chainNode)) {
            errors.add(chainNode);
        }
    }

    @Override
    public synchronized boolean isFinish() {
        boolean executing = currentNodes.isEmpty() && doingNodes.isEmpty();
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
    public boolean isStop() {
        return status == FlowStatus.STOP;
    }

    @Override
    public synchronized boolean isSuccess() {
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

    public void finish(ExecutorService executorService) {
        doFinish();
        flowStopInvoker.invoke(tenantId, projectId, flowId, instanceId, appId, type().name());
    }

    protected void doFinish() {
        endTime = System.currentTimeMillis();
        if (!started) {
            // 流程无法正常启动直接失败处理
            setStatus(FlowStatus.FAILURE);
            FlowEvent flowEvent = createFlowEvent(FlowStatus.FAILURE, "调用服务【流程启动】接口异常");
            fireEvent(flowEvent);
            return;
        }

        if (errors.isEmpty()) {
            setStatus(FlowStatus.SUCCESS);
            FlowEvent flowEvent = createFlowEvent(FlowStatus.SUCCESS, new JSONObject());
            fireEvent(flowEvent);
        } else {
            setStatus(FlowStatus.FAILURE);
            FlowEvent flowEvent = createFlowEvent(FlowStatus.FAILURE, getCause());
            fireEvent(flowEvent);
        }
    }

    public String getCause() {
        String errorTips = "原因：%s 执行异常";
        List<String> chainNodeNames = errors.stream().map(node -> "【" + node.getCurrentNode().name() + "】").collect(Collectors.toList());
        return String.format(errorTips, StringUtils.join(chainNodeNames, "、"));
    }

    @Override
    public List<String> getCaseDetails() {
        List<String> details = Lists.newArrayList();
        for (ChainNode chainNode : errors) {
            details.add("【" + chainNode.getCurrentNode().name() + "】异常：" + chainNode.getCurrentNode().exception());
        }
        return details;
    }

    @Override
    public Map<String, Object> globalProperties() {
        return globalProperties;
    }

    public synchronized void finishChainNode(ChainNode doneNode, Integer status, String msg, String warning, JSONObject result) {
        // 检查，避免checkFlowChainNode 已经调用过 finishChainNode
        if (!doingNodes.contains(doneNode)) {
            return;
        }
        removeDoingNode(doneNode);
        Map<FlowDirection, Boolean> routeResult = doneNode.finish(status, msg, warning, result);
        if (doneNode.status() == AlgorithmNodeStatus.SUCCESS) {
            doAppendCurrentNodes(routeResult, doneNode);
        } else {
            addFailChainNode(doneNode);
            doneNode.markFatal(this.currentNodes);
        }
    }

    /**
     * 节点路由
     *
     * @param routeResult
     * @param doneNode
     */
    private synchronized void doAppendCurrentNodes(Map<FlowDirection, Boolean> routeResult, ChainNode doneNode) {
        // 非路由组件执行完成
        if (CollectionUtil.isEmpty(routeResult)) {
            appendCurrentNodes(doneNode.getNext());
            return;
        }
        // 路由组件执行完成
        List<ChainNode> chainNodes = doneNode.getNext();
        chainNodes.forEach(chainNode -> {
            doAppendCurrentNode(routeResult, doneNode, chainNode);
        });
    }

    protected synchronized void doAppendCurrentNode(Map<FlowDirection, Boolean> routeResult, ChainNode doneNode, ChainNode nextNode) {
        if (CollectionUtil.isEmpty(routeResult)) {
            appendCurrentNodes(Lists.newArrayList(nextNode));
            return ;
        }
        NodeLine nodeLine  = doneNode.getNodeLine(nextNode);
        if (Objects.isNull(nodeLine)) {
            appendCurrentNodes(Lists.newArrayList(nextNode));
            return ;
        }
        FlowDirection out = nodeLine.getOut();
        FlowDirection lineType = nodeLine.getLineType();
        if ((Objects.nonNull(out) && Objects.nonNull(routeResult.get(out)) && !routeResult.get(out))
                || (Objects.nonNull(lineType) && Objects.nonNull(routeResult.get(lineType)) && !routeResult.get(lineType))) {
            nextNode.markCancel(this.currentNodes);
        } else {
            appendCurrentNodes(Lists.newArrayList(nextNode));
        }
    }

    /**
     * 严重故障，无法继续执行
     * @return
     */
    public synchronized boolean isFatal() {
        if (status ==  FlowStatus.CREATED ||  status ==  FlowStatus.READY) {
            return false;
        }
        return doingNodes.isEmpty() && !errors.isEmpty() && currentNodes.isEmpty();
    }

    @Override
    public FlowType type() {
        return FlowType.FULL;
    }

    /**
     * 节点调用失败
     * @param doneNode
     */
    public synchronized void invokeFailure(ChainNode doneNode) {
        // 检查，避免checkFlowChainNode 已经调用过 finishChainNode
        if (!doingNodes.contains(doneNode)) {
            return;
        }
        removeDoingNode(doneNode);
        addFailChainNode(doneNode);
        doneNode.markFatal(this.currentNodes);
    }

    protected List<ChainNode> getAsyncDoingNodes() {
        return doingNodes.stream().filter(chainNode -> chainNode.isAsync()).collect(Collectors.toList());
    }

    public boolean isPause() {
        return status == FlowStatus.PAUSE;
    }

    @Override
    public synchronized boolean checkFlowChainNode(NodeExecutingChecker nodeExecutingChecker) {
        List<ChainNode> nodes = doingNodes.stream().filter(n -> n.isAsync() && !n.isSubFlowNode()).collect(Collectors.toList());
        log.info("检测节点数量:{}", nodes.size());
        if (nodes.isEmpty()) {
            return false;
        }
        for (ChainNode chainNode : nodes) {
            // 增加timeout 为了防止，python执行完，但由于mq延时或者阻塞还未读取到mq数据，而检测的返回是false ，结果执行了失败处理
            HttpInvokeResult<Boolean> result = nodeExecutingChecker.invoke(this, chainNode.getCurrentNode());
            if (result.getData() == Boolean.TRUE || !chainNode.isTimeout()) {
                log.info("检测-流程实例【{}】节点【{}】正在执行", instanceId, chainNode.getCurrentNode().type().getNodeName());
                if (result.getData() == Boolean.TRUE) {
                    log.info("refresh checkTime for {}", instanceId);
                    chainNode.refreshCheckTime();
                }
                // 正在执行，直接跳过
                continue;
            }
            log.info("检测-流程实例【{}】节点【{}】未正在执行，进行失败处理", instanceId, chainNode.getCurrentNode().type().getNodeName());
            finishChainNode(chainNode, AlgorithmNodeStatus.FAILURE.getStatus(), StringUtils.isNotEmpty(result.getMessage()) ? result.getMessage() : HttpInvokeResult.UN_KNOW, null, new JSONObject());
            return false;
        }
        return true;
    }

    @Override
    public Long getFlowId() {
        return flowId;
    }

    @Override
    public Long getInstanceId() {
        return instanceId;
    }

    @Override
    public Long appId() {
        return appId;
    }

    public synchronized boolean appendCurrentNodes(List<ChainNode> chainNodes) {
        for (ChainNode chainNode : chainNodes) {
            if (!currentNodes.contains(chainNode) && !chainNode.isCancel() && !chainNode.isFatal()) {
                currentNodes.add(chainNode);
            }
        }
        return true;
    }

    private synchronized boolean remove(List<ChainNode> chainNodes) {
        return currentNodes.removeAll(chainNodes);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public FlowStatus getStatus() {
        return status;
    }

    public void setStatus(FlowStatus status) {
        this.status = status;
    }

    public void addListener(FlowListener flowListener) {
        if (!listeners.contains(flowListener)) {
            listeners.add(flowListener);
        }
    }

    public ChainNode getChainNode(Long nodeId) {
        return chainNodeMap.get(nodeId);
    }

    @Override
    public Map<Long, ChainNode> getChainNodeMap() {
        return chainNodeMap;
    }

    public int errorSize() {
        return errors.size();
    }

    public long getStartTime() {
        return startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setStartNodes(List<ChainNode> startNodes) {
        this.startNodes = startNodes;
    }

    public void setEndNodes(List<ChainNode> endNodes) {
        this.endNodes = endNodes;
    }

    public void setChainNodeMap(Map<Long, ChainNode> chainNodeMap) {
        this.chainNodeMap = chainNodeMap;
        this.subFlows = chainNodeMap.values().stream().map(chainNode -> {
            if (chainNode.getCurrentNode() instanceof SubNode) {
                return ((SubNode)chainNode.getCurrentNode()).getSubFlow();
            }
            return null;
        }).filter(Objects::nonNull).collect(Collectors.toList());
        log.info("current mainFlow[{}] contain subFlow size={}", name, subFlows.size());
    }

    @Override
    public void attach(Object attachment) {
        this.attachment = attachment;
    }

    @Override
    public Object getAttach() {
        return attachment;
    }

    @Override
    public List<ChainNode> startNodes() {
        return startNodes;
    }

    @Override
    public List<ChainNode> endNodes() {
        return endNodes;
    }

    @Override
    public void setFlowEventLoop(FlowEventLoop flowEventLoop) {
        this.flowEventLoop = flowEventLoop;
    }

    @Override
    public FlowEventLoop getFlowEventLoop() {
        return flowEventLoop;
    }

    @Override
    public Optional<ChainNode> findDoingNode(Long nodeId) {
        Optional<ChainNode> optionalChainNode = doingNodes.stream().filter(dn -> dn.getCurrentNode().nodeId() == nodeId && dn.isAsync()).findFirst();
        return optionalChainNode;
    }

    @Override
    public List<SubFlow> getSubFlows() {
        return subFlows;
    }

    @Override
    public Long tenantId() {
        return tenantId;
    }

    @Override
    public JSONObject getFlowSnapshot() {
        JSONObject root = new JSONObject();
        // 基础信息
        JSONObject basicInformation = new JSONObject();
        basicInformation.put("name", name);
        basicInformation.put("type", type().name());
        basicInformation.put("projectId", projectId);
        basicInformation.put("flowId", flowId);
        basicInformation.put("instanceId", instanceId);
        basicInformation.put("tenantId", tenantId);
        basicInformation.put("appId", appId);
        basicInformation.put("attachment", Objects.isNull(attachment) ? "none" : attachment.toString());
        basicInformation.put("starTime", startTime);
        basicInformation.put("endTime", endTime);
        basicInformation.put("flowEventLoop", Objects.isNull(flowEventLoop) ? "none" : flowEventLoop.type().name());
        basicInformation.put("status", status.getCode());
        basicInformation.put("globalFlowParams", Objects.isNull(globalProperties) ? "none" : JSONObject.toJSONString(globalProperties));
        root.put("basic", basicInformation);

        // 流程结构信息
        JSONObject nodeInformation = new JSONObject();
        nodeInformation.put("allNodes", allMembers());
        nodeInformation.put("startNodes", startMembers());
        nodeInformation.put("endNodes", endMembers());
        root.put("nodes", nodeInformation);

        // 运行信息
        JSONObject runtimeInformation = new JSONObject();
        runtimeInformation.put("currentNodes(准备执行的节点)", currentMembers());
        runtimeInformation.put("errorsNodes(失败的节点)", errorMembers());
        runtimeInformation.put("doingNodes(正在执行的节点)", doingMembers());
        runtimeInformation.put("fatalNodes(故障的节点)", fatalMembers());
        runtimeInformation.put("cancelMembers(取消的节点)", cancelMembers());
        runtimeInformation.put("isFinish", isFinish());
        runtimeInformation.put("isFatal", isFatal());
        runtimeInformation.put("isSuccess", isSuccess());
        runtimeInformation.put("isStop", isStop());
        runtimeInformation.put("subFlow", subFows());
        runtimeInformation.put("currentSize", currentNodes.size());
        runtimeInformation.put("errorSize", errors.size());
        runtimeInformation.put("doingSize", doingNodes.size());
        root.put("runtime", runtimeInformation);
        return root;
    }

    private JSONArray subFows() {
        JSONArray result = new JSONArray();
        for (SubFlow subFlow : subFlows) {
            result.add(subFlow.getFlowSnapshot());
        }
        return result;
    }

    private JSONArray currentMembers() {
        JSONArray result = new JSONArray();
        List<ChainNode> allNodes = new ArrayList<>(currentNodes);
        for (ChainNode chainNode : allNodes) {
            result.add(chainNode.getCurrentNode().getNodeSnapshot());
        }
        return result;
    }

    private JSONArray errorMembers() {
        JSONArray result = new JSONArray();
        List<ChainNode> allNodes = new ArrayList<>(errors);
        for (ChainNode chainNode : allNodes) {
            result.add(chainNode.getCurrentNode().getNodeSnapshot());
        }
        return result;
    }

    private JSONArray doingMembers() {
        JSONArray result = new JSONArray();
        List<ChainNode> allNodes = new ArrayList<>(doingNodes);
        for (ChainNode chainNode : allNodes) {
            result.add(chainNode.getCurrentNode().getNodeSnapshot());
        }
        return result;
    }

    private JSONArray fatalMembers() {
        JSONArray result = new JSONArray();
        List<ChainNode> allNodes = new ArrayList<>(chainNodeMap.values());
        allNodes = allNodes.stream().filter(ChainNode::isFatal).collect(Collectors.toList());
        for (ChainNode chainNode : allNodes) {
            result.add(chainNode.getCurrentNode().getNodeSnapshot());
        }
        return result;
    }

    private JSONArray cancelMembers() {
        JSONArray result = new JSONArray();
        List<ChainNode> allNodes = new ArrayList<>(chainNodeMap.values());
        allNodes = allNodes.stream().filter(ChainNode::isCancel).collect(Collectors.toList());
        for (ChainNode chainNode : allNodes) {
            result.add(chainNode.getCurrentNode().getNodeSnapshot());
        }
        return result;
    }

    private JSONArray allMembers() {
        JSONArray result = new JSONArray();
        List<ChainNode> allNodes = new ArrayList<>(chainNodeMap.values());
        for (ChainNode chainNode : allNodes) {
            result.add(chainNode.getCurrentNode().getNodeSnapshot());
        }
        return result;
    }

    private JSONArray startMembers() {
        JSONArray result = new JSONArray();
        List<ChainNode> allNodes = new ArrayList<>(startNodes);
        for (ChainNode chainNode : allNodes) {
            result.add(chainNode.getCurrentNode().getNodeSnapshot());
        }
        return result;
    }

    private JSONArray endMembers() {
        JSONArray result = new JSONArray();
        List<ChainNode> allNodes = new ArrayList<>(endNodes);
        for (ChainNode chainNode : allNodes) {
            result.add(chainNode.getCurrentNode().getNodeSnapshot());
        }
        return result;
    }

    @Override
    public CalculateType calculateType() {
        return calcType;
    }

    @Override
    public List<ChainNode> currentNodes() {
        return currentNodes;
    }

    @Override
    public List<ChainNode> doingNodes() {
        return doingNodes;
    }
}
