package com.ikas.ai.server.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.hadoop.fs.FileSystem;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

/**
 * hadoop hdfs 参数配置
 *
 * @author hu.bowei@ikasinfo.com
 */
@Configuration
@ConfigurationProperties(prefix = "hdfs")
@Slf4j
public class HadoopHDFSConfig {

    private static String HDFS_URL = "fs.defaultFS";
    private static String HDFS_NAME = "hdfsName";

    /**
     * 从配置文件中读取的look开头的数据
     * 注意：名称必须与配置文件中保持一致
     */
    private Map<String, String> configMap = new HashMap<>();

    public Map<String, String> getConfigMap() {
        return configMap;
    }

    public void setConfigMap(Map<String, String> configMap) {
        this.configMap = configMap;
    }


    /**
     * hadoop hdfs 配置参数对象
     *
     * @return
     */
    @Bean
    public org.apache.hadoop.conf.Configuration getConfiguration() {
        org.apache.hadoop.conf.Configuration configuration = new org.apache.hadoop.conf.Configuration();
        log.info("hdfs-configMap:{}", configMap);
        configMap.forEach((k, v) -> {
            configuration.set(k, v);
        });
        return configuration;
    }


    /**
     * hadoop filesystem 文件系统
     *
     * @return
     */
    @Bean
    public FileSystem getFileSystem() {
        FileSystem fileSystem = null;
        try {
            fileSystem = FileSystem.get(new URI(configMap.get(HDFS_URL)), getConfiguration(), configMap.get(HDFS_NAME));
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        return fileSystem;
    }


    public String getHdfsUrl() {
        return configMap.get(HDFS_URL);
    }


}