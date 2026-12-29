package com.ikas.ai.resourcecenter.module.mete.message;

import cn.hutool.core.util.StrUtil;
import com.ikas.ai.resourcecenter.config.RabbitMQConfig;
import com.ikas.ai.resourcecenter.module.mete.service.DataPointService;
import com.rabbitmq.client.Channel;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * @desc: 测点业务消费者
 * @author: wx
 * @date: 2024/6/17 18:28
 * @version: V1.0
 */
@Component
@AllArgsConstructor
public class DatapointMessageConsumer {
    private static Logger logger = LoggerFactory.getLogger(DatapointMessageConsumer.class);

    private final DataPointService dataPointService;

    @RabbitListener(queues = RabbitMQConfig.DATAPOINT_CHECK_QUEUE)
    public void checkDatapoint(String message, @Header(AmqpHeaders.DELIVERY_TAG) long tag, Channel channel) throws IOException {
        try {
            logger.info("关联测点消息：{}", message);
            if (StrUtil.isNotBlank(message)) {
                Long meteId = Long.parseLong(message);
                dataPointService.updateDataPointDSState(meteId);
            }
        } catch (RuntimeException e) {
            logger.error("关联测点（{}）异常：{}", message, e.getMessage());
        }
        channel.basicAck(tag, false);
    }

}
