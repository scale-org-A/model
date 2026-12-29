package com.ikas.ai.server.module.flow.service;

import com.ikas.ai.server.module.flow.model.ModelProcLog;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

/**
 * @author: xu.yi
 * @create time: 2023/9/15
 * @Description: TODO
 */
@SpringBootTest
public class ModelProcLogServiceTest {
    private final long procInstanceId=1702556738886578177L;

    @Autowired
    private ModelProcLogService modelProcLogService;

    @Test
    public void testGetLogs(){
        List<ModelProcLog> modelProcLog = modelProcLogService.getModelProcLog(procInstanceId, 0);
        System.out.println(modelProcLog);
    }


}