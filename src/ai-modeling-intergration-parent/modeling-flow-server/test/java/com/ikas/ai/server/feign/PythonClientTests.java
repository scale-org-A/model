package com.ikas.ai.server.feign;

import com.alibaba.fastjson.JSONObject;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

@SpringBootTest
public class PythonClientTests {

    @Resource
    private RabbitTemplate rabbitTemplate;

    @Test
    public void test() {
        JSONObject object = new JSONObject();
        object.put("1", 1);
        rabbitTemplate.convertAndSend("ly.test.flow", object);
    }
}
