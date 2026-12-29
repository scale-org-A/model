package com.ikas.ai.framework.flowLoop.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.ikas.ai.framework.enums.FlowEventLoopType;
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
 * @Description: 发布流程执行EventLoop
 *
 *  1. 提交流程不直接提交给线程池，主要是避免提交过多造成线程池直接拒绝，使用阻塞队列限制，如果超过容量，直接阻塞（使用阻塞替代拒绝）
 *     (1): 阻塞队列采用 ArrayBlockingQueue， 消费者数量 50 ({@link #DEFAULT_MAX_START_FLOW_EXECUTORS}, 可能存在唤醒风暴和锁过度竞争), 支持同时 50个应用启动
 *     (2): 阻塞队列容量1024， 超过容量，提交流程的线程会自动阻塞，形成背压机制（Automatic Back Pressure）
 *     (3): 推理流程消费者是10 {@link #DEFAULT_MAX_START_REFER_FLOW_EXECUTORS}，支持同事启动10个推理流程
 *  2. 流程引擎属于IO密集型操作，大部分操作都是http调用，大部分涉及到网络IO等待， 所以特性如下：
 *     （1） 核心线程数=cpu核心数量 * 2， 其实可以设置到更大
 *     （2） 虽然线程数非常大，但是大部分执行的任务都在等待算法（http接口）返回数据，也就是说大部分时间线程其实都是wait状态， 并不会涉及到过多的线程上下文切换
 *
 *
 * @Author: qi.yilai
 * @Date: 2022/8/11 19:10
 * @Version: 1.0.0
 **/
@Slf4j
public class PublishFlowEventLoop extends AbstractLocalFlowEventLoop {
    private static final int READY_THRESHOLD_SIZE = 1024;
    private static final int AVAILABLE_PROCESSORS = Runtime.getRuntime().availableProcessors() * 2;
    private static final int DEFAULT_MIN_CORE_SIZE = 200;
    private static final int DEFAULT_MAX_POOL_SIZE = 300;
    private static final int DEFAULT_CORE_SIZE = AVAILABLE_PROCESSORS < DEFAULT_MIN_CORE_SIZE ? DEFAULT_MIN_CORE_SIZE : AVAILABLE_PROCESSORS;
    private static final int DEFAULT_POOL_SIZE = DEFAULT_CORE_SIZE > DEFAULT_MAX_POOL_SIZE ? DEFAULT_CORE_SIZE : DEFAULT_MAX_POOL_SIZE;
    private static final int DEFAULT_KEEP_ALIVE = 30;
    private static final int DEFAULT_BLOCKING_CAPACITY = 1024;
    private static final int DEFAULT_CHECK_INTERVAL = 30;
    private static final int DEFAULT_FLOW_CAPACITY_THRESHOLD = 10000;
    private static final int DEFAULT_MAX_START_FLOW_EXECUTORS = 50;
    private static final int DEFAULT_MAX_START_REFER_FLOW_EXECUTORS = 10;

    private int checkInterval;
    private NodeExecutingChecker nodeExecutingChecker;
    // 阻塞队列缓冲区
    private BlockingQueue<Flow> readyQueues;
    // 执行调用flow线程池
    private ExecutorService executorService;
    // flow pool缓存池（流程实例 -> 流程）
    private Map<Long, Flow> flowPool = Maps.newConcurrentMap();
    // 定时检查flow状态
    private ScheduledExecutorService scheduledExecutorService = Executors.newScheduledThreadPool(3);
    // 挂起暂停的流程
    private Map<Long, Flow> pendingFlows = Maps.newConcurrentMap();
    // 推理流程集合
    private BlockingQueue<InferenceFlow> readyInferQueues =  Queues.newArrayBlockingQueue(DEFAULT_BLOCKING_CAPACITY);
    // 流程引擎限制最大流程数量
    private int flowThreshold;
    // 线程池总数
    private int executorPoolSize;

    public PublishFlowEventLoop(int coreSize, int executorPoolSize, int checkInterval, int readyThresholdSize, String flowInvokeHost, int flowThreshold) {
        this.checkInterval = checkInterval;
        this.readyQueues = Queues.newArrayBlockingQueue(readyThresholdSize);
        this.executorPoolSize = executorPoolSize;
        this.executorService = new ThreadPoolExecutor(coreSize, executorPoolSize, DEFAULT_KEEP_ALIVE, TimeUnit.SECONDS, new ArrayBlockingQueue(DEFAULT_BLOCKING_CAPACITY));
        this.nodeExecutingChecker = new NodeExecutingChecker(flowInvokeHost);
        this.flowThreshold = flowThreshold;
    }

    public PublishFlowEventLoop(String flowInvokeHost) {
        this(DEFAULT_CORE_SIZE, DEFAULT_POOL_SIZE, DEFAULT_CHECK_INTERVAL,READY_THRESHOLD_SIZE, flowInvokeHost, DEFAULT_FLOW_CAPACITY_THRESHOLD);
    }

    public void doAddFlow(Flow flow) {
        check(flow);
        if (size() > flowThreshold) {
            log.warn("流程引擎数量超过{}, 当前最大阈值数量{}，尽可能进行扩容处理", size(), flowThreshold);
        }
        try {
            readyQueues.put(flow.ready());
            log.info("doAddFlow {} success", flow.getInstanceId());
        } catch (InterruptedException e) {
            log.error("addFlow error", e);
        }
    }

    private void check(Flow flow) {
        if (flow.type() == FlowType.BATCH_FULL_FLOW || flow.type() == FlowType.SYNC_FULL_FLOW || flow.type() == FlowType.INFERENCE) {
            return;
        }
        throw new UnsupportedOperationException("建模流程处理器只支持添加【全流程、推理流程】");
    }

    public void doStart() {
        // 检测流程是否执行
        startCheckFlow();
        // 执行流程
        startExecuteFlow();
        // 检测流程节点是否执行
        startCheckAlgorithmNode();
        // 执行推理流程
        startExecuteInferFlow();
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
        return true;
    }

    @Override
    public boolean removeFlow(Flow flow) {
        return flowPool.remove(flow.getInstanceId()) != null;
    }

    /**
     * 判断是否正在执行
     *
     * @param flowInstanceId
     * @return
     */
    public boolean isExecuting(long flowInstanceId) {
        return flowPool.containsKey(flowInstanceId);
    }

    /**
     * 获取所有的正在运行的流程实例
     *
     * @return
     */
    public List<Long> getAllExecuting() {
        return new ArrayList<>(flowPool.keySet());
    }

    private int getReadyConsumerNumber() {
        // 分配总线程 20%线程作为队列消费者（提升同步应用性能）
        int nThreads = executorPoolSize / 5;
        if (nThreads > DEFAULT_MAX_START_FLOW_EXECUTORS) {
            nThreads = DEFAULT_MAX_START_FLOW_EXECUTORS;
        }
        if (nThreads < 1) {
            nThreads = 1;
        }
        return nThreads;
    }

    private void startExecuteFlow() {
        // 分配多个阻塞队列消费者
        for (int i = 0 ; i < getReadyConsumerNumber(); i ++) {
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

    private int getReferConsumerNumber() {
        // 分配总线程 5%线程作为队列消费者（提升流处理能力）
        int nThreads = executorPoolSize / 20;
        if (nThreads > DEFAULT_MAX_START_REFER_FLOW_EXECUTORS) {
            nThreads = DEFAULT_MAX_START_REFER_FLOW_EXECUTORS;
        }
        if (nThreads < 1) {
            nThreads = 1;
        }
        return nThreads;
    }

    private void startExecuteInferFlow() {
        for (int i = 0; i < getReferConsumerNumber(); i ++) {
            executorService.submit(() -> {
                while (true) {
                    InferenceFlow flow = takeInferFlow();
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
                    synchronized (flow) {
                        if (readyInferQueues.contains(flow)) {
                            continue;
                        }
                        log.info("开始检测流程{}所有节点状态...", flow.getInstanceId());
                        if (!flow.checkFlowChainNode(nodeExecutingChecker)) {
                            flow.execute(executorService);
                            if (flow.isFinish() || flow.isFatal()) {
                                log.info("检测到流程实例【{}】已经完成或者异常无法继续执行，从流程池进行清除", flow.getInstanceId());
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
                List<Flow> flows = new ArrayList<>(flowPool.values());
                for (Flow flow : flows) {
                    synchronized (flow) {
                        if (readyInferQueues.contains(flow)) {
                            continue;
                        }
                        if (flow.isFinish() || flow.isFatal()) {
                            log.info("检测到流程实例【{}】已经完成或者异常无法继续执行，从流程池进行清除", flow.getInstanceId());
                            finishFlow(flow);
                        }
                    }
                }
                log.info("发布流程池现有流程数量：{}", flowPool.size());
            } catch (Exception exception) {
                log.error("检测流程出现异常", exception);
            }
        }, checkInterval, checkInterval, TimeUnit.SECONDS);
    }

    private boolean submitFlow(Flow flow) {
        flowPool.put(flow.getInstanceId(), flow);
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
            log.info("takeFlow {} success", flow.getInstanceId());
        } catch (InterruptedException e) {
            log.error("take flow error", e);
        }
        return flow;
    }

    private InferenceFlow takeInferFlow() {
        InferenceFlow flow = null;
        try {
            flow = readyInferQueues.take();
        } catch (InterruptedException e) {
            log.error("take flow error", e);
        }
        return flow;
    }

    @Override
    public boolean doConsume(Long projectId, Long flowId, Integer flowEventLoopType, Long flowInstanceId, Long parentNodeInstanceId, Long nodeId, Long nodeInstanceId, Integer status, String msg, String warning, JSONObject result) {
        if (parentNodeInstanceId != DEFAULT_PARENT_INSTANCE_ID) {
            log.warn("PublishFlowEventLoop receive flow information by other server executed, flow is discard, flowInstanceId={}", flowInstanceId);
            return false;
        }
        Flow flow = flowPool.get(flowInstanceId);
        if (Objects.isNull(flow)) {
            log.warn("PublishFlowEventLoop receive flow information by other server executed, flow is discard, flowInstanceId={}", flowInstanceId);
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

    /**
     * 出现并发，进行检查（1： mq发起，2：检测线程发起）
     * @param flow
     */
    private void finishFlow(Flow flow) {
        if (!flowPool.containsKey(flow.getInstanceId())) {
            return;
        }
        if (flow.type() == FlowType.BATCH_FULL_FLOW || flow.type() == FlowType.SYNC_FULL_FLOW) {
            flow.finish(executorService);
            removeFlow(flow);
            log.info("PublishFlowEventLoop remove flowInstanceId={}", flow.getInstanceId());
        } else {
            flow.finish(executorService);
            if (!readyInferQueues.contains(flow)) {
                ((InferenceFlow) flow).clear();
                readyInferQueues.add((InferenceFlow) flow.ready());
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
        return FlowEventLoopType.PUBLISH;
    }
}
