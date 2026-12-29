package com.ikas.ai.framework.event.listener;

/**
 * @Description: 消费mq消息
 * @Author: qi.yilai
 * @Date: 2022/8/12 14:27
 * @Version: 1.0.0
 **/
public interface MessageQueueListener<M> {

    /**
     * 触发消费事件
     *
     * @param message
     * @return
     */
    boolean onConsume(M message);
}
