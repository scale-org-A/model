package com.ikas.ai.gateway.enums;

/**
 * nocos配置方式枚举
 * @author dbh
 * @date: 2022/4/21 10:55
 */
public enum RouterDataTypeEnum {
    /**
     * 数据库加载路由配置
     */
    database,
    /**
     * 本地yml加载路由配置
     */
    yml,
    /**
     * nacos加载路由配置
     */
    nacos
}
