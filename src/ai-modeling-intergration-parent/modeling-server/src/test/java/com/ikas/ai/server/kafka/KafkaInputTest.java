package com.ikas.ai.server.kafka;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @Description: kafka写入数据
 * @Author: qi.yilai
 * @Date: 2022/11/22 11:03
 * @Version: 1.0.0
 **/
@Slf4j
public class KafkaInputTest {
    private static final String HOST = "192.168.13.36:9092,192.168.13.37:9092,192.168.13.38:9092";
    private static final String TOPIC = "kafka_in";

    public KafkaProducer createProducer() {
        Map<String,Object> properties = new HashMap<>();
        //kafka一次拉取的缓存数据量默认16KB
        properties.put(ProducerConfig.BATCH_SIZE_CONFIG, 16384);
        properties.put(ProducerConfig.LINGER_MS_CONFIG, 1);
        //本地缓存大小默认32M
        properties.put(ProducerConfig.BUFFER_MEMORY_CONFIG, 33554432);
        //设置消息大小
        properties.put(ProducerConfig.MAX_REQUEST_SIZE_CONFIG, 23695150);
        //重试次数
        properties.put(ProducerConfig.RETRIES_CONFIG,"3");
        // 0 发送出去即成功 1 发送出去等待leader落盘后，认为成功 -1 认为在ISR集群中leader和follower同步完成为成功
        properties.put(ProducerConfig.ACKS_CONFIG,"-1");

        properties.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringSerializer");
        properties.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringSerializer");
        properties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, HOST);

        KafkaProducer producer = new KafkaProducer<String, String>(properties);
        log.info("create kafka Producer success");
        return producer;
    }

    @Test
    public void testPublish() throws InterruptedException {
        KafkaProducer<String, String> kafkaProducer = createProducer();
        int i = 0;
        while (true) {
            List<JSONObject> list = createData();
            list.stream().forEach(jsonObject -> {
                kafkaProducer.send(new ProducerRecord<>(TOPIC, null, jsonObject.toJSONString()));
            });
            i++;
            log.info("成功写入第{}批数据", i);
            Thread.sleep(3000);
        }
    }

    private List<JSONObject> createData() {
        List<JSONObject> datas = Lists.newArrayList();
        Random random = new Random();

        for (int i = 0; i < 10; i ++) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("时间", sdf.format(new Date()));
            jsonObject.put("燃机转速", random.nextInt(10));
            jsonObject.put("燃机负荷", random.nextFloat() * -1);
            jsonObject.put("压气机排气温度", random.nextFloat() * 30);
            jsonObject.put("转子冷却空气温度均值", random.nextFloat() * 30);
            jsonObject.put("CA冷却器进口给水压力", random.nextFloat() /100);
            jsonObject.put("TCA冷却器进口给水温度", random.nextFloat() * 30);
            jsonObject.put("TCA进口冷却水流量", 0);
            jsonObject.put("TCA出口给水压力", random.nextFloat()/100);
            jsonObject.put("TCA出口给水温度", random.nextFloat() * 30);
            datas.add(jsonObject);
        }
        return datas;
    }
}
