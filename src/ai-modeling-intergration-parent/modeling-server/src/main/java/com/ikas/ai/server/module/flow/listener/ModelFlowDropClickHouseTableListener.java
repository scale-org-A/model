package com.ikas.ai.server.module.flow.listener;

import com.alibaba.fastjson.JSON;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.server.module.data.constants.DataSetConstants;
import com.ikas.ai.server.module.data.service.ClickHouseService;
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
public class ModelFlowDropClickHouseTableListener {

    @Resource
    private ClickHouseService clickHouseService;

    /**
     * @param content 具体的消息体
     */
    @RabbitListener(queues = "${proc.async.delete.topic}")
    private void onFinish(@Payload String content, Channel channel, Message message) {
        try {
            List<String> collectionList = JSON.parseArray(content, String.class);
            collectionList.forEach(collection -> {
                clickHouseService.dropTable(collection, DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
                clickHouseService.dropTable(collection, DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
                String columnsKey = String.format(DataSetConstants.DATASET_CLICKHOUSE_COLUMNS, collection);
                String countKey = String.format(DataSetConstants.CLICKHOUSE_MAX_ID_COLLECTION, collection);
                RedisUtil.del(columnsKey, countKey);
                int slot = collection.indexOf(DataSetConstants.DISTRIBUTE_TABLE_NAME_SUFFIX);
                if (slot > 0) {
                    String localTable = collection.substring(0, slot);
                    clickHouseService.dropTable(localTable, DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
                }
            });
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
        } catch (Exception e) {
            log.error("ModelFlowDropClickHouseTableListener handler content {} error !", content, e);
            try {
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), true, true);
            } catch (Exception ignored) {
                log.error("Topic [proc.async.delete.topic] Accept message nack error !!!", e);
            }
        }
    }
}
