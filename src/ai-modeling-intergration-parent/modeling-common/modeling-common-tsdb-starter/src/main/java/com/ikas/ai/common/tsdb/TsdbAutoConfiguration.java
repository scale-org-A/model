package com.ikas.ai.common.tsdb;

import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/7/3 11:26
 * @version: V1.0
 */
@EnableAutoConfiguration(exclude = {com.ikas.base.config.mybatisplus.MybatisPlusInterceptorConfig.class,
        com.ikas.base.config.redis.JedisConfig.class,
        com.ikas.base.config.redis.RedisConfig.class,
        com.ikas.base.config.JasyptConfig.class,
        com.ikas.base.config.swagger.Knife4jConfig.class,
        com.ikas.base.config.swagger.Knife4jMvcConfig.class,
        com.ikas.base.config.FastJsonWebMvcConfigurer.class})
@Configuration
@ComponentScan
public class TsdbAutoConfiguration {

}
