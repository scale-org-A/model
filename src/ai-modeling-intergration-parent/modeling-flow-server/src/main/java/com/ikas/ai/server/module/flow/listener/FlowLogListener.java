package com.ikas.ai.server.module.flow.listener;

import com.ikas.ai.framework.enums.FlowStatus;
import com.ikas.ai.framework.event.FlowEvent;
import com.ikas.ai.framework.event.listener.FlowListener;
import com.ikas.ai.framework.flow.CycleFullFlow;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.flow.InferenceFlow;
import com.ikas.ai.server.module.flow.model.ModelProcLog;
import com.ikas.ai.server.module.flow.service.ModelProcLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @Description: 流程日志监听器
 * @Author: qi.yilai
 * @Date: 2022/8/22 19:14
 * @Version: 1.0.0
 **/
@Service
public class FlowLogListener implements FlowListener {
    private static final byte FLOW_TYPE = 1;

    private static final String TIME_TIPS_TEMPLATE_1 = "%d小时%d分钟%d秒%d毫秒";
    private static final String TIME_TIPS_TEMPLATE_2 = "%d分钟%d秒%d毫秒";
    private static final String TIME_TIPS_TEMPLATE_3 = "%d秒%d毫秒";
    private static final String TIME_TIPS_TEMPLATE_4 = "%d毫秒";

    @Autowired
    private ModelProcLogService modelProcLogService;

    @Override
    public boolean fireEvent(FlowEvent event) {
        Flow flow = event.getOwner();
        ModelProcLog modelProcLog = new ModelProcLog();
        modelProcLog.setModelProcInstanceId(flow.getInstanceId());
        modelProcLog.setModelProcDefId(flow.getFlowId());
        modelProcLog.setType(FLOW_TYPE);

        String flowName = flow.type().getName();
        Object cause = event.getTarget();

        String log;
        FlowStatus flowStatus = flow.getStatus();
        if (flowStatus == FlowStatus.READY) {
            return true;
        }

        switch (flowStatus) {
            case STARTING:
                log = String.format(FlowLogConstant.START_LOG, flowName);
                break;
            case SUCCESS:
                long millSeconds = flow.getEndTime() - flow.getStartTime();
                if (flow instanceof InferenceFlow) {
                    log = String.format(FlowLogConstant.SUCCESS_LOG_1, flowName, getExecuteTimeTips(millSeconds), flow.runningCycleTimes());
                } else {
                    log = String.format(FlowLogConstant.SUCCESS_LOG, flowName, getExecuteTimeTips(millSeconds));
                }
                break;
            case FAILURE:
                millSeconds = flow.getEndTime() - flow.getStartTime();
                if (flow instanceof InferenceFlow) {
                    log = String.format(FlowLogConstant.FAILURE_LOG_1, flowName, cause.toString(), getExecuteTimeTips(millSeconds), flow.runningCycleTimes());
                } else {
                    log = String.format(FlowLogConstant.FAILURE_LOG, flowName, cause.toString(), getExecuteTimeTips(millSeconds));
                }
                break;
            case STOP:
                log = String.format(FlowLogConstant.STOP_LOG, flowName);
                break;
            case PAUSE:
                log = String.format(FlowLogConstant.PAUSE_LOG, flowName);
                break;
            default:
                log = "异常状态";
        }
        modelProcLog.setLog(log);
        modelProcLog.setStatus(flow.getStatus().getStatus());
        modelProcLog.setCreateTime(new Date(event.getNow()));
        modelProcLogService.addModelProcLog(modelProcLog);
        return true;
    }

    private String getExecuteTimeTips(long exeMillSeconds) {
        // 至少耗时1ms
        if (exeMillSeconds == 0) {
            exeMillSeconds = 1;
        }
        int hours = 0;
        if (exeMillSeconds >= 3600000) {
            hours = (int)(exeMillSeconds / 3600000);
            exeMillSeconds -= hours * 3600000;
        }

        int minutes = 0;
        if (exeMillSeconds >= 60000) {
            minutes = (int)(exeMillSeconds / 60000);
            exeMillSeconds -= minutes * 60000;
        }
        int seconds = 0;
        if (exeMillSeconds > 1000) {
            seconds = (int)(exeMillSeconds / 1000);
            exeMillSeconds -= seconds * 1000;
        }
        int milliSeconds = (int)exeMillSeconds;
        if (hours > 0) {
            return String.format(TIME_TIPS_TEMPLATE_1, hours, minutes, seconds, milliSeconds);
        } else if (minutes > 0) {
            return String.format(TIME_TIPS_TEMPLATE_2, minutes, seconds, milliSeconds);
        } else if (seconds > 0) {
            return String.format(TIME_TIPS_TEMPLATE_3, seconds, milliSeconds);
        } else {
            return String.format(TIME_TIPS_TEMPLATE_4, milliSeconds);
        }
    }
}
