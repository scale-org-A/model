package com.ikas.ai.resourcecenter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.net.InetAddress;
import java.util.Date;

/**
 * @author: wang.qining
 * @date: 2023/6/20 10:20
 */
@EnableAsync
@EnableTransactionManagement
@SpringBootApplication
@EnableDiscoveryClient
@EnableScheduling
@ComponentScan(value = {"com.ikas.ai.*"})
@EnableAspectJAutoProxy(exposeProxy = true)
@EnableFeignClients(basePackages = {"com.ikas.ai.common.feign"})
public class ResourceCenterApplication {
    private static Logger log = LoggerFactory.getLogger(ResourceCenterApplication.class);

    @SuppressWarnings("all")
    public static void main(String[] args) throws Exception {
        ConfigurableApplicationContext application = SpringApplication.run(ResourceCenterApplication.class, args);
        Environment env = application.getEnvironment();
        String ip = InetAddress.getLocalHost().getHostAddress();
        String port = env.getProperty("server.port");
        String property = env.getProperty("server.servlet.context-path");
        String path = property == null ? "" : property;
        String version = getConfig("app.version");
        log.info(
                "\n\t" +
                        "----------------------------------------------------------\n\t" +
                        "Application resource-center is running! Access URLs:\n\t" +
                        "Local: \t\thttp://localhost:" + port + path + "/\n\t" +
                        "External: \thttp://" + ip + ":" + port + path + "/\n\t" +
                        "Version: \t" + version + "/\n\t" +
                        "Date : \t" + new Date() + "/\n\t" +
                        "------------------------------------------------------------ \n");
    }

    /**
     * 从Nacos中获取配置信息
     *
     * @param key
     * @return
     */
    private static String getConfig(String key) {
        ApplicationContext applicationContext = AppContextHelper.getContext();
        String property = applicationContext.getEnvironment().getProperty(key);
        return property;
    }
}
