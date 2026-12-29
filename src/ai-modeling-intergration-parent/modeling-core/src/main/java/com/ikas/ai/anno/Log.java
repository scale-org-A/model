package com.ikas.ai.anno;

import com.ikas.ai.enums.LogTypeEnum;

import java.lang.annotation.*;

/**
 * @version V1.0
 * @title: 日志注解
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {
    /**
     * 模块
     */
    String title() default "";

    /**
     * 功能点
     */
    String function() default "";

    /**
     * 内容描述
     * @return
     */
    String desc() default "";

    /**
     * 操作日志功能
     */
    LogTypeEnum logType() default LogTypeEnum.OTHER;


    /**
     * 请求参数
     */
    boolean requestParam() default true;

    String[] field() default "";

    String[] method() default "";

    Class<?>[] serviceClass() default Void.class;
    String[] paramExpression() default "";

    /**
     * 是否启用/禁用操作（默认false）
     */
    boolean enableOperation() default false;
}
