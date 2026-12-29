package com.ikas.ai.resourcecenter.module.datasource.handler.jdbc;

import org.springframework.stereotype.Component;

/**
 * @desc: 默认数据库 Handler
 * @author: wx
 * @date: 2023/9/11 17:53
 * @version: V1.0
 */
@Component
public class JDBCSupportHandler extends AbstractJDBCHandler {

    @Override
    public String support() {
        return "JDBC";
    }
}
