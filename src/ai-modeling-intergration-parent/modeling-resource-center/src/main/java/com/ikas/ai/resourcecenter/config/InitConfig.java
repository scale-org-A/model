package com.ikas.ai.resourcecenter.config;

import com.ikas.ai.resourcecenter.module.datasource.dao.DataSourceDAO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.Resource;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/9/12 17:15
 * @version: V1.0
 */
@Configuration
public class InitConfig {

    @Resource
    private DataSourceDAO dataSourceDAO;

    @Value("${mete.generate.dataset.clickhouse.datasource.name:10000}")
    private long innerCHDSId;

    @Bean("clickhouseDS")
    public DataSource clickhouseDataSource() {
        return dataSourceDAO.selectById(innerCHDSId);
    }

}
