package com.ikas.ai.framework.flowLoop;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.enums.FlowEventLoopType;
import com.ikas.ai.framework.flow.Flow;

import java.util.List;
import java.util.Map;

/**
 * @Description: 流程处理器
 *
 * @Author: qi.yilai
 * @Date: 2023/7/7 10:15
 * @Version: 1.0.0
 **/
public interface FlowEventLoop {

    long DEFAULT_PARENT_INSTANCE_ID = -1;

    /**
     * 添加流程
     *
     * @param flow
     */
    void addFlow(Flow flow);

    /**
     * 启动流程处理器
     */
    void start();

    /**
     * 移除流程
     *
     * @param flow
     * @return
     */
    boolean removeFlow(Flow flow);

    /**
     * 获取流程快照
     *
     * @param flowInstanceId
     * @return
     */
    JSONObject getFlowSnapshot(Long flowInstanceId);

    /**
     * 流程处理器类型
     *
     * @return
     */
    FlowEventLoopType type();

    /**
     * 推送本地算法完成的消息
     *
     * @param flowId
     * @param flowType
     * @param flowInstanceId
     * @param nodeId
     * @param projectId
     * @param nodeInstanceId
     * @param parentNodeInstanceId
     * @param status
     * @param message
     * @param warning
     * @param result
     */
    void put(long flowId,  int flowType, long flowInstanceId, long nodeId, long projectId, long nodeInstanceId, long parentNodeInstanceId, Integer status, String message, String warning, JSONObject result);
}
