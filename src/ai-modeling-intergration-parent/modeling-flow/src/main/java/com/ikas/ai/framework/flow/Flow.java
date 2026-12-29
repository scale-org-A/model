package com.ikas.ai.framework.flow;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.enums.CalculateType;
import com.ikas.ai.framework.enums.FlowStatus;
import com.ikas.ai.framework.event.listener.FlowListener;
import com.ikas.ai.framework.flow.http.NodeExecutingChecker;
import com.ikas.ai.framework.flowLoop.FlowEventLoop;
import com.ikas.ai.framework.node.ChainNode;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutorService;

/**
 * @Description: 流程接口
 * @Author: qi.yilai
 * @Date: 2022/9/28 18:38
 * @Version: 1.0.0
 **/
public interface Flow {

    /**
     * 流程归属于节点实例， 主流程-1
     */
    Long DEFAULT_PARENT_INSTANCE_ID = -1l;

    /**
     * 默认应用id -1
     */
    Long DEFAULT_APP_ID = -1l;

    Long getProjectId();
    /**
     * 准备工作
     *
     * @return
     */
    Flow ready();
    /**
     * 根据id获取节点
     *
     * @param nodeId
     * @return
     */
    ChainNode getChainNode(Long nodeId);

    /**
     * 获取所有的节点
     * @return
     */
    Map<Long, ChainNode>  getChainNodeMap();

    /**
     * 启动流程
     *
     * @param executorService
     */
    boolean start(ExecutorService executorService);

    /**
     * 停止流程
     */
    void stop();

    /**
     * 指定原因终止
     *
     * @param cause
     * @return
     */
    boolean stopChainNode(ChainNode chainNode, String cause);

    /**
     * 暂停某个节点执行
     * @param nodeId
     */
    boolean stop(Long nodeId);

    /**
     * 停止到某个节点
     * @param nodeId
     */
    Map<Long, Boolean> stopToNode(Long nodeId);

    /**
     * 从某个节点停止
     */
    Map<Long, Boolean> stopFromNode(Long nodeId);

    /**
     * 同时停止多个节点
     * @param nodeIds
     * @return
     */
    Map<Long, Boolean> stop(List<Long> nodeIds);

    /**
     * 暂停流程
     */
    void pause();

    /**
     * 继续流程
     */
    void goOn();

    /**
     * 执行流程下一步
     * @param executorService
     */
    void execute(ExecutorService executorService);

    /**
     * 获取实例id
     * @return
     */
    Long getInstanceId();

    /**
     * 获取appid
     *
     * @return
     */
    Long appId();

    /**
     * 归属于节点实例
     *
     * @return
     */
    default Long getOwnerNodeInstanceId() {
        return DEFAULT_PARENT_INSTANCE_ID;
    };

    /**
     * 获取流程id
     * @return
     */
    Long getFlowId();

    /**
     * 检测流程节点状态
     * @param nodeExecutingChecker
     */
    boolean checkFlowChainNode(NodeExecutingChecker nodeExecutingChecker);

    /**
     * 完成流程操作
     */
    void finish(ExecutorService executorService);

    /**
     * 是否完成
     * @return
     */
    boolean isFinish();

    /**
     * 是否成功
     * @return
     */
    boolean isSuccess();

    /**
     * 是否完成
     * @return
     */
    boolean isStop();

    /**
     * 是否故障
     * @return
     */
    boolean isFatal();

    /**
     * 流程类型
     * @return
     */
    FlowType type();

    /**
     * 节点完成回调
     *
     * @param doneNode
     * @param status
     * @param msg
     * @param result
     */
    void finishChainNode(ChainNode doneNode, Integer status, String msg, String warning, JSONObject result);

    /**
     * 是否暂停
     * @return
     */
    boolean isPause();

    /**
     * 获取流程状态
     * @return
     */
    FlowStatus getStatus();

    /**
     * 流程名称
     * @return
     */
    String getName();

    /**
     * 错误
     * @return
     */
    int errorSize();

    /**
     * 开始时间
     * @return
     */
    long getStartTime();

    /**
     * 结束时间
     * @return
     */
    long getEndTime();

    /**
     * 添加 listener
     * @param flowListener
     */
    void addListener(FlowListener flowListener);

    /**
     * 设置开始节点
     * @param startNodes
     */
    void setStartNodes(List<ChainNode> startNodes);

    /**
     * 设置结束节点
     * @param endNodes
     */
    void setEndNodes(List<ChainNode> endNodes);

    /**
     * 设置所有节点
     * @param chainNodeMap
     */
    void setChainNodeMap(Map<Long, ChainNode> chainNodeMap);

    /**
     * 附加数据
     * @param attachment
     */
    void attach(Object attachment);

    /**
     * 获取附加数据
     */
    Object getAttach();

    /**
     * 开始节点
     * @return
     */
    List<ChainNode> startNodes();

    /**
     * 结束节点
     *
     * @return
     */
    List<ChainNode> endNodes();

    /**
     * 包装流程处理器
     *
     * @param flowEventLoop
     */
    void setFlowEventLoop(FlowEventLoop flowEventLoop);

    /**
     * 获取流程所属的流程处理器
     *
     * @return
     */
    FlowEventLoop getFlowEventLoop();

    /**
     * 查找正在执行的节点
     * @param nodeId
     * @return
     */
    Optional<ChainNode> findDoingNode(Long nodeId);

    /**
     * 获取所有的子流程
     *
     * @return
     */
    List<SubFlow> getSubFlows();

    /**
     * 获取租户id
     *
     * @return
     */
    Long tenantId();

    /**
     * 获取失败原因
     *
     * @return
     */
    String getCause();

    /**
     * 获取算法详细报错
     *
     * @return
     */
    List<String> getCaseDetails();

    /**
     * 流程参数
     *
     * @return
     */
    Map<String, Object> globalProperties();

    /**
     * 获取流程快照
     *
     * @return
     */
    JSONObject getFlowSnapshot();

    /**
     * 获取循环次数
     *
     * @return
     */
    default Integer runningCycleTimes() {
        return 1;
    }

    /**
     * 获取计算类型
     * @return
     */
    default CalculateType calculateType() {return CalculateType.SPARK;}

    /**
     * 获取准备就绪节点
     *
     * @return
     */
    List<ChainNode> currentNodes();

    /**
     * 获取正在执行的节点
     *
     * @return
     */
    List<ChainNode> doingNodes();
}
