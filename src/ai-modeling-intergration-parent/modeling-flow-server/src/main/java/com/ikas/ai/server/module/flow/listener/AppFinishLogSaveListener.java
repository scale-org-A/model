package com.ikas.ai.server.module.flow.listener;

import com.ikas.ai.framework.enums.FlowStatus;
import com.ikas.ai.framework.event.FlowEvent;
import com.ikas.ai.framework.event.listener.FlowListener;
import com.ikas.ai.server.module.flow.model.AppFinishLog;
import com.ikas.ai.server.module.flow.service.AppFinishLogService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author: xu.yi
 * @create time: 2024/1/8
 * @Description: TODO
 */
@Component
@Slf4j
@Data
public class AppFinishLogSaveListener implements FlowListener {
    @Autowired
    private AppFinishLogService appFinishLogService;

    @Override
    public boolean fireEvent(FlowEvent event) {
        Long instanceId = event.getOwner().getInstanceId();
        AppFinishLog oldRecord = appFinishLogService.getById(instanceId);

        AppFinishLog appFinishLog = new AppFinishLog();
        appFinishLog.setId(instanceId);
        appFinishLog.setStatus(event.getStatus().getStatus());

        FlowStatus flowStatus = event.getStatus();
        if (flowStatus == FlowStatus.FAILURE) {
            appFinishLog.setErrMsg(event.getOwner().getCause());
            appFinishLog.setErrorMsgDetails(event.getOwner().getCaseDetails());
        }
        if (oldRecord == null) {
            return appFinishLogService.save(appFinishLog);
        }
        return appFinishLogService.updateById(appFinishLog);
    }
}