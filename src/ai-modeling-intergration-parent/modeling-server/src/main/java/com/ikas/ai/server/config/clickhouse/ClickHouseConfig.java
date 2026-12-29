package com.ikas.ai.server.config.clickhouse;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.logging.stdout.StdOutImpl;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import ru.yandex.clickhouse.BalancedClickhouseDataSource;

import javax.sql.DataSource;
import java.util.concurrent.TimeUnit;

/**
 * @Description: 配置clickhouse数据源
 * @Author: qi.yilai
 * @Date: 2023/1/11 15:58
 * @Version: 1.0.0
 **/
@EnableConfigurationProperties(value = {ClickHouseProperties.class})
@MapperScan(value = {"com.ikas.ai.server.module.*.clickHouseDao"}, sqlSessionFactoryRef = "ClickHouseSqlSessionFactory")
@Slf4j
@Configuration
public class ClickHouseConfig {

    @Autowired
    private ClickHouseProperties clickHouseProperties;

    private static final String MAPPER_LOCATION = "classpath:mybatis/clickhouse/mapper/**/*.xml";
    private static final String TYPE_ALIASES_PACKAGE = "com.ikas.ai.server.module.*.model";
    private static final String MAX_QUERY_SIZE = "?max_query_size=1073741824";


    /**
     * 创建CK数据源
     * @return
     */
    @Bean(name = "ClickHouseDataSource")
    public DataSource createMysqlDataSource() {
        ru.yandex.clickhouse.settings.ClickHouseProperties chProperties = new ru.yandex.clickhouse.settings.ClickHouseProperties();
        chProperties.setPassword(StringUtils.isEmpty(clickHouseProperties.getPassword()) ? null : clickHouseProperties.getPassword());
        chProperties.setUser(StringUtils.isEmpty(clickHouseProperties.getUsername()) ? null : clickHouseProperties.getUsername());

        //String url = "jdbc:clickhouse://" + "192.168.11.139:8123"  +"/" + "ai_model_dev";
        String url = "jdbc:clickhouse://" + clickHouseProperties.getHost()  +"/" + clickHouseProperties.getDatabase() + MAX_QUERY_SIZE;
        BalancedClickhouseDataSource dataSource = new BalancedClickhouseDataSource(url, chProperties).scheduleActualization(5000, TimeUnit.MILLISECONDS);

        // 配置HikariCP连接池
        HikariConfig config = new HikariConfig();
        config.setDataSource(dataSource);
        config.setMaximumPoolSize(30); // 可根据需要调整
        config.setMinimumIdle(10); // 可根据需要调整
        config.setIdleTimeout(30000); // 可根据需要调整
        config.setMaxLifetime(1800000); // 可根据需要调整
        config.setConnectionTimeout(30000); // 可根据需要调整

        HikariDataSource hikariDataSource = new HikariDataSource(config);
        log.info("初始化clickhouse数据源成功");
        return hikariDataSource;
    }

    /**
     * 创建session factory
     *
     * @param dataSource
     * @return
     * @throws Exception
     */
    @Bean(name = "ClickHouseSqlSessionFactory")
    public SqlSessionFactory sqlSessionFactory(@Qualifier("ClickHouseDataSource") DataSource dataSource) throws Exception {
        final MybatisSqlSessionFactoryBean sessionFactory = new MybatisSqlSessionFactoryBean();
        sessionFactory.setDataSource(dataSource);
        sessionFactory.setTypeAliasesPackage(TYPE_ALIASES_PACKAGE);
        sessionFactory.setConfiguration(createConfiguration());
        sessionFactory.setPlugins(mybatisPlusInterceptor());
        org.springframework.core.io.Resource[] resources = new PathMatchingResourcePatternResolver().getResources(MAPPER_LOCATION);
        sessionFactory.setMapperLocations(resources);
        return sessionFactory.getObject();
    }

    /**
     * 创建 mybatis配置
     * @return
     */
    private MybatisConfiguration createConfiguration() {
        MybatisConfiguration mybatisConfiguration = new MybatisConfiguration();
        mybatisConfiguration.setMapUnderscoreToCamelCase(true);
        mybatisConfiguration.setCallSettersOnNulls(true);
        mybatisConfiguration.setLogImpl(StdOutImpl.class);

        GlobalConfig globalConfig = new GlobalConfig();
        GlobalConfig.DbConfig dbConfig = new GlobalConfig.DbConfig();
        dbConfig.setIdType(IdType.AUTO);
        globalConfig.setDbConfig(dbConfig);
        GlobalConfigUtils.setGlobalConfig(mybatisConfiguration, globalConfig);

        return mybatisConfiguration;
    }

    @Bean("ClickHouseSqlSessionTemplate")
    public SqlSessionTemplate sqlSessionTemplate(@Qualifier("ClickHouseSqlSessionFactory")SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }

    private MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 开启乐观锁
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
        return interceptor;
    }
}
