package com.ikas.ai.resourcecenter.module.datasource.job;

import com.ikas.ai.resourcecenter.module.datasource.service.DBDataSourceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/7/5 13:45
 * @version: V1.0
 */
@Component
public class MyDatasourceJob {
    private static final Logger logger = LoggerFactory.getLogger(DataSourceJob.class);
    private static final AtomicBoolean JDBC_RUNNING = new AtomicBoolean(false);
    @Autowired
    DBDataSourceService dbDataSourceService;

    //数据源连接状态同步
    @Scheduled(cron = "0 0 * * * ?")
    public void checkJdbcConnection() {
        if (!JDBC_RUNNING.getAndSet(true)) {
            try {
                dbDataSourceService.testConnection();
            } finally {
                JDBC_RUNNING.set(false);
            }
        } else {
            logger.warn("apiCheckJobHandler execute fail, handler is running");
        }
    }
}
