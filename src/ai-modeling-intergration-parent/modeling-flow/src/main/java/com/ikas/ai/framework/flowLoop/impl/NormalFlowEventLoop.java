package com.ikas.ai.framework.flowLoop.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.enums.FlowEventLoopType;
import com.ikas.ai.framework.flow.CycleFullFlow;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.flow.FlowType;
import com.ikas.ai.framework.flow.InferenceFlow;
import com.ikas.ai.framework.flow.http.NodeExecutingChecker;
import com.ikas.ai.framework.flowLoop.AbstractLocalFlowEventLoop;
import com.ikas.ai.framework.node.ChainNode;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.*;

/**
 * @Description: 建模流程执行EventLoop
 *
 *  1. 提交流程不直接提交给线程池，主要是避免提交过多造成线程池直接拒绝，使用阻塞队列限制，如果超过容量，直接阻塞（使用阻塞替代拒绝）
 *     (1): 阻塞队列采用 ArrayBlockingQueue， 消费者数量 5 ({@link #DEFAULT_MAX_START_FLOW_EXECUTORS}), 支持同时 5个流程同时启动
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
public class NormalFlowEventLoop extends AbstractLocalFlowEventLoop {
    private static final int READY_THRESHOLD_SIZE = 1024;
    private static final int DEFAULT_CORE_SIZE = Runtime.getRuntime().availableProcessors() * 2;
    private static final int DEFAULT_MAX_POOL_SIZE = 100;
    private static final int DEFAULT_POOL_SIZE = DEFAULT_CORE_SIZE > DEFAULT_MAX_POOL_SIZE ? DEFAULT_CORE_SIZE : DEFAULT_MAX_POOL_SIZE;
    private static final int DEFAULT_KEEP_ALIVE = 30;
    private static final int DEFAULT_BLOCKING_CAPACITY = 1024;
    private static final int DEFAULT_CHECK_INTERVAL = 30;
    private static final int DEFAULT_FLOW_CAPACITY_THRESHOLD = 10000;
    private static final int DEFAULT_MAX_START_FLOW_EXECUTORS = 5;

    private int checkInterval;

    private NodeExecutingChecker nodeExecutingChecker;

    // 阻塞队列缓冲区
    private BlockingQueue<Flow> readyQueues;
    // 执行调用flow线程池
    private ExecutorService executorService;
    // flow pool缓存池（流程实例 -> 流程）
    private Map<Long, Flow> flowPool = Maps.newConcurrentMap();
    // flow pool缓存池（流程id -> 流程）
    private Map<Long, Flow> idFlowPool = Maps.newConcurrentMap();
    // 定时检查flow状态
    private ScheduledExecutorService scheduledExecutorService = Executors.newScheduledThreadPool(3);
    // 挂起暂停的流程
    private Map<Long, Flow> pendingFlows = Maps.newConcurrentMap();
    // 多次循环流程集合
    private BlockingQueue<CycleFullFlow> readyCycleQueues =  Queues.newArrayBlockingQueue(DEFAULT_BLOCKING_CAPACITY);
    // 流程引擎限制最大流程数量
    private int flowThreshold;
    // 线程池总数
    private int executorPoolSize;

    public NormalFlowEventLoop(int coreSize, int executorPoolSize, int checkInterval, int readyThresholdSize, String flowInvokeHost, int flowThreshold) {
        this.checkInterval = checkInterval;
        this.readyQueues = Queues.newArrayBlockingQueue(readyThresholdSize);
        this.executorPoolSize = executorPoolSize;
        this.executorService = new ThreadPoolExecutor(coreSize, executorPoolSize, DEFAULT_KEEP_ALIVE, TimeUnit.SECONDS, new ArrayBlockingQueue(DEFAULT_BLOCKING_CAPACITY));
        this.nodeExecutingChecker = new NodeExecutingChecker(flowInvokeHost);
        this.flowThreshold = flowThreshold;
    }

    public NormalFlowEventLoop(String flowInvokeHost) {
        this(DEFAULT_CORE_SIZE, DEFAULT_POOL_SIZE, DEFAULT_CHECK_INTERVAL,READY_THRESHOLD_SIZE, flowInvokeHost, DEFAULT_FLOW_CAPACITY_THRESHOLD);
    }

    public void doAddFlow(Flow flow) {
        check(flow);
        if (size() > flowThreshold) {
            log.warn("流程引擎数量超过{}, 当前最大阈值数量{}，尽可能进行扩容处理", size(), flowThreshold);
        }
        try {
            readyQueues.put(flow.ready());
        } catch (InterruptedException e) {
            log.error("addFlow error", e);
        }
    }

    private void check(Flow flow) {
        if (isExecuting(flow.getInstanceId())) {
            throw new UnsupportedOperationException("流程已经运行，无法重复执行");
        }
        if (flow.type() == FlowType.FULL || flow.type() == FlowType.PART || flow.type() == FlowType.PART_FROM_CACHED || flow.type() == FlowType.CYCLE_FULL_FLOW) {
            return;
        }
        throw new UnsupportedOperationException("建模主流程处理器只支持添加【分步流程、全流程、缓存执行流程】");
    }

    public void doStart() {
        // 检测流程是否执行
        startCheckFlow();
        // 执行流程
        startExecuteFlow();
        // 执行循环流程
        startExecuteCycleFlow();
        // 检测流程节点是否执行
        startCheckAlgorithmNode();
    }

    /**
     * 暂停正在执行的流程
     * @param flowInstanceId
     */
    public boolean pauseFlow(long flowInstanceId) {
        Flow doingFlow = flowPool.get(flowInstanceId);
        if (Objects.nonNull(doingFlow)) {
            doingFlow.pause();
            pendingFlows.put(flowInstanceId, doingFlow);
            return true;
        }
        return false;
    }

    /**
     * 继续流程
     * @param flowInstanceId
     * @return
     */
    public boolean goOnFlow(long flowInstanceId) {
        Flow doingFlow = pendingFlows.remove(flowInstanceId);
        if (Objects.nonNull(doingFlow)) {
            doingFlow.goOn();
            doingFlow.execute(executorService);
            return true;
        }
        return false;
    }

    /**
     *  停止正在执行的流程
     * @param flowInstanceId
     */
    public boolean stopFlow(long flowInstanceId) {
        Flow doingFlow = flowPool.get(flowInstanceId);
        if (Objects.nonNull(doingFlow)) {
            boolean flag = removeFlow(doingFlow);
            doingFlow.stop();
            log.info("停止流程{}成功", doingFlow.getInstanceId());
            return flag;
        }
        return false;
    }

    /**
     * 强制 停止节点
     * @param flowInstanceId
     * @param nodeId
     */
    public boolean stopNode(long flowInstanceId, long nodeId) {
        Flow doingFlow = flowPool.get(flowInstanceId);
        if (Objects.nonNull(doingFlow)) {
            boolean flag = doingFlow.stop(nodeId);
            doFinishFlow(doingFlow);
            return flag;
        }
        return false;
    }

    /**
     * 强制 停止至节点
     * @param flowInstanceId
     * @param nodeId
     */
    public Map<Long, Boolean> stopToNode(long flowInstanceId, long nodeId) {
        Flow doingFlow = flowPool.get(flowInstanceId);
        if (Objects.nonNull(doingFlow)) {
            Map<Long, Boolean> resultMap = doingFlow.stopToNode(nodeId);
            doFinishFlow(doingFlow);
            return resultMap;
        }
        return Maps.newHashMap();
    }

    /**
     * 强制 从某个节点开始停止
     * @param flowInstanceId
     * @param nodeId
     */
    public Map<Long, Boolean> stopFromNode(long flowInstanceId, long nodeId) {
        Flow doingFlow = flowPool.get(flowInstanceId);
        if (Objects.nonNull(doingFlow)) {
            Map<Long, Boolean> resultMap = doingFlow.stopFromNode(nodeId);
            doFinishFlow(doingFlow);
            return resultMap;
        }
        return Maps.newHashMap();
    }

    /**
     * 强制 停止节点
     * @param flowInstanceId
     * @param nodeIds
     */
    public Map<Long, Boolean> stopNode(long flowInstanceId, List<Long> nodeIds) {
        Flow doingFlow = flowPool.get(flowInstanceId);
        if (Objects.nonNull(doingFlow)) {
            Map<Long, Boolean> resultMap = doingFlow.stop(nodeIds);
            doFinishFlow(doingFlow);
            return resultMap;
        }
        return Maps.newHashMap();
    }

    @Override
    public boolean removeFlow(Flow flow) {
        idFlowPool.remove(flow.getFlowId());
        return flowPool.remove(flow.getInstanceId()) != null;
    }

    /**
     * 判断是否正在执行
     *
     * @param flowInstanceId
     * @return
     */
    public boolean isExecuting(long flowInstanceId) {
        Flow flow = flowPool.get(flowInstanceId);
        if (Objects.isNull(flow)) {
            return false;
        } else if (flow.isFinish() || flow.isFatal()){
            removeFlow(flow);
            return false;
        }
        return true;
    }

    /**
     * 判断是否正在执行
     *
     * @param flowId
     * @return
     */
    public boolean isExecutingForId(long flowId) {
        Flow flow = idFlowPool.get(flowId);
        if (Objects.isNull(flow)) {
            return false;
        } else if (flow.isFinish() || flow.isFatal()) {
            removeFlow(flow);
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
                    Flow flow = takeFlow();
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
        executorService.submit(() -> {
            while (true) {
                InferenceFlow flow = takeCycleFlow();
                if (Objects.isNull(flow)) {
                    sleep();
                    continue;
                }
                try {
                    boolean start = flow.loopStart(executorService);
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

    /**
     * 检查算法节点数据
     */
    private void startCheckAlgorithmNode() {
        log.info("执行检查流程节点状态任务");
        scheduledExecutorService.scheduleAtFixedRate(() -> {
            try {
                List<Flow> flows = new ArrayList<>(flowPool.values());
                for (Flow flow : flows) {
                    if (readyCycleQueues.contains(flow)) {
                        continue;
                    }
                    log.info("开始检测流程{}所有节点状态...", flow.getInstanceId());
                    if (!flow.checkFlowChainNode(nodeExecutingChecker)) {
                        flow.execute(executorService);
                        doFinishFlow(flow);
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
                List<Flow> flows = new ArrayList<>(flowPool.values());
                for (Flow flow : flows) {
                    if (readyCycleQueues.contains(flow)) {
                        continue;
                    }
                    if (doFinishFlow(flow)) {
                        log.info("检测到流程实例【{}】已经完成或者异常无法继续执行，从流程池进行清除", flow.getInstanceId());
                    }
                }
                log.info("建模主流程池现有流程数量：{}", flowPool.size());
            } catch (Exception exception) {
                log.error("检测流程出现异常", exception);
            }
        }, checkInterval, checkInterval, TimeUnit.SECONDS);
    }

    private boolean submitFlow(Flow flow) {
        flowPool.put(flow.getInstanceId(), flow);
        idFlowPool.put(flow.getFlowId(), flow);
        // 全流程自动执行
        try {
            return flow.start(executorService);
        } catch (Exception exception) {
            log.error("submitFlow error", exception);
            return false;
        }
    }

    private Flow takeFlow() {
        Flow flow = null;
        try {
            flow = readyQueues.take();
        } catch (InterruptedException e) {
            log.error("take flow error", e);
        }
        return flow;
    }

    private InferenceFlow takeCycleFlow() {
        InferenceFlow flow = null;
        try {
            flow = readyCycleQueues.take();
        } catch (InterruptedException e) {
            log.error("take flow error", e);
        }
        return flow;
    }

    @Override
    public boolean doConsume(Long projectId, Long flowId, Integer flowEventLoopType, Long flowInstanceId, Long parentNodeInstanceId, Long nodeId, Long nodeInstanceId, Integer status, String msg, String warning, JSONObject result) {
        if (parentNodeInstanceId != DEFAULT_PARENT_INSTANCE_ID) {
            log.warn("FlowEventLoop receive flow information by other server executed, flow is discard, flowInstanceId={}", flowInstanceId);
            return false;
        }
        Flow flow = flowPool.get(flowInstanceId);
        if (Objects.isNull(flow)) {
            log.warn("FlowEventLoop receive flow information by other server executed, flow is discard, flowInstanceId={}", flowInstanceId);
            return false;
        }
        ChainNode doneNode = flow.getChainNode(nodeId);
        flow.finishChainNode(doneNode, status, msg, warning, result);

        synchronized (flow) {
            if (flow.isFinish() || flow.isFatal()) {
                finishFlow(flow);
            } else if (flow.isPause()) {
                // NO-OP
            } else {
                flow.execute(executorService);
                // 调用过程中造成流程中断，直接结束
                if (flow.isFinish() || flow.isFatal()) {
                    finishFlow(flow);
                }
            }
        }
        return true;
    }

    private boolean doFinishFlow(Flow flow) {
        synchronized (flow) {
            if (flow.isFinish() || flow.isFatal()) {
                finishFlow(flow);
                return true;
            }
        }
        return false;
    }

    /**
     * 出现并发，进行检查（1： mq发起，2：检测线程发起）
     * @param flow
     */
    private void finishFlow(Flow flow) {
        if (!idFlowPool.containsKey(flow.getFlowId())) {
            return;
        }

        if (flow.type() == FlowType.FULL || flow.type() == FlowType.PART || flow.type() == FlowType.PART_FROM_CACHED) {
            flow.finish(executorService);
            removeFlow(flow);
            log.info("FlowEventLoop remove flowInstanceId={}", flow.getInstanceId());
        } else {
            CycleFullFlow cycleFullFlow = (CycleFullFlow) flow;
            if (!cycleFullFlow.isFinishCycle()) {
                if (!readyCycleQueues.contains(cycleFullFlow)) {
                    cycleFullFlow.loopFinish(executorService);
                    cycleFullFlow.clear();
                    readyCycleQueues.add((CycleFullFlow)cycleFullFlow.ready());
                }
            } else {
                cycleFullFlow.finish(executorService);
                removeFlow(cycleFullFlow);
                log.info("FlowEventLoop remove flowInstanceId={}", cycleFullFlow.getInstanceId());
            }
        }
    }

    private int size() {
        return flowPool.size() + readyQueues.size();
    }

    @Override
    public JSONObject getFlowSnapshot(Long flowInstanceId) {
        Flow flow = flowPool.get(flowInstanceId);
        return Objects.nonNull(flow) ? flow.getFlowSnapshot() : new JSONObject();
    }

    @Override
    public FlowEventLoopType type() {
        return FlowEventLoopType.NORMAL;
    }
}
