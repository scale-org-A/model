package com.ikas.ai.framework.flowLoop.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.ikas.ai.framework.enums.FlowEventLoopType;
import com.ikas.ai.framework.flow.CycleSubFullFlow;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.flow.FlowType;
import com.ikas.ai.framework.flow.SubFlow;
import com.ikas.ai.framework.flow.http.NodeExecutingChecker;
import com.ikas.ai.framework.flowLoop.AbstractLocalFlowEventLoop;
import com.ikas.ai.framework.node.ChainNode;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * @Description: 建模子流程执行EventLoop
 *
 *  1. 提交流程不直接提交给线程池，主要是避免提交过多造成线程池直接拒绝，使用阻塞队列限制，如果超过容量，直接阻塞（使用阻塞替代拒绝）
 *     (1): 阻塞队列采用 ArrayBlockingQueue， 消费者数量 5 ({@link #DEFAULT_MAX_START_FLOW_EXECUTORS}), 支持同时 5个子流程同时启动
 *     (2): 阻塞队列容量1024， 超过容量，提交流程的线程会自动阻塞，形成背压机制（Automatic Back Pressure）
 *  2. 流程引擎属于IO密集型操作，大部分操作都是http调用，大部分涉及到网络IO等待， 所以特性如下：
 *     （1） 核心线程数=cpu核心数量 * 2， 其实可以设置到更大
 *     （2） 虽然线程数非常大，但是大部分执行的任务都在等待算法（http接口）返回数据，也就是说大部分时间线程其实都是wait状态， 并不会涉及到过多的线程上下文切换
 *
 * @Author: qi.yilai
 * @Date: 2022/8/11 19:10
 * @Version: 1.0.0
 **/
@Slf4j
public class SubFlowEventLoop extends AbstractLocalFlowEventLoop {
    private static final int READY_THRESHOLD_SIZE = 1024;
    private static final int DEFAULT_CORE_SIZE = Runtime.getRuntime().availableProcessors() * 2;
    private static final int DEFAULT_MAX_POOL_SIZE = 100;
    private static final int DEFAULT_POOL_SIZE = DEFAULT_CORE_SIZE > DEFAULT_MAX_POOL_SIZE ? DEFAULT_CORE_SIZE : DEFAULT_MAX_POOL_SIZE;
    private static final int DEFAULT_KEEP_ALIVE = 30;
    private static final int DEFAULT_BLOCKING_CAPACITY = 1024;
    private static final int DEFAULT_CHECK_INTERVAL = 30;
    private static final int DEFAULT_FLOW_CAPACITY_THRESHOLD = 10000;
    private static final long DEFAULT_PARENT_INSTANCE_ID = -1;
    private static final int DEFAULT_MAX_START_FLOW_EXECUTORS = 5;
    private static final int DEFAULT_MAX_START_CYCLE_FLOW_EXECUTORS = 5;

    private int checkInterval;
    private NodeExecutingChecker nodeExecutingChecker;
    // 阻塞队列缓冲区
    private BlockingQueue<SubFlow> readyQueues;
    // 循环流程集合
    private BlockingQueue<CycleSubFullFlow> readyCycleQueues =  Queues.newArrayBlockingQueue(DEFAULT_BLOCKING_CAPACITY);
    // 执行调用flow线程池
    private ExecutorService executorService;
    // flow pool缓存池（流程实例 -> (归属于节点实例 -> 流程)）
    private Map<Long, Map<Long, SubFlow>> flowPool = Maps.newConcurrentMap();
    // 定时检查flow状态
    private ScheduledExecutorService scheduledExecutorService = Executors.newScheduledThreadPool(3);
    // 流程引擎限制最大流程数量
    private int flowThreshold;
    // 线程池总数
    private int executorPoolSize;

    public SubFlowEventLoop(int coreSize, int executorPoolSize, int checkInterval, int readyThresholdSize, String flowInvokeHost, int flowThreshold) {
        this.checkInterval = checkInterval;
        this.readyQueues = Queues.newArrayBlockingQueue(readyThresholdSize);
        this.executorPoolSize = executorPoolSize;
        this.executorService = new ThreadPoolExecutor(coreSize, executorPoolSize, DEFAULT_KEEP_ALIVE, TimeUnit.SECONDS, new ArrayBlockingQueue(DEFAULT_BLOCKING_CAPACITY));
        this.nodeExecutingChecker = new NodeExecutingChecker(flowInvokeHost);
        this.flowThreshold = flowThreshold;
    }

    public SubFlowEventLoop(String flowInvokeHost) {
        this(DEFAULT_CORE_SIZE, DEFAULT_POOL_SIZE, DEFAULT_CHECK_INTERVAL,READY_THRESHOLD_SIZE, flowInvokeHost, DEFAULT_FLOW_CAPACITY_THRESHOLD);
    }

    public void doAddFlow(Flow flow) {
        check(flow);
        if (size() > flowThreshold) {
            log.warn("流程引擎数量超过{}, 当前最大阈值数量{}，尽可能进行扩容处理", size(), flowThreshold);
        }
        try {
            readyQueues.put((SubFlow) flow.ready());
        } catch (InterruptedException e) {
            log.error("addFlow error", e);
        }
    }

    private void check(Flow flow) {
        if (isExecuting(flow.getInstanceId(), flow.getOwnerNodeInstanceId())) {
            throw new UnsupportedOperationException("子流程已经运行，无法重复执行");
        }
        if (flow.type() == FlowType.SUB_PART || flow.type() == FlowType.SUB_FULL
                || flow.type() == FlowType.FOR_CYCLE_SUB_FLOW || flow.type() == FlowType.WHILE_CYCLE_SUB_FLOW
                || flow.type() == FlowType.FOR_SUB_PART_FLOW || flow.type() == FlowType.WHILE_SUB_PART_FLOW
                || flow.type() == FlowType.GROUP_CYCLE_SUB_FLOW || flow.type() == FlowType.GROUP_SUB_PART_FLOW
                || flow.type() == FlowType.PARTITION_CYCLE_SUB_FLOW || flow.type() == FlowType.PARTITION_SUB_PART_FLOW) {
            return;
        }
        throw new UnsupportedOperationException("子流程处理器只支持添加【全子流程、分步子流程, 次数循环流程、条件循环流程、分组循环流程、计数循环局部子流程、条件循环局部子流程、分组循环局部子流程】");
    }

    public void doStart() {
        // 检测流程是否执行
        startCheckFlow();
        // 执行流程
        startExecuteFlow();
        // 检测流程节点是否执行
        startCheckAlgorithmNode();
        // 执行循环子流程
        startExecuteCycleFlow();
    }

    @Override
    public boolean removeFlow(Flow flow) {
        Map<Long, SubFlow> map = flowPool.get(flow.getInstanceId());
        return Objects.nonNull(map) && Objects.nonNull(map.remove(flow.getOwnerNodeInstanceId()));
    }

    /**
     * 判断是否正在执行
     *
     * @param flowInstanceId
     * @return
     */
    private boolean isExecuting(long flowInstanceId, long nodeInstanceId) {
        Map<Long, SubFlow> map = flowPool.get(flowInstanceId);
        if (Objects.isNull(map)) {
            return false;
        }
        SubFlow subFlow = map.get(nodeInstanceId);
        if (Objects.isNull(subFlow)) {
            return false;
        }
        if (subFlow.isFinish() || subFlow.isFatal() || subFlow.isStop()) {
            removeFlow(subFlow);
            return false;
        }
        return true;
    }

    private int getConsumerNumber() {
        // 分配总线程 10%线程作为队列消费者
        int nThreads = executorPoolSize / 10;
        if (nThreads > DEFAULT_MAX_START_FLOW_EXECUTORS) {
            nThreads = DEFAULT_MAX_START_FLOW_EXECUTORS;
        }
        if (nThreads < 1) {
            nThreads = 1;
        }
        return nThreads;
    }

    private void startExecuteFlow() {
        for (int i = 0 ; i < getConsumerNumber(); i ++) {
            executorService.submit(() -> {
                while (true) {
                    SubFlow flow = takeFlow();
                    if (Objects.isNull(flow)) {
                        sleep();
                        continue;
                    }
                    boolean start = submitFlow(flow);
                    if (!start) {
                        synchronized (flow) {
                            finishFlow(flow);
                        }
                    }
                }
            });
        }
    }

    private void startExecuteCycleFlow() {
        for (int i = 0; i < getCycleConsumerNumber(); i ++) {
            executorService.submit(() -> {
                while (true) {
                    CycleSubFullFlow flow = takeCycleFlow();
                    if (Objects.isNull(flow)) {
                        sleep();
                        continue;
                    }
                    try {
                        boolean start = flow.start(executorService);
                        if (!start) {
                            synchronized (flow) {
                                finishFlow(flow);
                            }
                        }
                    } catch (Exception exception) {
                        log.error("startExecuteInferFlow error", exception);
                    }
                }
            });
        }
    }

    private CycleSubFullFlow takeCycleFlow() {
        CycleSubFullFlow flow = null;
        try {
            flow = readyCycleQueues.take();
        } catch (InterruptedException e) {
            log.error("take flow error", e);
        }
        return flow;
    }

    private int getCycleConsumerNumber() {
        // 分配总线程 5%线程作为队列消费者（提升流处理能力）
        int nThreads = executorPoolSize / 20;
        if (nThreads > DEFAULT_MAX_START_CYCLE_FLOW_EXECUTORS) {
            nThreads = DEFAULT_MAX_START_CYCLE_FLOW_EXECUTORS;
        }
        if (nThreads < 1) {
            nThreads = 1;
        }
        return nThreads;
    }

    /**
     * 检查算法节点数据
     */
    private void startCheckAlgorithmNode() {
        log.info("执行检查子流程节点状态任务");
        scheduledExecutorService.scheduleAtFixedRate(() -> {
            try {
                List<SubFlow> flows = flowPool.values().stream().flatMap(m -> m.values().stream()).collect(Collectors.toList());
                for (SubFlow flow : flows) {
                    synchronized (flow) {
                        if (readyCycleQueues.contains(flow)) {
                            continue;
                        }
                        log.info("开始检测子流程流程{}-{}所有节点状态...", flow.getInstanceId(), flow.getOwnerNodeInstanceId());
                        if (!flow.checkFlowChainNode(nodeExecutingChecker)) {
                            flow.execute(executorService);
                            if (flow.isFinish() || flow.isFatal()) {
                                finishFlow(flow);
                            }
                        }
                    }
                }
            } catch (Exception exception) {
                log.error("检测流程节点状态出现异常", exception);
            }
        }, checkInterval, checkInterval, TimeUnit.SECONDS);
    }

    private void sleep() {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            log.error("sleep error", e);
        }
    }

    /**
     * 检查 flow
     */
    private void startCheckFlow() {
        log.info("执行检查流程状态定时任务");
        scheduledExecutorService.scheduleAtFixedRate(() -> {
            try {
                List<SubFlow> flows = flowPool.values().stream().flatMap(m -> m.values().stream()).collect(Collectors.toList());
                for (SubFlow flow : flows) {
                    synchronized (flow) {
                        if (readyCycleQueues.contains(flow)) {
                            continue;
                        }
                        if (flow.isFinish() || flow.isFatal()) {
                            log.info("检测到子流程实例【{}-{}】已经完成或者异常无法继续执行，从流程池进行清除", flow.getInstanceId(), flow.getOwnerNodeInstanceId());
                            finishFlow(flow);
                        }
                    }
                }
               int size = flowPool.values().stream().flatMap(m -> m.values().stream()).mapToInt(s -> 1).sum();
                log.info("子流程池现有流程数量：{}", size);
            } catch (Exception exception) {
                log.error("检测流程出现异常", exception);
            }
        }, checkInterval, checkInterval, TimeUnit.SECONDS);
    }

    private boolean submitFlow(SubFlow flow) {
        Map<Long, SubFlow> map = flowPool.get(flow.getInstanceId());
        Map<Long, SubFlow> old = null;
        if (Objects.isNull(map)) {
            map = Maps.newConcurrentMap();
            old = flowPool.putIfAbsent(flow.getInstanceId(), map);
        }
        if (Objects.nonNull(old)) {
            map = old;
        }
        map.put(flow.getOwnerNodeInstanceId(), flow);
        // 全流程自动执行
        try {
            return flow.start(executorService);
        } catch (Exception exception) {
            log.error("submitFlow error", exception);
            return false;
        }
    }

    private SubFlow takeFlow() {
        SubFlow flow = null;
        try {
            flow = readyQueues.take();
        } catch (InterruptedException e) {
            log.error("take flow error", e);
        }
        return flow;
    }

    @Override
    public boolean doConsume(Long projectId, Long flowId, Integer flowEventLoopType, Long flowInstanceId, Long parentNodeInstanceId, Long nodeId, Long nodeInstanceId, Integer status, String msg, String warning, JSONObject result) {
        if (DEFAULT_PARENT_INSTANCE_ID == parentNodeInstanceId) {
            log.warn("SubFlowEventLoop receive flow information by other server executed, flow is discard, flowInstanceId={}", flowInstanceId);
            return false;
        }
        Map<Long, SubFlow> map = flowPool.get(flowInstanceId);
        SubFlow doingFlow;
        if (Objects.isNull(map) || Objects.isNull(doingFlow = map.get(parentNodeInstanceId))) {
            return false;
        }
        if (Objects.isNull(doingFlow)) {
            log.warn("SubFlowEventLoop receive flow information by other server executed, flow is discard, flowInstanceId={}", flowInstanceId);
            return false;
        }
        ChainNode doneNode = doingFlow.getChainNode(nodeId);
        doingFlow.finishChainNode(doneNode, status, msg, warning, result);

        synchronized (doingFlow) {
            if (doingFlow.isFinish() || doingFlow.isFatal()) {
                finishFlow(doingFlow);
            } else if (doingFlow.isPause()) {
                // NO-OP
            } else {
                doingFlow.execute(executorService);
                // 调用过程中造成流程中断，直接结束
                if (doingFlow.isFinish() || doingFlow.isFatal()) {
                    finishFlow(doingFlow);
                }
            }
        }
        return true;
    }

    /**
     * 出现并发，进行检查（1： mq发起，2：检测线程发起）
     * @param flow
     */
    private void finishFlow(SubFlow flow) {
        Map<Long, SubFlow> map = flowPool.get(flow.getInstanceId());
        if (Objects.isNull(map) || Objects.isNull(map.get(flow.getOwnerNodeInstanceId()))) {
            return;
        }
        if (flow.type() == FlowType.FOR_CYCLE_SUB_FLOW || flow.type() == FlowType.WHILE_CYCLE_SUB_FLOW
                || flow.type() == FlowType.GROUP_CYCLE_SUB_FLOW || flow.type() == FlowType.PARTITION_CYCLE_SUB_FLOW) {
            CycleSubFullFlow cycleFlow = (CycleSubFullFlow)flow;
            if (cycleFlow.isBreak() || cycleFlow.isFatal()) {
                cycleFlow.breakFlow(executorService);
                removeFlow(flow);
            } else {
                flow.finish(executorService);
                if (!readyCycleQueues.contains(cycleFlow)) {
                    cycleFlow.clear();
                    readyCycleQueues.add(cycleFlow);
                }
            }
        } else {
            flow.finish(executorService);
            removeFlow(flow);
            log.info("SubFlowEventLoop remove flowInstanceId={}", flow.getInstanceId());
        }
    }

    private int size() {
        return flowPool.size() + readyQueues.size();
    }

    @Override
    public JSONObject getFlowSnapshot(Long flowInstanceId) {
        Map<Long, SubFlow> flowMap = flowPool.get(flowInstanceId);
        return Objects.nonNull(flowMap) ? getFlowSnapshot(flowMap) : new JSONObject();
    }

    private JSONObject getFlowSnapshot(Map<Long, SubFlow> flowMap) {
        JSONObject result = new JSONObject();
        List<Map.Entry<Long, SubFlow>> entries = new ArrayList<>(flowMap.entrySet());
        for (Map.Entry<Long, SubFlow> entry : entries) {
            result.put(entry.getKey().toString(), entry.getValue().getFlowSnapshot());
        }
        return result;
    }

    @Override
    public FlowEventLoopType type() {
        return FlowEventLoopType.SUB;
    }
}
