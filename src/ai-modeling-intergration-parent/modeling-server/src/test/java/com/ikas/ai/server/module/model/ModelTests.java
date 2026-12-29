package com.ikas.ai.server.module.model;

import com.ikas.ai.server.module.model.model.ModelApp;
import com.ikas.ai.server.module.model.service.ModelAppService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;

@SpringBootTest
@Transactional
public class ModelTests {

    @Resource
    private ModelAppService modelAppService;

    @Test
    public void errorEx() {
        ModelApp app = new ModelApp();
        app.setName("name");
        app.setDesc("desc");
        app.setCreator(1L);
        app.setCreateTime(new Date());
        app.setProjectId(1L);
        app.setFlowId(1L);
        app.setVersionId(1L);
        app.setType(1);
        modelAppService.save(app);

        try {
            app.setId(null);
            modelAppService.save(app);
        } catch (DuplicateKeyException ignored) {
        }
    }
}
