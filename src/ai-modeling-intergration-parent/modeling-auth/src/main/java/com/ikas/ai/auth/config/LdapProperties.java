package com.ikas.ai.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * @Description: ldap配置
 * @Author: qi.yilai
 * @Date: 2024/6/26 17:22
 * @Version: 1.0.0
 **/
@ConfigurationProperties(prefix = "modeling.auth.ldap")
@Data
public class LdapProperties {

    private Boolean enable = false;

    private String urls;

    private String base;

    private String userName;

    /**
     * Secret key是你账户的密码
     */
    private String password;

    private String userFilter;

    // 默认绑定的租户
    private Long tenantId;

    // 默认绑定的角色
    private Long roleId;
}
