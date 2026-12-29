package com.ikas.ai.auth.config;

import com.ikas.ai.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.LdapContextSource;

import javax.annotation.Resource;
import javax.naming.Context;
import java.util.HashMap;
import java.util.Map;

/**
 * @Description: ldap配置
 * @Author: qi.yilai
 * @Date: 2024/6/27 15:31
 * @Version: 1.0.0
 **/
@EnableConfigurationProperties(value = {LdapProperties.class})
@Slf4j
@Configuration
public class LdapConfig {

    @Autowired
    private LdapProperties properties;

    @Bean
    public LdapTemplate createLdapTemplate() {
        if (!properties.getEnable()) {
            return new LdapTemplate();
        } else {
            try {
                LdapContextSource source = new LdapContextSource();
                source.setUserDn(properties.getUserName());
                source.setPassword(properties.getPassword());
                source.setBase(properties.getBase());
                source.setUrl(properties.getUrls());
                Map<String, Object> config = new HashMap<>();
                //  解决乱码
                config.put("java.naming.ldap.attributes.binary", "objectGUID");
                source.setBaseEnvironmentProperties(config);
                source.afterPropertiesSet();

                LdapTemplate template = new LdapTemplate(source);
                template.setIgnorePartialResultException(true);
                template.afterPropertiesSet();
                return template;
            } catch (Exception exception) {
                log.error("接LDAP失败，检查配置", exception);
                throw new BusinessException("连接LDAP失败，检查配置", exception);
            }
        }
    }
}
