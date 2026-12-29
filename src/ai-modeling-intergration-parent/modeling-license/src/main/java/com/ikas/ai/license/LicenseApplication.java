package com.ikas.ai.license;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.core.env.Environment;

import java.net.InetAddress;

/**
 * @author: wang.qining
 * @date: 2024/11/4 10:19
 */
@EnableDiscoveryClient
@EnableFeignClients(basePackages = {"com.ikas.ai.common.feign"})
@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
public class LicenseApplication {
    private static Logger log = LoggerFactory.getLogger(LicenseApplication.class);

    public static void main(String[] args) throws Exception{
        ConfigurableApplicationContext application = SpringApplication.run(LicenseApplication.class, args);
        Environment env = application.getEnvironment();
        String ip = InetAddress.getLocalHost().getHostAddress();
        String port = env.getProperty("server.port");
        String property = env.getProperty("server.servlet.context-path");
        String path = property == null ? "" :  property;
        log.info(
                "\n\t" +
                        "----------------------------------------------------------\n\t" +
                        "LicenseApplication is running! Access URLs:\n\t" +
                        "Local: \t\thttp://localhost:" + port + path + "/\n\t" +
                        "External: \thttp://" + ip + ":" + port + path + "/\n\t" +
                        "------------------------------------------------------------ \n");
    }
}
