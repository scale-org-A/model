package com.ikas.ai.auth.schedule;

import com.ikas.ai.auth.service.SysLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
@Async
public class OperationLogClearServiceTask {

    @Resource
    private SysLogService sysLogService;

    /**
     * 定时删除操作日志
     */
    @Scheduled(cron = "0 0 0 * * ?")
    public void initAppSparkSession() {
        log.info("========== start delete operationLog ==========");
        //删除创建时间大于半年的日志
        sysLogService.clearExpireLog();
        log.info("========== end delete operationLog ==========");
    }
}
