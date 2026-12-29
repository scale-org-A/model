package com.ikas.ai.server.module;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.ikas.ai.server.module.flow.dao.ModelAppDao;
import com.ikas.ai.server.module.flow.model.ModelApp;
import com.ikas.ai.server.module.model.dao.ModelDao;
import com.ikas.ai.server.module.model.model.entity.Model;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @author: xu.yi
 * @create time: 2023/8/14
 * @Description: 雪花算法id自动生成测试
 */
@SpringBootTest
public class SnowIdTest {
    @Autowired
    private ModelDao modelDao;
    @Autowired
    private ModelAppDao modelAppDao;

    /**
     * @Description: Model 测试雪花算法id自动生成
     */
    @Test
    public void testSnowId() {
        //生成Meodel对象
        Model model = new Model();
        model.setName("testSnowId5");
        model.setTenantId(999999L);

        modelDao.insert(model);
        System.out.println(model.getId());
    }

    /**
     * @Description: ModelApp 测试雪花算法id自动生成
     */
    @Test
    public void testSnowId2() {
        //生成MeodelApp对象
        ModelApp modelApp1 = new ModelApp();
        modelApp1.setName("testSnowId22");
        modelApp1.setProjectId(1l);
        modelApp1.setFlowId(22l);
        modelApp1.setVersionId(666l);
        modelAppDao.insert(modelApp1);
        System.out.println(modelApp1.getId());

        ModelApp modelApp2 = new ModelApp();
        BeanUtil.copyProperties(modelApp1, modelApp2,new CopyOptions().setIgnoreProperties("id"));
        modelApp2.setName("testSnowId222");
        modelApp2.setVersionId(888l);
        modelAppDao.insert(modelApp2);
        System.out.println(modelApp2.getId());

    }


}
