package com.ikas.ai.auth.condition;

import com.ikas.ai.common.utils.PropertiesUtil;
import com.ikas.ai.common.utils.StringUtil;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;

/**
 * 微服务环境加载条件
 * @author: jeecg-boot
 */
public class SpringCloudCondition implements Condition {

    /**
     * 微服务读取配置文件属性 服务地址
     */
    String CLOUD_SERVER_KEY = "spring.cloud.nacos.server-addr";

    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        PropertiesUtil.readProperties("bootstrap.properties");
        String key = PropertiesUtil.getProperty(CLOUD_SERVER_KEY);
        //如果没有服务注册发现的配置 说明是单体应用
        if(StringUtil.isBlank(key)){
            return false;
        }
        return true;
    }
}