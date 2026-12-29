package com.ikas.ai.framework.flowLoop;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.enums.FlowEventLoopType;
import com.ikas.ai.framework.event.listener.AbstractMessageQueueListener;
import com.ikas.ai.framework.flow.Flow;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;

/**
 * @Description: flowEventLoop抽象，处理本地事件
 * @Author: qi.yilai
 * @Date: 2023/7/14 14:08
 * @Version: 1.0.0
 **/
@Slf4j
public abstract class AbstractLocalFlowEventLoop extends AbstractMessageQueueListener implements FlowEventLoop {

    // 默认本地算法完成队列10000
    private static final int DEFAULT_QUEUE_CAPACITY_THRESHOLD = 10000;

    private ArrayBlockingQueue<JSONObject> localFinishedEventQueue = new ArrayBlockingQueue<>(DEFAULT_QUEUE_CAPACITY_THRESHOLD);

    // 处理本地完成事件
    private void handleLocalEvent() {
        for (; ;) {
            JSONObject jsonObject;
            try {
                jsonObject = localFinishedEventQueue.take();
                if (Objects.nonNull(jsonObject)) {
                    onConsume(jsonObject);
                }
            } catch (InterruptedException e) {
                log.error("读取queue异常", e);
            }
        }
    }

    private void addFlowBefore(Flow flow) {
        flow.setFlowEventLoop(this);
    }

    @Override
    public void addFlow(Flow flow) {
        addFlowBefore(flow);
        doAddFlow(flow);
    }

    @Override
    public void start() {
        doStart();
        new Thread(() -> {
            handleLocalEvent();
        }).start();
    }

    public abstract void doStart();

    public abstract void doAddFlow(Flow flow);

    /**
     *  推送mq消息，伪装为rabbitmq算法完成的消息
     */
    @Override
    public void put(long flowId, int flowEventLoopType, long flowInstanceId, long nodeId, long projectId, long nodeInstanceId, long parentNodeInstanceId, Integer status, String message, String warning, JSONObject result) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(FLOW_ID, flowId);
        jsonObject.put(FLOW_EVENT_LOOP_TYPE, flowEventLoopType);
        jsonObject.put(FLOW_INSTANCE_ID, flowInstanceId);
        jsonObject.put(NODE_ID, nodeId);
        jsonObject.put(PROJECT_ID, projectId);
        jsonObject.put(NODE_INSTANCE_ID, nodeInstanceId);
        jsonObject.put(PARENT_NODE_INSTANCE_ID, parentNodeInstanceId);
        jsonObject.put(STATUS, status);
        jsonObject.put(MESSAGE, message);
        jsonObject.put(WARNING, warning);
        jsonObject.put(RESULT, result);

        try {
            localFinishedEventQueue.put(jsonObject);
        } catch (InterruptedException e) {
            log.error("put队列失败", e);
        }
    }
}
