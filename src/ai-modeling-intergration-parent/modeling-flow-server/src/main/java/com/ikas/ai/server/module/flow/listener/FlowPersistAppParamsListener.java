package com.ikas.ai.server.module.flow.listener;

import com.ikas.ai.framework.enums.FlowStatus;
import com.ikas.ai.framework.event.FlowEvent;
import com.ikas.ai.framework.event.listener.FlowListener;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.flow.InferenceFlow;
import com.ikas.ai.server.module.flow.service.ModelAppParamsService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @Description: 流程持久化流程参数
 * @Author: qi.yilai
 * @Date: 2022/8/22 19:14
 * @Version: 1.0.0
 **/
@Component
public class FlowPersistAppParamsListener implements FlowListener {

    @Resource
    private ModelAppParamsService modelAppParamsService;

    @Override
    public boolean fireEvent(FlowEvent event) {
        Flow flow = event.getOwner();
        if (flow instanceof InferenceFlow) {
            FlowStatus flowStatus = flow.getStatus();
            if (!flowStatus.equals(FlowStatus.SUCCESS)) {
                return false;
            } else {
                modelAppParamsService.updateModelAppParams(flow.getFlowId(), flow.appId(), flow.globalProperties());
                return true;
            }
        } else {
            return false;
        }
    }
}
