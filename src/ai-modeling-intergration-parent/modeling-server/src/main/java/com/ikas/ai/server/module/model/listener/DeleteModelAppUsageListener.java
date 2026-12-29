package com.ikas.ai.server.module.model.listener;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ikas.ai.server.module.data.constants.DataSetConstants;
import com.ikas.ai.server.module.data.service.ClickHouseService;
import com.ikas.ai.server.module.model.dao.ModelAppUsageDao;
import com.ikas.ai.server.module.model.model.ModelAppUsage;
import com.ikas.ai.server.module.model.service.ModelAppUsageService;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 删除流程，异步监听删除clickhouse 表
 *
 * @author qi.yilai
 */
@Component
@Slf4j
public class DeleteModelAppUsageListener {

    @Resource
    private ModelAppUsageDao modelAppUsageDao;

    /**
     * @param content 具体的消息体
     */
    @RabbitListener(queues = "${app.usage.delete.topic}")
    private void onFinish(@Payload String content, Channel channel, Message message) {
        try {
            List<Long> appIds = JSON.parseArray(content, Long.class);
            for (Long appId : appIds) {
                while (true) {
                    long count = modelAppUsageDao.deleteModelAppUsage(appId);
                    if (count <= 0) {
                        break;
                    }
                }
                log.info("delete model app usage success, appId: {}", appId);
            }
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
        } catch (Exception e) {
            log.error("v handler content {} error !", content, e);
            try {
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), true, true);
            } catch (Exception ignored) {
                log.error("Topic [app.usage.delete.topic] Accept message nack error !!!", e);
            }
        }
    }
}
