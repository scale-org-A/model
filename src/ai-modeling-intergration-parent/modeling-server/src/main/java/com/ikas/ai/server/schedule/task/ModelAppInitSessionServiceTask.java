package com.ikas.ai.server.schedule.task;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.enums.YesNoEnum;
import com.ikas.ai.server.module.flow.enums.PublishAppType;
import com.ikas.ai.server.module.flow.model.PublishModelProc;
import com.ikas.ai.server.module.flow.service.FlowService;
import com.ikas.ai.server.module.flow.service.PublishModelProcService;
import com.ikas.ai.server.module.model.model.ModelApp;
import com.ikas.ai.server.module.model.service.ModelAppService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Description: 同步应用初始化 sparkSession
 * @Author: qi.yilai
 * @Date: 2023/10/10 10:24
 * @Version: 1.0.0
 **/
@Component
@Slf4j
@Async("schedule")
public class ModelAppInitSessionServiceTask {

    @Resource
    private PublishModelProcService publishModelProcService;

    @Resource
    private ModelAppService modelAppService;

    @Resource
    private FlowService flowService;

    private static final String APP_SPARK_SESSION_INIT = "app_spark_session_init";

    private static final Integer NOT_INIT = 1;

    private static final Integer INITED = 2;

    /**
     * 初始化同步应用的spark session, backend-spark启动的时候会设置redis APP_SPARK_SESSION_INIT=false
     */
    @Scheduled(cron = "0/30 * * * * ?")
    public void initAppSparkSession() {
        log.info("========== start initAppSparkSession ==========");
        try {
            Integer init = INITED;
            if (RedisUtil.haskey(APP_SPARK_SESSION_INIT)) {
                init = RedisUtil.<Integer>get(APP_SPARK_SESSION_INIT);
            }
            if (init.equals(NOT_INIT)) {
                // 处理流处理应用(如果backend-spark重启，需要停止原来已有的流处理应用)
                List<ModelApp> apps = modelAppService.getFlowApp();
                for (ModelApp app : apps) {
                    try {
                        PublishModelProc proc = publishModelProcService.getById(app.getVersionId());
                        boolean executing = flowService.isPublishExecuting(app.getFlowId(), proc.getCurrentProcInstanceId());
                        boolean exist = modelAppService.sessionCheck(proc, app);
                        if (executing && !exist) {
                            flowService.stopPublishFlow(app.getFlowId(), proc.getCurrentProcInstanceId());
                            log.info("backend-spark重启，主动停止应用={}", app.getName());
                        }
                    } catch (Exception exception) {
                        log.error("check flow app error", exception);
                    }
                }
                // 初始化批处理和同步处理应用(如果backend-spark重启，需要初始化sparkSession)
                LambdaQueryWrapper<ModelApp> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                lambdaQueryWrapper.eq(ModelApp::getEnabled, YesNoEnum.Y.code());
                lambdaQueryWrapper.and(query -> {
                    query.eq(ModelApp::getType, PublishAppType.SYNC.getType()).or().eq(ModelApp::getType, PublishAppType.BATCH.getType());
                });
                List<ModelApp> appList = modelAppService.list(lambdaQueryWrapper);
                for (ModelApp modelApp : appList) {
                    try {
                        PublishModelProc publishModelProc = publishModelProcService.getById(modelApp.getVersionId());
                        modelAppService.callOpenSparkSession(publishModelProc, modelApp, JSON.parseObject(modelApp.getConfigJson()));
                    } catch (Exception exception) {
                        log.error("init spark session error", exception);
                    }
                }
                RedisUtil.set(APP_SPARK_SESSION_INIT, INITED, 600);
            }
        } catch (Exception e) {
            log.error("initAppSparkSession error", e);
        }
        log.info("========== end initAppSparkSession ==========");
    }
}
