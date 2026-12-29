package com.ikas.ai.server.schedule.task;

import com.ikas.ai.server.module.flow.service.ModelProcInstanceService;
import com.ikas.ai.server.module.model.service.ModelAppService;
import com.ikas.ai.server.module.model.service.ModelAppUsageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
@Async("schedule")
public class ModelProcInstanceServiceTask {

    @Resource
    private ModelProcInstanceService modelProcInstanceService;

    @Resource
    private ModelAppService modelAppService;

    @Resource
    private ModelAppUsageService modelAppUsageService;

    /**
     * 清除建模流程实例相关数据
     */
    @Scheduled(cron = "0 0 4 * * ?")
    public void cleanModelInstance() {
        log.info("========== start the cleanup instance task ==========");
        modelProcInstanceService.cleanupInstance();
        log.info("========== end the cleanup instance task ==========");
    }

    /**
     * 清除应用（批处理，同步处理）产生的流程实例
     */
    @Scheduled(cron = "0 0 3,15 * * ?")
    public void cleanAppInstance() {
        log.info("========== start the cleanup app instance task ==========");
        modelProcInstanceService.cleanupAppInstance();
        log.info("========== end the cleanup app instance task ==========");
    }


    @Scheduled(cron = "0 0/1 * * * *")
    public void processRunStatusTimeOut() {
        log.info("========== start the cleanup model app timeout task ==========");
        modelAppService.processRunStatusTimeOut();
        log.info("========== end the cleanup model app timeout task ==========");
    }

    @Scheduled(cron = "0 0 5 * * ?")
    public void processDeleteModelAppUsage() {
        log.info("========== start the cleanup model app usage task ==========");
        modelAppUsageService.cleanupModelAppUsage();
        log.info("========== end the cleanup model app usage task ==========");
    }

    @Scheduled(cron = "0 0/10 * * * *")
    public void fixedModelAppUsage() {
        log.info("========== start fixedModelAppUsage task ==========");
        modelAppUsageService.fixedModelAppUsage();
        log.info("========== end fixedModelAppUsage task ==========");
    }
}
