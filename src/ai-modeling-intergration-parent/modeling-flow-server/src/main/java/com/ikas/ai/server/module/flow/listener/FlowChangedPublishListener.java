package com.ikas.ai.server.module.flow.listener;

import com.ikas.ai.framework.enums.FlowStatus;
import com.ikas.ai.framework.event.FlowEvent;
import com.ikas.ai.framework.event.listener.FlowListener;
import com.ikas.ai.server.module.flow.model.ModelProcInstance;
import com.ikas.ai.server.module.flow.service.ModelProcInstanceService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @Description: 触发流程事件（发布的流程）
 * @Author: qi.yilai
 * @Date: 2022/8/17 10:50
 * @Version: 1.0.0
 **/
@Component
@Slf4j
@Data
public class FlowChangedPublishListener implements FlowListener {

    @Autowired
    private ModelProcInstanceService modelProcInstanceService;

    @Override
    public boolean fireEvent(FlowEvent event) {
        ModelProcInstance modelProcInstance = new ModelProcInstance();
        modelProcInstance.setId(event.getOwner().getInstanceId());
        FlowStatus flowStatus = event.getStatus();
        modelProcInstance.setCurrentCycleTimes(event.getOwner().runningCycleTimes());
        modelProcInstance.setStatus(flowStatus.getStatus());
        modelProcInstance.setUpdateTime(new Date());

        switch (flowStatus) {
            case READY:
            case PAUSE:
                break;
            case STARTING:
                long startTime = event.getOwner().getStartTime();
                modelProcInstance.setStartTime(new Date(startTime));
                break;
            case SUCCESS:
            case FAILURE:
            case STOP:
                long endTime = event.getOwner().getEndTime();
                modelProcInstance.setEndTime(new Date(endTime));
                break;
            default:
               log.error("FlowChangedListener event type error[{}]", flowStatus);
               return false;
        }
        modelProcInstanceService.updateById(modelProcInstance);
        return true;
    }
}
