package com.ikas.ai.server.module.dataprovider.jdbc;

import com.ikas.ai.common.dataprovider.jdbc.JdbcProperties;

import javax.sql.DataSource;

public interface DataSourceFactory<T extends DataSource> {

    T createDataSource(JdbcProperties jdbcProperties) throws Exception;

    void destroy(DataSource dataSource);

}