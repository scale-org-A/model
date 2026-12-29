package com.ikas.ai.common.miniIO.config;

import com.ikas.ai.common.miniIO.MyMinioClient;
import io.minio.MinioClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import javax.annotation.Resource;

@EnableConfigurationProperties(MinioProperties.class)
public class MinioConfiguration {

    @Resource
    private MinioProperties minioProperties;

    @Bean
    public MyMinioClient myMinioClient() {
        MinioClient minioClient = MinioClient.builder()
                .endpoint(minioProperties.getUrl())
                .credentials(minioProperties.getAccesskey(), minioProperties.getSecretkey())
                .build();
        return new MyMinioClient(minioClient, minioProperties);
    }
}
