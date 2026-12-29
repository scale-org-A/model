package com.ikas.ai.framework.node;

import com.ikas.ai.framework.flow.SubFlow;
import com.ikas.ai.framework.flowLoop.FlowEventLoop;

/**
 * @ClassName: SubNode
 * @description: 子流程节点
 * @author: qi.yilai
 * @create: 2025-02-28 17:38
 */
public interface SubNode {

    /**
     * 获取所属子流程
     *
     * @return
     */
    SubFlow getSubFlow();

    /**
     * 获取绑定的流程处理器
     * @return
     */
    FlowEventLoop getBindFlowEventLoop();
}