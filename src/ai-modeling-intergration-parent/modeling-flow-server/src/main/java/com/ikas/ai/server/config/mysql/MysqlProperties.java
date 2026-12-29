package com.ikas.ai.server.config.mysql;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @Description: 数据库配置
 * @Author: qi.yilai
 * @Date: 2023/1/11 16:08
 * @Version: 1.0.0
 **/
@Data
@ConfigurationProperties(prefix = "spring.mysql.datasource")
public class MysqlProperties {

    private String host;

    private String username;

    private String password;

    private String database;

    private Integer initSize = 20;

    private Integer minIdleSize = 10;

    private Integer maxActiveSize = 100;

    private Integer maxWait = 60000;
}
