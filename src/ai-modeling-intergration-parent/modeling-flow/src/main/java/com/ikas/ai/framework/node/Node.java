package com.ikas.ai.framework.node;


import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.enums.AlgorithmType;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeLine;
import com.ikas.ai.framework.model.NodePropertiesContainer;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @Description: 执行流的节点
 * @Author: qi.yilai
 * @Date: 2022/6/23 11:43
 * @Version: 1.0.0
 **/
public interface Node<R> {

    /**
     * 工程id
     * @return
     */
    long projectId();

    /**
     * 流程id
     * @return
     */
    long flowId();

    /**
     * 获取所属的流程
     *
     * @return
     */
    Flow owner();

    /**
     * 流程实例id
     * @return
     */
    long flowInstanceId();

    /**
     * node id
     * @return
     */
    long nodeId();

    /**
     * 节点实例id
     * @return
     */
    long instanceId();

    /**
     * 父节点实例
     *
     * @return
     */
    long parentInstanceId();

    /**
     * 节点名称
     * @return
     */
    String name();

    /**
     * 调用参数
     * @return
     */
    JSONObject invokeParams();

    /**
     * 节点结果
     * @return
     */
    R result();

    /**
     * 结果输出的 集合名称
     * @return
     */
    Collection<String> resultCollections();

    /**
     * 执行的异常
     * @return
     */
    String exception();

    /**
     * 执行的告警
     * @return
     */
    String waring();

    /**
     * 执行节点逻辑
     *
     * @return boolean
     */
    boolean execute();

    /**
     * 开始执行时间
     * @return
     */
    long startTime();

    /**
     * 执行结束时间
     * @return
     */
    long endTime();

    /**
     * 算法返回结果调用
     *
     * @param statusCode
     * @param message
     * @param result
     */
    Map<FlowDirection, Boolean> finish(Integer statusCode, String message, String warning, R result);

    /**
     * 节点类型
     *
     * @return
     */
    NodeType type();

    /**
     * 当前节点的状态
     *
     * @return
     */
    AlgorithmNodeStatus status();

    /**
     * 设置状态
     */
    void setStatus(AlgorithmNodeStatus status);

    /**
     * 设置previous
     *
     * @param result
     */
    void setPreviousResult(R result);

    /**
     * 设置结果
     * @param result
     */
    void setResult(R result);

    /**
     * 获取缓存状态
     * @return
     */
    Byte cache();

    /**
     * 设置缓存状态
     *
     * @param cache
     */
    void setCache(Byte cache);

    /**
     * 清空算法状态
     */
    void clear();

    /**
     * 流程算法节点流出处理
     *
     * @param outFlowDirection
     * @param jsonObject
     */
    default void handlerOutFlowDirection(FlowDirection outFlowDirection, JSONObject jsonObject) {
    }

    /**
     * 流程算法节点流入处理
     * @param inFlowDirection
     * @param jsonObject
     */
    default void handlerInFlowDirection(FlowDirection inFlowDirection, JSONObject jsonObject) {
    }

    /**
     * 处理流程节点之间连线绑定值
     *
     * @param nodeLine
     * @param jsonObject
     */
    default void handlerNodeLineAttach(NodeLine nodeLine, JSONObject jsonObject) {}

    /**
     * 算法类型
     *
     * @return
     */
    default  AlgorithmType algorithmType() {
        return AlgorithmType.ASYNC;
    }

    /**
     * 设置所属的节点链
     * @param chainNode
     */
    void setOwnerChainNode(ChainNode chainNode);

    /**
     * 获取节点的生成的流程参数
     * @return
     */
    JSONObject props();

    /**
     * 设置流程参数表达式
     * @param propExpressions
     */
    void setPropExpressions(List<String> propExpressions);

    /**
     * 设置流程参数
     *
     * @param props
     */
    void setProps(JSONObject props);

    void setNodePropertiesContainer(NodePropertiesContainer nodePropertiesContainer);

    /**
     * 获取NodePropertiesContainer
     *
     * @return
     */
    NodePropertiesContainer getNodePropertiesContainer();

    /**
     * 获取节点快照
     *
     * @return
     */
    JSONObject getNodeSnapshot();

    /**
     * 更新流程参数
     *
     * @param props
     */
    void updateNodePropertiesContainer(JSONObject props);
}
