package com.ikas.ai.server.module.model.listener;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.server.module.model.service.ModelAppService;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 流程结束监听
 *
 * @author lv.yi
 */
@Component
@Slf4j
public class ModelFlowFinishListener {

    @Resource
    private ModelAppService modelAppService;

    /**
     * 接收消息 - com.ikas.ai.server.module.flow.listener.FlowFinishPushMqListener
     *
     * @param object 具体的消息体
     */
    @RabbitListener(queues = "${publish.flow.finish.topic}")
    private void onFinish(@Payload JSONObject object, Channel channel, Message message) {
        try {
            Long flowId = object.getLong("flowId");
            Long versionId = object.getLong("appId");
            Long instanceId = object.getLong("flowInstanceId");
            Integer status = object.getInteger("status");
            Date startTime = object.getDate("startTime");
            Date endTime = object.getDate("endTime");
            String cause = object.getString("cause");
            modelAppService.onFinish(flowId, versionId, instanceId, status, startTime, endTime, cause);
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
        } catch (Exception e) {
            log.error("Topic modeling.flow.finish Accept message {} error !!!", object, e);
            try {
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), true, true);
            } catch (Exception ignored) {
                log.error("Topic modeling.flow.finish Accept message nack error !!!", e);
            }
        }
    }
}
