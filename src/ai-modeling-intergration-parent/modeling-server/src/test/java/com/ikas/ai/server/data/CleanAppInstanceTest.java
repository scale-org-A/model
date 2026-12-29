package com.ikas.ai.server.data;

import com.ikas.ai.server.module.flow.service.ModelProcInstanceService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @Description: 测试定时清除流程实例
 * @Author: qi.yilai
 * @Date: 2024/6/21 17:01
 * @Version: 1.0.0
 **/
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
public class CleanAppInstanceTest {

    @Autowired
    private ModelProcInstanceService modelProcInstanceService;

    @Test
    public void testCleanAppInstance() {
        modelProcInstanceService.cleanupAppInstance();
    }
}
