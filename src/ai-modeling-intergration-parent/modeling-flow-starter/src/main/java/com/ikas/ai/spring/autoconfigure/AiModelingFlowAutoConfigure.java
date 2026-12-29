package com.ikas.ai.spring.autoconfigure;

import com.ikas.ai.framework.flowLoop.impl.NormalFlowEventLoop;
import com.ikas.ai.framework.flowLoop.impl.PublishFlowEventLoop;
import com.ikas.ai.framework.flowLoop.impl.SubFlowEventLoop;
import com.ikas.ai.spring.properties.NormalFlowPropertiesConfig;
import com.ikas.ai.spring.properties.PublishFlowPropertiesConfig;
import com.ikas.ai.spring.properties.SubFlowPropertiesConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * @Description: 自动创建构建FlowEventLoop
 * @Author: qi.yilai
 * @Date: 2022/8/15 11:21
 * @Version: 1.0.0
 **/
@ConditionalOnProperty(name = "ikas.auto.createFlowEventLoop", havingValue = "true")
@EnableConfigurationProperties(value = {NormalFlowPropertiesConfig.class, PublishFlowPropertiesConfig.class, SubFlowPropertiesConfig.class})
@Slf4j
public class AiModelingFlowAutoConfigure {

    @Autowired
    private NormalFlowPropertiesConfig normalFlowPropertiesConfig;

    @Autowired
    private PublishFlowPropertiesConfig publishFlowPropertiesConfig;

    @Autowired
    private SubFlowPropertiesConfig subFlowPropertiesConfig;

    /**
     * 建模使用
     * @return
     */
    @Bean
    public NormalFlowEventLoop createModelingFlowEventLoop() {
        if (StringUtils.isEmpty(normalFlowPropertiesConfig.getFlowInvokeHost())) {
            throw new IllegalArgumentException("flowInvokeHost is Empty");
        }
        NormalFlowEventLoop normalFlowEventLoop;
        if (normalFlowPropertiesConfig.getCoreSize() <= 0
                || normalFlowPropertiesConfig.getExecutorPoolSize() <= 0
                || normalFlowPropertiesConfig.getReadyThresholdSize() <= 0
                || normalFlowPropertiesConfig.getCheckInterval() <=0
                || normalFlowPropertiesConfig.getExecutorPoolSize() < normalFlowPropertiesConfig.getCoreSize()
                || normalFlowPropertiesConfig.getFlowThreshold() <= 0) {
            normalFlowEventLoop = new NormalFlowEventLoop(normalFlowPropertiesConfig.getFlowInvokeHost());
        } else {
            normalFlowEventLoop = new NormalFlowEventLoop(normalFlowPropertiesConfig.getCoreSize(), normalFlowPropertiesConfig.getExecutorPoolSize(), normalFlowPropertiesConfig.getCheckInterval(), normalFlowPropertiesConfig.getReadyThresholdSize(), normalFlowPropertiesConfig.getFlowInvokeHost(), normalFlowPropertiesConfig.getFlowThreshold());
        }
        log.info("create modeling FlowEventLoop success");
        normalFlowEventLoop.start();
        return normalFlowEventLoop;
    }

    /**
     * 发布使用
     * @return
     */
    @Bean
    public PublishFlowEventLoop createPublishFlowEventLoop() {
        if (StringUtils.isEmpty(publishFlowPropertiesConfig.getFlowInvokeHost())) {
            throw new IllegalArgumentException("flowInvokeHost is Empty");
        }
        PublishFlowEventLoop publishFlowEventLoop;
        if (publishFlowPropertiesConfig.getCoreSize() <= 0
                || publishFlowPropertiesConfig.getExecutorPoolSize() <= 0
                || publishFlowPropertiesConfig.getReadyThresholdSize() <= 0
                || publishFlowPropertiesConfig.getCheckInterval() <=0
                || publishFlowPropertiesConfig.getExecutorPoolSize() < publishFlowPropertiesConfig.getCoreSize()
                || publishFlowPropertiesConfig.getFlowThreshold() <= 0) {
            publishFlowEventLoop = new PublishFlowEventLoop(publishFlowPropertiesConfig.getFlowInvokeHost());
        } else {
            publishFlowEventLoop = new PublishFlowEventLoop(publishFlowPropertiesConfig.getCoreSize(), publishFlowPropertiesConfig.getExecutorPoolSize(), publishFlowPropertiesConfig.getCheckInterval(), publishFlowPropertiesConfig.getReadyThresholdSize(), publishFlowPropertiesConfig.getFlowInvokeHost(), publishFlowPropertiesConfig.getFlowThreshold());
        }
        log.info("create publish FlowEventLoop success");
        publishFlowEventLoop.start();
        return publishFlowEventLoop;
    }

    /**
     * 子流程使用
     * @return
     */
    @Bean
    public SubFlowEventLoop createSubFlowEventLoop() {
        if (StringUtils.isEmpty(subFlowPropertiesConfig.getFlowInvokeHost())) {
            throw new IllegalArgumentException("flowInvokeHost is Empty");
        }
        SubFlowEventLoop subFlowEventLoop;
        if (subFlowPropertiesConfig.getCoreSize() <= 0
                || subFlowPropertiesConfig.getExecutorPoolSize() <= 0
                || subFlowPropertiesConfig.getReadyThresholdSize() <= 0
                || subFlowPropertiesConfig.getCheckInterval() <=0
                || subFlowPropertiesConfig.getExecutorPoolSize() < subFlowPropertiesConfig.getCoreSize()
                || subFlowPropertiesConfig.getFlowThreshold() <= 0) {
            subFlowEventLoop = new SubFlowEventLoop(subFlowPropertiesConfig.getFlowInvokeHost());
        } else {
            subFlowEventLoop = new SubFlowEventLoop(subFlowPropertiesConfig.getCoreSize(), subFlowPropertiesConfig.getExecutorPoolSize(), subFlowPropertiesConfig.getCheckInterval(), subFlowPropertiesConfig.getReadyThresholdSize(), subFlowPropertiesConfig.getFlowInvokeHost(), subFlowPropertiesConfig.getFlowThreshold());
        }
        log.info("create SubFlowEventLoop success");
        subFlowEventLoop.start();
        return subFlowEventLoop;
    }

    @Bean(name = NormalFlowPropertiesConfig.RESULT_QUEUE)
    public Queue queue(){
        Queue queue = new Queue(NormalFlowPropertiesConfig.RESULT_QUEUE, true, false, false);
        log.info("队列：[{}]初始化成功................", queue.getName());
        return queue;
    }

    @Bean("flowExchange")
    public FanoutExchange fanoutExchange() {
        FanoutExchange fanoutExchange = new FanoutExchange(NormalFlowPropertiesConfig.RESULT_EXCHANGE);
        log.info("交换机：[{}]初始化成功................", fanoutExchange.getName());
        return fanoutExchange;
    }

    @Bean("flowBind")
    public Binding bindingQueue(@Qualifier(NormalFlowPropertiesConfig.RESULT_QUEUE) Queue queue, @Qualifier("flowExchange") FanoutExchange fanoutExchange) {
        Binding binding = BindingBuilder.bind(queue).to(fanoutExchange);
        log.info("消息队列：[{}] 成功绑定到交换机：[{}] ................",queue.getName(),fanoutExchange.getName());
        return binding;
    }

    @Bean(name = PublishFlowPropertiesConfig.RESULT_QUEUE_PUBLISH)
    public Queue publicQueue(){
        Queue queue = new Queue(PublishFlowPropertiesConfig.RESULT_QUEUE_PUBLISH, true, false, false);
        log.info("队列：[{}]初始化成功................", queue.getName());
        return queue;
    }

    @Bean("publishFlowExchange")
    public FanoutExchange publishFanoutExchange() {
        FanoutExchange fanoutExchange = new FanoutExchange(PublishFlowPropertiesConfig.RESULT_EXCHANGE_PUBLISH);
        log.info("交换机：[{}]初始化成功................", fanoutExchange.getName());
        return fanoutExchange;
    }

    @Bean("publishFlowBind")
    public Binding publishBindingQueue(@Qualifier(PublishFlowPropertiesConfig.RESULT_QUEUE_PUBLISH) Queue queue, @Qualifier("publishFlowExchange") FanoutExchange fanoutExchange) {
        Binding binding = BindingBuilder.bind(queue).to(fanoutExchange);
        log.info("消息队列：[{}] 成功绑定到交换机：[{}] ................",queue.getName(),fanoutExchange.getName());
        return binding;
    }


    @Bean(name = SubFlowPropertiesConfig.RESULT_QUEUE_SUB)
    public Queue subQueue(){
        Queue queue = new Queue(SubFlowPropertiesConfig.RESULT_QUEUE_SUB, true, false, false);
        log.info("队列：[{}]初始化成功................", queue.getName());
        return queue;
    }

    @Bean("subFlowExchange")
    public FanoutExchange subFanoutExchange() {
        FanoutExchange fanoutExchange = new FanoutExchange(SubFlowPropertiesConfig.RESULT_EXCHANGE_SUB);
        log.info("交换机：[{}]初始化成功................", fanoutExchange.getName());
        return fanoutExchange;
    }

    @Bean("subFlowBind")
    public Binding subBindingQueue(@Qualifier(SubFlowPropertiesConfig.RESULT_QUEUE_SUB) Queue queue, @Qualifier("subFlowExchange") FanoutExchange fanoutExchange) {
        Binding binding = BindingBuilder.bind(queue).to(fanoutExchange);
        log.info("消息队列：[{}] 成功绑定到交换机：[{}] ................",queue.getName(),fanoutExchange.getName());
        return binding;
    }
}
