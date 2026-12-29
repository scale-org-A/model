package com.ikas.ai.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * 放行表配置
 * @author dbh
 */
@Data
@Configuration
@RefreshScope
@ConfigurationProperties(prefix = "ignore.tables")
public class IgnoreTablesProperties {
    /**
     * 不需要被mybatis拦截器拦截追截tenant_id的表集合
     */
    private List<String> whites = new ArrayList<>();

}
