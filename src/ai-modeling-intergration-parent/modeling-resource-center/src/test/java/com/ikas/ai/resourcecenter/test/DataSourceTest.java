package com.ikas.ai.resourcecenter.test;

import cn.hutool.db.Entity;
import cn.hutool.db.handler.EntityListHandler;
import cn.hutool.db.sql.SqlExecutor;
import com.alibaba.fastjson.JSON;
import com.ikas.ai.resourcecenter.module.datasource.service.DataSourceService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.util.CollectionUtils;

import java.sql.Connection;
import java.util.List;

/**
 * @Classname DataSourceTest
 * @Description TODO
 * @Version 1.0.0
 * @Date 2023/7/20 20:54
 * @Created by chen.junhong
 */
@SpringBootTest
@RunWith(SpringRunner.class)
@ActiveProfiles("dev")
public class DataSourceTest {

    @Autowired
    DataSourceService dataSourceService;

    @Test
    public void test(){
        Connection connection = null;
        try {
            connection = dataSourceService.getConnectionById(1681851069890646019L);
            String sql = "select * from ds_file_data01_local";
            List<Entity> entityList = SqlExecutor.query(connection, sql, new EntityListHandler());
            if (!CollectionUtils.isEmpty(entityList)) {
                for (Entity entity : entityList) {
                    System.out.println(JSON.toJSONString(entity));
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }
}
