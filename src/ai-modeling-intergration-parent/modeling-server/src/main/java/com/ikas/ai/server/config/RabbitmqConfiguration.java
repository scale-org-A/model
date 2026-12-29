package com.ikas.ai.server.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Description: rabbitmq 配置
 * @Author: qi.yilai
 * @Date: 2023/2/22 15:33
 * @Version: 1.0.0
 **/
@Configuration
@Slf4j
public class RabbitmqConfiguration {

    @Value("${publish.flow.finish.topic}")
    private String topic;


    @Value("${proc.async.delete.topic}")
    private String dropTopic;

    @Value("${proc.async.delete.exec.topic}")
    private String dropExecTopic;

    @Value("${app.usage.delete.topic}")
    private String dropModelAppUsageTopic;

    @Value("${publish.flow.finish.release.lock.topic}")
    private String releaseTopic;

    @Value("${publish.flow.finish.release.lock.exchange}")
    private String releaseExchange;

    @Bean("flowFinishQueue")
    public Queue queue(){
        Queue queue = new Queue(topic, true, false, false);
        log.info("队列：[{}]初始化成功................", queue.getName());
        return queue;
    }

    @Bean("flowDropClickhouseQueue")
    public Queue dropQueue(){
        Queue queue = new Queue(dropTopic, true, false, false);
        log.info("队列：[{}]初始化成功................", queue.getName());
        return queue;
    }

    @Bean("flowDropExecQueue")
    public Queue dropExecQueue(){
        Queue queue = new Queue(dropExecTopic, true, false, false);
        log.info("队列：[{}]初始化成功................", queue.getName());
        return queue;
    }

    @Bean("deleteModelAppUsageQueue")
    public Queue deleteModelAppUsageQueue(){
        Queue queue = new Queue(dropModelAppUsageTopic, true, false, false);
        log.info("队列：[{}]初始化成功................", queue.getName());
        return queue;
    }

    @Bean(name = "releaseLockQueue")
    public Queue newReleaseLockQueue(){
        Queue queue = new Queue(releaseTopic, true, false, false);
        log.info("队列：[{}]初始化成功................", queue.getName());
        return queue;
    }

    @Bean("releaseExchange")
    public FanoutExchange fanoutExchange() {
        FanoutExchange fanoutExchange = new FanoutExchange(releaseExchange);
        log.info("交换机：[{}]初始化成功................", fanoutExchange.getName());
        return fanoutExchange;
    }

    @Bean("releaseBind")
    public Binding bindingQueue(@Qualifier("releaseLockQueue") Queue queue, @Qualifier("releaseExchange") FanoutExchange fanoutExchange) {
        Binding binding = BindingBuilder.bind(queue).to(fanoutExchange);
        log.info("消息队列：[{}] 成功绑定到交换机：[{}] ................",queue.getName(),fanoutExchange.getName());
        return binding;
    }
}
