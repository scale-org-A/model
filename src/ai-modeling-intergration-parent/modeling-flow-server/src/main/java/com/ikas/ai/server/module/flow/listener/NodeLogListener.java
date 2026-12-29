package com.ikas.ai.server.module.flow.listener;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.event.NodeEvent;
import com.ikas.ai.framework.event.listener.NodeListener;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.node.Node;
import com.ikas.ai.framework.node.impl.cycle.forcycle.ForCycleFlowEndNode;
import com.ikas.ai.framework.node.impl.cycle.group.GroupCycleFlowEndNode;
import com.ikas.ai.framework.node.impl.cycle.partition.PartitionCycleFlowEndNode;
import com.ikas.ai.framework.node.impl.cycle.whilecycle.WhileCycleFlowEndNode;
import com.ikas.ai.server.module.flow.model.ModelProcLog;
import com.ikas.ai.server.module.flow.service.ModelProcLogService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

/**
 * @Description: 节点日志
 * @Author: qi.yilai
 * @Date: 2022/8/22 19:24
 * @Version: 1.0.0
 **/
@Service
public class NodeLogListener implements NodeListener {

    private static final byte FLOW_TYPE = 2;
    private static final String CODE = "code";

    private static final String TIME_TIPS_TEMPLATE_1 = "%d小时%d分钟%d秒%d毫秒";
    private static final String TIME_TIPS_TEMPLATE_2 = "%d分钟%d秒%d毫秒";
    private static final String TIME_TIPS_TEMPLATE_3 = "%d秒%d毫秒";
    private static final String TIME_TIPS_TEMPLATE_4 = "%d毫秒";

    @Autowired
    private ModelProcLogService modelProcLogService;

    @Override
    public boolean fireEvent(NodeEvent event) {
        Node node = event.getOwner();
        if (node.type() == NodeType.SUB_FLOW_INPUT || node.type() == NodeType.SUB_FLOW_OUTPUT) {
            // 不记录子流程的输入和输出节点的日志
            return true;
        }
        Flow owner = node.owner();

        ModelProcLog modelProcLog = new ModelProcLog();
        modelProcLog.setModelProcInstanceId(node.flowInstanceId());
        modelProcLog.setModelProcDefId(node.flowId());
        modelProcLog.setModelProcNodeId(node.nodeId());
        modelProcLog.setModelProcNodeInstanceId(node.instanceId());
        modelProcLog.setType(FLOW_TYPE);

        String log;
        AlgorithmNodeStatus status = node.status();

        if (status == AlgorithmNodeStatus.CREATED || status == AlgorithmNodeStatus.READY) {
            return true;
        }

        switch (status) {
            case STARTING:
                log = String.format(NodeLogConstant.START_LOG, node.name());
                break;
            case INVOKED:
                JSONObject jsonObject = (JSONObject) event.getTarget();
                int code = jsonObject.getInteger(CODE);
                log = String.format(NodeLogConstant.INVOKED_LOG, node.name(), code);
                modelProcLog.setInvokeParams(Objects.isNull(node.invokeParams()) ? "" : node.invokeParams().toJSONString());
                break;
            case SUCCESS:
                long milliSeconds = node.endTime() - node.startTime();
                if (node instanceof ForCycleFlowEndNode || node instanceof WhileCycleFlowEndNode || node instanceof GroupCycleFlowEndNode || node instanceof PartitionCycleFlowEndNode) {
                    log = String.format(NodeLogConstant.SUCCESS_LOG_1, node.name(), getExecuteTimeTips(milliSeconds), owner.runningCycleTimes());
                } else {
                    log = String.format(NodeLogConstant.SUCCESS_LOG, node.name(), getExecuteTimeTips(milliSeconds));
                }
                String warning = node.waring();
                if (StringUtils.isNotEmpty(warning)) {
                    log += String.format(NodeLogConstant.WARNING_LOG, warning);
                }
                modelProcLog.setInvokeParams(Objects.isNull(node.invokeParams()) ? "" : node.invokeParams().toJSONString());
                modelProcLog.setResult(Objects.nonNull(node.result()) ? JSON.toJSONString(node.result()) : null);
                break;
            case FAILURE:
                if (node instanceof ForCycleFlowEndNode || node instanceof WhileCycleFlowEndNode || node instanceof GroupCycleFlowEndNode || node instanceof PartitionCycleFlowEndNode) {
                    log = String.format(NodeLogConstant.FAILURE_LOG_1, node.name(), node.exception(), owner.runningCycleTimes());
                } else {
                    log = String.format(NodeLogConstant.FAILURE_LOG, node.name(), node.exception());
                }

                modelProcLog.setInvokeParams(Objects.isNull(node.invokeParams()) ? "" : node.invokeParams().toJSONString());
                modelProcLog.setResult(Objects.nonNull(node.result()) ? JSON.toJSONString(node.result()) : null);
                break;
            default:
                log = "算法节点异常状态";
        }
        modelProcLog.setLog(log);
        modelProcLog.setStatus(node.status().getStatus());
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
