package com.ikas.ai.server.module.flow.listener;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.enums.FlowStatus;
import com.ikas.ai.framework.event.FlowEvent;
import com.ikas.ai.framework.event.listener.FlowListener;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.flow.FlowType;
import com.ikas.ai.framework.node.ChainNode;
import com.ikas.ai.server.module.flow.model.ModelProcDef;
import com.ikas.ai.server.module.flow.model.ModelProcInstance;
import com.ikas.ai.server.module.flow.model.PublishModelProc;
import com.ikas.ai.server.module.flow.service.ModelProcDefService;
import com.ikas.ai.server.module.flow.service.ModelProcInstanceService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;

/**
 * @Description: 触发流程事件(建模的流程)
 * @Author: qi.yilai
 * @Date: 2022/8/17 10:50
 * @Version: 1.0.0
 **/
@Component
@Slf4j
@Data
public class FlowChangedListener implements FlowListener {
    private static final String FLOW_INSTANCE_ID = "flowInstanceId";  //流程实例id
    private static final String FLOW_ID = "flowId";
    private static final String APP_ID = "appId";
    private static final String TENANT_ID = "tenantId";
    private static final String PROJECT_ID = "projectId";
    private static final String FLOW_TYPE = "flow_type";

    private static final String NORMAL_PROC_KEY = "normal:proc:instances:";

    @Value(value = "${spring.cloud.nacos.discovery.group}")
    private String group;

    @Autowired
    private ModelProcInstanceService modelProcInstanceService;

    @Resource
    private ModelProcDefService modelProcDefService;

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
                RedisUtil.Hash.put(NORMAL_PROC_KEY + group, modelProcInstance.getId().toString(), createExecutingInfo(event.getOwner()));
                break;
            case SUCCESS:
                if (event.getOwner().type() == FlowType.FULL || updateChange(event.getOwner())) {
                    ModelProcDef modelProcDef = modelProcDefService.getById(event.getOwner().getFlowId());
                    modelProcDef.setChange(false);
                    modelProcDefService.updateById(modelProcDef);
                }
            case FAILURE:
            case STOP:
                long endTime = event.getOwner().getEndTime();
                modelProcInstance.setEndTime(new Date(endTime));
                RedisUtil.Hash.del(NORMAL_PROC_KEY + group, modelProcInstance.getId().toString());
                break;
            default:
                log.error("FlowChangedListener event type error[{}]", flowStatus);
                return false;
        }
        modelProcInstanceService.updateById(modelProcInstance);
        return true;
    }

    private boolean updateChange(Flow flow) {
        if (flow.type() != FlowType.PART && flow.type() != FlowType.PART_FROM_CACHED) {
            return false;
        }
        long failCount = flow.getChainNodeMap().values().stream().filter(t -> {
            return t.isFatal() || t.status() == AlgorithmNodeStatus.FAILURE;
        }).count();
        return failCount <= 0;
    }

    public JSONObject createExecutingInfo(Flow flow) {
        JSONObject jsObject = new JSONObject();
        jsObject.put(FLOW_INSTANCE_ID, flow.getInstanceId());
        jsObject.put(FLOW_ID, flow.getFlowId());
        jsObject.put(APP_ID, flow.appId());
        jsObject.put(TENANT_ID, flow.tenantId());
        jsObject.put(PROJECT_ID, flow.getProjectId());
        jsObject.put(FLOW_TYPE, flow.type().name());
        return jsObject;
    }
}
