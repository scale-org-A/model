package com.ikas.ai.spring.autoconfigure;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.framework.flowLoop.impl.PublishFlowEventLoop;
import com.ikas.ai.spring.properties.NormalFlowPropertiesConfig;
import com.ikas.ai.spring.properties.PublishFlowPropertiesConfig;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Objects;

/**
 * @Description: 注册rabbmit mq topic
 * @Author: qi.yilai
 * @Date: 2022/8/16 10:31
 * @Version: 1.0.0
 **/
@Slf4j
@Component
public class RabbitMqPublishRegisterService {

    @Autowired
    private PublishFlowEventLoop publishFlowEventLoop;

    @RabbitListener(bindings = @QueueBinding(value = @Queue(), exchange = @Exchange(value = PublishFlowPropertiesConfig.RESULT_EXCHANGE_PUBLISH, type = ExchangeTypes.FANOUT)))
    public void registerMqListener(String msg, Channel channel, Message message) {
        JSONObject msgObject = null;
        try {
            msgObject = JSON.parseObject(msg);
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
        } catch (Exception e) {
            log.error("消费消息异常", e);
            try {
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
            } catch (IOException ex) {
                log.error("消息提交异常", ex);
            }
        }
        if (Objects.isNull(msgObject)) {
            return;
        }
        publishFlowEventLoop.onConsume(msgObject);
    }
}
