package com.ikas.ai.server.module.filesystem;

import com.ikas.ai.server.module.filesystem.service.HdfsService;
import lombok.extern.slf4j.Slf4j;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.yarn.api.records.ApplicationId;
import org.apache.hadoop.yarn.api.records.ApplicationReport;
import org.apache.hadoop.yarn.api.records.YarnApplicationState;
import org.apache.hadoop.yarn.client.api.YarnClient;
import org.apache.hadoop.yarn.conf.YarnConfiguration;
import org.apache.hadoop.yarn.exceptions.YarnException;
import org.junit.jupiter.api.*;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.IOException;
import java.util.EnumSet;
import java.util.List;

@RunWith(SpringRunner.class)
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Slf4j
class YarnServiceTest {

    @Autowired
    private HdfsService hdfsService;

    @Autowired
    private FileSystem fileSystem;

    private YarnClient yarnClient;
    private ApplicationId applicationId;

    @BeforeAll
    void before(){
        Configuration conf = new YarnConfiguration();
//        conf.addResource(new File("D:\\spark\\hadoop-2.6.0\\yarn-site.xml").toURL());
        yarnClient = YarnClient.createYarnClient();
        yarnClient.init(conf);
        yarnClient.start();
    }

    @Test
    @Order(1)
    void getApplications() throws IOException, YarnException {
        List<ApplicationReport> applicationReportList = yarnClient.getApplications(EnumSet.of(YarnApplicationState.RUNNING));
        for (ApplicationReport applicationReport : applicationReportList) {
            String applicationName = applicationReport.getName();
            String applicationType = applicationReport.getApplicationType();
            applicationId = applicationReport.getApplicationId();
            log.info("applicationId:{}, name:{}, queue:{}, user:{}, type:{}",
                    applicationId, applicationName, applicationReport.getQueue(), applicationReport.getUser(), applicationType);

        }
    }


    @Test
    @Order(2)
    void getApplicationReport() throws IOException, YarnException {
        // 根据application获取资源信息
        ApplicationReport report = yarnClient.getApplicationReport(applicationId);
        System.out.println(report.getStartTime());
        System.out.println(report.getApplicationResourceUsageReport().getUsedResources().getVirtualCores());
        System.out.println(report.getApplicationResourceUsageReport().getUsedResources().getMemorySize());
        System.out.println(report.getStartTime());
        System.out.println(report.getApplicationResourceUsageReport().toString());
    }


    @Test
    @Order(99)
    void killApplication() throws IOException, YarnException {
        // kill
        yarnClient.killApplication(applicationId);
        System.out.println("killed application：" + applicationId);
    }


}