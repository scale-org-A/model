//package com.ikas.ai.resourcecenter.test;
//
//import cn.hutool.core.util.StrUtil;
//import com.alibaba.fastjson.JSONObject;
//import com.ikas.ai.resourcecenter.module.intellimonitor.config.KafkaConfig;
//import com.ikas.ai.resourcecenter.module.intellimonitor.pojo.dto.GTMSConfig;
//import com.ikas.ai.resourcecenter.module.intellimonitor.util.MockUtil;
//import org.apache.kafka.clients.consumer.ConsumerRecord;
//import org.apache.kafka.clients.consumer.ConsumerRecords;
//import org.apache.kafka.clients.consumer.KafkaConsumer;
//import org.apache.kafka.clients.producer.KafkaProducer;
//import org.apache.kafka.clients.producer.Producer;
//import org.apache.kafka.clients.producer.ProducerConfig;
//import org.apache.kafka.clients.producer.ProducerRecord;
//
//import java.time.Duration;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.util.Arrays;
//import java.util.HashMap;
//import java.util.Map;
//import java.util.Properties;
//import java.util.concurrent.atomic.AtomicBoolean;
//
///**
// * @desc: TODO
// * @author: wx
// * @date: 2023/7/17 20:12
// * @version: V1.0
// */
//public class KafkaTest {
//    private static final String TOPIC_INPUT = "znjp724_sample_topic_input";
//    private static final String TOPIC_RESULT = "znjp724_sample_topic_result";
//    private static final AtomicBoolean shutdown = new AtomicBoolean(false);
//
//    public static void main(String[] args) throws InterruptedException {
//        String kafkaServers = "192.168.11.199:9092,192.168.11.200:9092,192.168.11.201:9092";
//        KafkaConfig config = new KafkaConfig();
//        Properties producerProperties = config.configProducer();
//        producerProperties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaServers);
//        Producer<String, String> producer = new KafkaProducer<>(producerProperties);
//        System.out.println("---------------------------------------------------");
//
//        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
//        GTMSConfig gtmsConfig = new GTMSConfig();
//        double baseline = 56.29202652;
//        LocalDateTime startTime = gtmsConfig.getStartTime();
//
//        Map<String, Object> msg = new HashMap<>();
//        msg.put("kks_code", "10MKA01CT301");
//        while (startTime.isBefore(gtmsConfig.getEndTime())) {
//            msg.put("collect_time", startTime.format(formatter));
//            msg.put("predict_value", MockUtil.flutter(baseline, 0.53));
//            String message = JSONObject.toJSONString(msg);
//            ProducerRecord<String, String> producerRecord = new ProducerRecord<>(TOPIC_RESULT, message);
//            producer.send(producerRecord, (metadata, exception) -> {
//                if (exception != null) {
//                    System.err.println("发送消息失败：" + exception.getMessage());
//
//                }
//            });
//            startTime = startTime.plusSeconds(10);
//        }
//        producer.close();
//
////        System.out.println("====================consumer=====================");
////        Thread thread = new Thread(() -> {
////            Properties consumerProperties = config.configConsumer();
////            consumerProperties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaServers);
////            try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(consumerProperties)) {
////                consumer.subscribe(Arrays.asList(TOPIC_RESULT, TOPIC_INPUT));
////                while (!shutdown.get()) {
////                    ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(1000));
////                    for (ConsumerRecord<String, String> record : records) {
////                        String value = record.value();
////                        if (StrUtil.isBlank(value)) {
////                            continue;
////                        }
////                        System.out.println(record.topic() + ": " + value);
////                    }
////                }
////            }
////        });
////        thread.start();
////        System.out.println("+++++++++++++++++++++++++++++++++++++++++++++++");
////        thread.join();
////        System.out.println("=====================end=====================");
//    }
//
//}
