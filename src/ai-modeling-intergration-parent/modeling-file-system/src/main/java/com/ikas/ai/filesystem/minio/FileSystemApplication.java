package com.ikas.ai.filesystem.minio;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

import java.net.InetAddress;

@Slf4j
@SpringBootApplication
public class FileSystemApplication {

    public static void main(String[] args) throws Exception{
        ConfigurableApplicationContext application = SpringApplication.run(FileSystemApplication.class, args);
        Environment env = application.getEnvironment();
        String ip = InetAddress.getLocalHost().getHostAddress();
        String port = env.getProperty("server.port");
        log.info(
                "\n\t" +
                        "----------------------------------------------------------\n\t" +
                        "FileSystemApplication is running! Access URLs:\n\t" +
                        "Local: \t\thttp://localhost:" + port + "/\n\t" +
                        "ip: \t\thttp://"+ip+":" + port + "/\n\t" +
                        "------------------------------------------------------------ \n");

    }
}
