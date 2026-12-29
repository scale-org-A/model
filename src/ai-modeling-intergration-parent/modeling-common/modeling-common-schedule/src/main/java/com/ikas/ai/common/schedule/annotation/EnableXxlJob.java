package com.ikas.ai.common.schedule.annotation;

import com.ikas.ai.common.schedule.config.XxlJobConfiguration;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * @author dbh
 * @desc 启用xxl-job注解 当引用xxl-job时注入application启动类上
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
@Import({XxlJobConfiguration.class})
public @interface EnableXxlJob {

}
