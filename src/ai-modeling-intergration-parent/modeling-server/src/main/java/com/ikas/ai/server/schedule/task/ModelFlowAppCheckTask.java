package com.ikas.ai.server.schedule.task;

import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.enums.YesNoEnum;
import com.ikas.ai.server.module.model.model.ModelApp;
import com.ikas.ai.server.module.model.service.ModelAppService;
import lombok.extern.slf4j.Slf4j;
import org.sparkproject.guava.collect.Lists;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Description: 检测应用是否执行
 * @Author: qi.yilai
 * @Date: 2023/12/19 19:09
 * @Version: 1.0.0
 **/
@Component
@Slf4j
@Async("schedule")
public class ModelFlowAppCheckTask {

    @Resource
    private ModelAppService modelAppService;

    @Scheduled(cron = "0/30 * * * * ?")
    public void check() {
        log.info("检测应用流处理是否正常运行");
        List<ModelApp> apps = modelAppService.getFlowApp();
        if (!CollectionUtil.isEmpty(apps)) {
            apps.forEach(app -> {
                try {
                    boolean flag = modelAppService.startFlowAppFlow(app.getId(), "127.0.0.1", "none", app.getCreator(), app.getTenantId());
                    if (flag) {
                        modelAppService.updateRunning(app.getId());
                        modelAppService.enableApp(Lists.newArrayList(app.getId()), YesNoEnum.Y.code());
                        log.info("ModelFlowAppCheckTask start app【{}】 success", app.getName());
                    }
                } catch (Exception e) {
                    log.error("ModelFlowAppCheckTask start app【{}】 error", app.getName(), e);
                }
            });
        }
        log.info("检测应用流处理是否正常运行已经完成");
    }
}
