package com.ikas.ai.server.module;

import com.ikas.ai.server.module.flow.model.ModelProcLog;
import com.ikas.ai.server.module.flow.service.ModelProcLogService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @author: xu.yi
 * @create time: 2023/9/6
 * @Description: TODO
 */
@SpringBootTest
public class ClickhouseDaoTest {
    @Autowired
    private ModelProcLogService modelProcLogService;

    /**
     * 测试插入数据到ModelProcLog
     */
    @Test
    public void testInsert() {
        ModelProcLog modelProcLog = new ModelProcLog();
        modelProcLog.setModelProcInstanceId(719943817974391743L);
        modelProcLog.setModelProcDefId(2L);
        byte flow_type = 1;
        modelProcLog.setType(flow_type);
        modelProcLog.setLog("test");
        modelProcLogService.save(modelProcLog);
    }

}