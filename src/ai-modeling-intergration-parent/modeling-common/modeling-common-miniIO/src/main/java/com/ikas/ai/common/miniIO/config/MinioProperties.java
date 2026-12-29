package com.ikas.ai.common.miniIO.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;

/**
 * @Description: MinioProperties
 * minio配置类
 */
@Getter
@Setter
@RefreshScope
@ConfigurationProperties(prefix = "minio")
public class MinioProperties {

    private String url;

    private String accesskey;

    private String secretkey;

    private String bucket = "ikas-files";

    //临时bucket用于存放分片数
    private String tmpBucket = "ikas-files-temp";

}

