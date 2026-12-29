package com.ikas.ai.resourcecenter.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @desc: RabbitMQ 配置
 * @author: wx
 * @date: 2024/6/17 16:34
 * @version: V1.0
 */
@Configuration
public class RabbitMQConfig {

    public static final String DATAPOINT_CHECK_QUEUE = "datapointCheckQueue";
    public static final String DATAPOINT_CHECK_EXCHANGE = "datapointCheckExchange";

    @Bean
    public Queue datapointCheckQueue() {
        return new Queue(DATAPOINT_CHECK_QUEUE, true, false, false);
    }

    @Bean
    public DirectExchange datapointCheckExchange() {
        return new DirectExchange(DATAPOINT_CHECK_EXCHANGE, true, false);
    }

    @Bean
    public Binding datapointMQBinding() {
        return new Binding(DATAPOINT_CHECK_QUEUE, Binding.DestinationType.QUEUE, DATAPOINT_CHECK_EXCHANGE, DATAPOINT_CHECK_QUEUE, null);
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jackson2JsonMessageConverter());
        return rabbitTemplate;
    }

}
