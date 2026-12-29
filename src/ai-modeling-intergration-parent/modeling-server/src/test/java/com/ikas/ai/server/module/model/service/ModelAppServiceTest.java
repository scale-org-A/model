package com.ikas.ai.server.module.model.service;

import com.google.common.collect.Lists;
import com.ikas.ai.server.module.model.model.dto.ModelAppConfig;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;

@RunWith(SpringRunner.class)
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Slf4j
class ModelAppServiceTest {

    @Autowired
    private ModelAppService modelAppService;

    @Test
    void updateModelAppConfigBatch() {

        List<ModelAppConfig> appConfig = Lists.newArrayList();
        ModelAppConfig app = new ModelAppConfig();
        app.setId(7361763287L);
        app.setConfigJson("\"{\\\"actuator\\\":\\\"5\\\",\\\"diskSize\\\":\\\"100\\\",\\\"sparkCpu\\\":\\\"2-4\\\",\\\"qps\\\":\\\"100\\\",\\\"executeCpu\\\":\\\"2-4\\\",\\\"type\\\":\\\"appMax\\\"}\"");

        appConfig.add(app);
        int row = modelAppService.getBaseMapper().updateModelAppConfigBatch(appConfig);
        Assert.assertTrue(row > 0);
    }


    @Test
    void updateIsOfficial() {
        long id = 7361763287L;
        boolean isOfficial = true;
        long row = modelAppService.getBaseMapper().updateIsOfficial(id, isOfficial);
        int row2 = modelAppService.updateIsOfficial(id, isOfficial);
        Assert.assertTrue(row > 0);
        Assert.assertTrue(row2 > 0);
    }

}