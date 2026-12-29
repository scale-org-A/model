package com.ikas.ai.gateway.handler;


import com.ikas.ai.gateway.base.AbstractMap;

/**
 * @Description: 自定义消息监听
 * @author: dbh
 * @date: 2020/01/01 16:02
 */
public interface RedisListenerHandler {
    /**
     * 接受消息
     *
     * @param message
     */
    void onMessage(AbstractMap message);

}
