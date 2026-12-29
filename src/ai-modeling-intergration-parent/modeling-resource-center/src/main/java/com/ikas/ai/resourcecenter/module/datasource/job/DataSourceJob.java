package com.ikas.ai.resourcecenter.module.datasource.job;

import com.ikas.ai.resourcecenter.module.datasource.service.ApiDataSourceService;
import com.ikas.ai.resourcecenter.module.datasource.service.StreamDataSourceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/7/7 10:12
 * @version: V1.0
 */
@Component
public class DataSourceJob {
    private static final Logger logger = LoggerFactory.getLogger(DataSourceJob.class);
    private static final AtomicBoolean API_RUNNING = new AtomicBoolean(false);
    private static final AtomicBoolean STREAM_RUNNING = new AtomicBoolean(false);

    @Autowired
    private ApiDataSourceService apiDataSourceService;

    @Autowired
    private StreamDataSourceService streamDataSourceService;

    @Scheduled(cron = "0 0/30 * * * ?")
    public void apiCheckJobHandler() throws Exception {
        // 分片参数
//        int shardIndex = XxlJobHelper.getShardIndex();
//        int shardTotal = XxlJobHelper.getShardTotal();
        int shardIndex = 0;
        int shardTotal = 1;
        if (!API_RUNNING.getAndSet(true)) {
            try {
                apiDataSourceService.checkApiDataSource(shardIndex, shardTotal);
                logger.info("apiCheckJobHandler execute success, shardIndex: {}, shardTotal: {}", shardIndex, shardTotal);
            } finally {
                API_RUNNING.set(false);
            }
        } else {
            logger.warn("apiCheckJobHandler execute fail, handler is running, shardIndex: {}, shardTotal: {}", shardIndex, shardTotal);
        }
    }

    @Scheduled(cron = "0 0/30 * * * ?")
    public void streamCheckJobHandler() throws Exception {
        // 分片参数
//        int shardIndex = XxlJobHelper.getShardIndex();
//        int shardTotal = XxlJobHelper.getShardTotal();
        int shardIndex = 0;
        int shardTotal = 1;
        if (!STREAM_RUNNING.getAndSet(true)) {
            try {
                streamDataSourceService.checkStreamDataSource(shardIndex, shardTotal);
                logger.info("streamCheckJobHandler execute success, shardIndex: {}, shardTotal: {}", shardIndex, shardTotal);
            } finally {
                STREAM_RUNNING.set(false);
            }
        } else {
            logger.warn("streamCheckJobHandler execute fail, handler is running, shardIndex: {}, shardTotal: {}", shardIndex, shardTotal);
        }
    }

}
