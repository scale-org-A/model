package com.ikas.ai.server.module.dataprovider.jdbc;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.pool.DruidDataSourceFactory;
import com.ikas.ai.common.dataprovider.jdbc.JdbcProperties;
import com.ikas.ai.server.module.dataprovider.service.impl.JdbcDataProviderService;
import lombok.extern.slf4j.Slf4j;

import javax.sql.DataSource;
import java.util.Properties;

@Slf4j
public class DataSourceFactoryDruidImpl implements DataSourceFactory<DruidDataSource> {

    @Override
    public DruidDataSource createDataSource(JdbcProperties jdbcProperties) throws Exception {
        Properties properties = configDataSource(jdbcProperties);
        DruidDataSource druidDataSource = (DruidDataSource) DruidDataSourceFactory.createDataSource(properties);
        druidDataSource.setBreakAfterAcquireFailure(true);
        druidDataSource.setConnectionErrorRetryAttempts(0);
        log.info("druid data source created ({})", druidDataSource.getName());
        return druidDataSource;
    }

    @Override
    public void destroy(DataSource dataSource) {
        ((DruidDataSource) dataSource).close();
    }

    private Properties configDataSource(JdbcProperties properties) {
        Properties pro = new Properties();
        //connect params
        pro.setProperty(DruidDataSourceFactory.PROP_DRIVERCLASSNAME, properties.getDriverClass());
        if(properties.getUrl().indexOf("?") == -1 && properties.getDbType().equalsIgnoreCase("mysql")) {
            pro.setProperty(DruidDataSourceFactory.PROP_URL, properties.getUrl() + "?useUnicode=true&characterEncoding=UTF-8&useSSL=false&allowMultiQueries=true&zeroDateTimeBehavior=CONVERT_TO_NULL&serverTimezone=Asia/Shanghai");
        } else {
            pro.setProperty(DruidDataSourceFactory.PROP_URL, properties.getUrl());
        }
        if (properties.getUser() != null) {
            pro.setProperty(DruidDataSourceFactory.PROP_USERNAME, properties.getUser());
        }
        if (properties.getPassword() != null) {
            pro.setProperty(DruidDataSourceFactory.PROP_PASSWORD, properties.getPassword());
        }
        // 初始化时建立物理连接的个数
        pro.setProperty(DruidDataSourceFactory.PROP_INITIALSIZE, "5");
        // 最小连接池数量
        pro.setProperty(DruidDataSourceFactory.PROP_MINIDLE, "5");
        // 最大连接池数量
        pro.setProperty(DruidDataSourceFactory.PROP_MAXACTIVE, "50");
        // 获取连接时最大等待时间，单位毫秒
        pro.setProperty(DruidDataSourceFactory.PROP_MAXWAIT, JdbcDataProviderService.DEFAULT_MAX_WAIT.toString());
        // 检测连接的间隔时间，单位毫秒
        pro.setProperty(DruidDataSourceFactory.PROP_TIMEBETWEENEVICTIONRUNSMILLIS, "60000");
        // 等待时间
        pro.setProperty(DruidDataSourceFactory.PROP_MAXWAIT, "60000");
        // wall:防御sql注入  stat:监控统计
        pro.setProperty(DruidDataSourceFactory.PROP_FILTERS, "wall,stat");

        System.setProperty("druid.mysql.usePingMethod", "false");
        //opt config
        if(properties.getProperties() != null) {
            pro.putAll(properties.getProperties());
        }
        return pro;
    }
}
