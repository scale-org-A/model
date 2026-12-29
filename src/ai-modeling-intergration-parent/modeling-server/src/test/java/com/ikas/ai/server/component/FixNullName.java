package com.ikas.ai.server.component;

import com.alibaba.druid.pool.DruidDataSource;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.util.List;
import java.util.Map;

/**
 * @author: xu.yi
 * @create time: 2023/11/27
 * @Description: TODO
 */
@Slf4j
public class FixNullName {
    private static final String DRIVER_CLASS_NAME = "com.mysql.cj.jdbc.Driver";
    private static final String TEST_HOST = "192.168.13.46:3306";
    private static final String DEV_HOST = "192.168.13.34:3306";
    private static final String DATABASE = "ai_model";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "iXnetCOM88";

    private static JdbcTemplate devJdbcTemplate;
    private static JdbcTemplate testJdbcTemplate;

    static {
        devJdbcTemplate = new JdbcTemplate(getDevDataSource());
        testJdbcTemplate = new JdbcTemplate(getTestDataSource());
    }

    @Test
    public void testRight(){
        Integer devCount = devJdbcTemplate.queryForObject("SELECT count(*) FROM t_model_proc_node_type", Integer.class);
        log.info("devCount:{}",devCount);
        Integer testCount = testJdbcTemplate.queryForObject("SELECT count(*) FROM t_model_proc_node_type", Integer.class);
        log.info("testCount:{}",testCount);
    }

    @Test
    public void fixName(){
        // 查询主机A中缺失type_name的记录
        String queryForMissingData = "SELECT id FROM t_model_proc_node_type WHERE type_name IS NULL";
        List<Map<String, Object>> missingData = devJdbcTemplate.queryForList(queryForMissingData);

        for (Map<String, Object> row : missingData) {
            Object id = row.get("id");

            // 使用相同的ID在主机B中查询type_name
            String queryForTypeName = "SELECT type_name FROM t_model_proc_node_type WHERE id = ?";
            String typeName = testJdbcTemplate.queryForObject(queryForTypeName, new Object[]{id}, String.class);

            if (typeName != null) {
                // 更新主机A中的记录
                String updateQuery = "UPDATE t_model_proc_node_type SET type_name = ? WHERE id = ?";
                devJdbcTemplate.update(updateQuery, typeName, id);
            }
        }
    }

    private static DataSource getDevDataSource(){
        DruidDataSource dataSource = new DruidDataSource();
        dataSource.setDriverClassName(DRIVER_CLASS_NAME);
        dataSource.setUrl("jdbc:mysql://" + DEV_HOST  +"/" + DATABASE + "?useUnicode=true&characterEncoding=UTF-8&useSSL=false&allowMultiQueries=true&zeroDateTimeBehavior=CONVERT_TO_NULL&serverTimezone=Asia/Shanghai&autoReconnect=true");
        dataSource.setPassword(PASSWORD);
        dataSource.setUsername(USERNAME);
        return dataSource;
    }

    private static DataSource getTestDataSource(){
        DruidDataSource dataSource = new DruidDataSource();
        dataSource.setDriverClassName(DRIVER_CLASS_NAME);
        dataSource.setUrl("jdbc:mysql://" + TEST_HOST  +"/" + DATABASE + "?useUnicode=true&characterEncoding=UTF-8&useSSL=false&allowMultiQueries=true&zeroDateTimeBehavior=CONVERT_TO_NULL&serverTimezone=Asia/Shanghai&autoReconnect=true");
        dataSource.setPassword(PASSWORD);
        dataSource.setUsername(USERNAME);
        return dataSource;
    }
}