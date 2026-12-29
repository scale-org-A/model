package com.ikas.ai.common.schedule.prop;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "modeling.xxljob")
public class XxlJobProperties {

    //xxl-job地址
    private String adminAddresses;

    //应用名称
    private String appname;

    //ip地址
    private String ip;

    //端口号
    private int port;

    //token
    private String accessToken;

    //日志路径
    private String logPath;

    //日志存储天数
    private int logRetentionDays;

    //是否开启xxljob 默认不开启
    private Boolean enable = false;

}
