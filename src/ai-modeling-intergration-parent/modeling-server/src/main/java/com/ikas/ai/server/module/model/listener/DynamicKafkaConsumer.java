package com.ikas.ai.server.module.model.listener;

import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * @author: xu.yi
 * @create time: 2023/11/17
 * @Description: TODO
 */
@Slf4j
@Component
public class DynamicKafkaConsumer {

    /**
     * @description: 创建消费者
     * 参数配置： 每次拉取 一条 最新的 消息，消费者组id为随机分配
     * @param bootstrapServers
     * @param groupId
     * @param topic
     */
    public KafkaConsumer<String, String>  createConsumer(String bootstrapServers, String groupId, String topic) {
        // 创建消费者配置
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId + "_" + UUID.randomUUID());
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);

        // 明确设置字符编码为UTF-8
        props.put("key.deserializer.encoding", "UTF-8");
        props.put("value.deserializer.encoding", "UTF-8");

        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,"latest");
        props.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 1);


        // 创建KafkaConsumer
        KafkaConsumer<String, String> kafkaConsumer = new KafkaConsumer<>(props);

        kafkaConsumer.subscribe(Lists.newArrayList(topic));
        return kafkaConsumer;

    }


}

