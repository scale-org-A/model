package com.ikas.ai.server.config.clickhouse;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @Description: mysql数据库配置类
 * @Author: qi.yilai
 * @Date: 2023/1/11 16:08
 * @Version: 1.0.0
 **/
@Data
@ConfigurationProperties(prefix = "spring.clickhouse.datasource")
public class ClickHouseProperties {

    private String host;

    private String username;

    private String password;

    private String database;

    private String cluster;
}
