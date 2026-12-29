package com.ikas.ai.server.module.flow.listener;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.framework.enums.FlowStatus;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.event.FlowEvent;
import com.ikas.ai.framework.event.listener.FlowListener;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.flow.FlowType;
import com.ikas.ai.framework.flow.InferenceFlow;
import com.ikas.ai.framework.node.ChainNode;
import com.ikas.ai.server.module.flow.model.ModelProcInstance;
import com.ikas.ai.server.module.flow.model.PublishModelProc;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;

/**
 * @Description: 流程完成或者停止触发mq推送
 * @Author: qi.yilai
 * @Date: 2022/11/7 16:52
 * @Version: 1.0.0
 **/
@Component
@Slf4j
public class FlowFinishPushMqListener implements FlowListener {
    private static final String FLOW_INSTANCE_ID = "flowInstanceId";  //流程实例id
    private static final String FLOW_ID = "flowId";
    private static final String STATUS = "status";
    private static final String START_TIME = "startTime";
    private static final String END_TIME = "endTime";
    private static final String NAME = "name";
    private static final String CAUSE = "cause";
    private static final String APP_ID = "appId";
    private static final String TENANT_ID = "tenantId";
    private static final String PROJECT_ID = "projectId";
    private static final String PUBLISH_PROC_KEY = "publish:proc:instances:";
    private static final String FAULT_MSG = "服务重启、或者流程服务故障造成流程停止";
    private static final String STD_OUT = "std_out";
    private static final String FLOW_TYPE = "flowType";

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Value("${publish.flow.finish.topic}")
    private String topic;

    @Value("${publish.flow.finish.release.lock.topic}")
    private String releaseTopic;

    @Value("${publish.flow.finish.release.lock.exchange}")
    private String releaseExchange;

    @Value(value = "${spring.cloud.nacos.discovery.group}")
    private String group;

    @Override
    public boolean fireEvent(FlowEvent event) {
        Flow flow = event.getOwner();
        FlowStatus flowStatus = flow.getStatus();

        JSONObject jsObject = new JSONObject();
        jsObject.put(FLOW_INSTANCE_ID, flow.getInstanceId());
        jsObject.put(FLOW_ID, flow.getFlowId());
        jsObject.put(STATUS, flowStatus.getStatus());
        jsObject.put(START_TIME, flow.getStartTime());
        jsObject.put(END_TIME, flow.getEndTime());
        jsObject.put(NAME, flow.getName());
        jsObject.put(CAUSE, event.getTarget().toString());
        jsObject.put(APP_ID, flow.appId());
        jsObject.put(FLOW_TYPE, flow.type().name());

        FlowType flowType = flow.type();
        if (flowType == FlowType.SYNC_FULL_FLOW || flowType == FlowType.BATCH_FULL_FLOW) {
            if (flowStatus == FlowStatus.SUCCESS) {
                jsObject.put(STD_OUT, getStdOut(flow));
            }
            if (flowStatus == FlowStatus.FAILURE || flowStatus == FlowStatus.SUCCESS || flowStatus == FlowStatus.STOP) {
                rabbitTemplate.convertAndSend(topic, jsObject);
                // 交换机发送, 设置不持久化消息
                rabbitTemplate.convertAndSend(releaseExchange, releaseTopic, jsObject, message -> {
                    message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.NON_PERSISTENT);
                    return message;
                });
                log.info("flowInstance={} execute finish， push success message to topic", flow.getInstanceId());
                RedisUtil.Hash.del(PUBLISH_PROC_KEY + group, flow.getInstanceId().toString());
            }
        } else if (flowType == FlowType.INFERENCE) {
            if (flowStatus == FlowStatus.STOP) {
                jsObject.put(START_TIME, ((InferenceFlow)flow).getInferStartTime());
                jsObject.put(END_TIME, ((InferenceFlow)flow).getInferEndTime());
                rabbitTemplate.convertAndSend(topic, jsObject);
                RedisUtil.Hash.del(PUBLISH_PROC_KEY + group, flow.getInstanceId().toString());
            }
        }
        return true;
    }

    private Object getStdOut(Flow flow) {
        try {
            Optional<ChainNode> syncOut = flow.endNodes().stream().filter(chainNode -> chainNode.getCurrentNode().type() == NodeType.SYNC_OUTPUT).findFirst();
            if (syncOut.isPresent()) {
                Object result = syncOut.get().getCurrentNode().result();
                if (Objects.nonNull(result) && result instanceof JSONObject) {
                    return ((JSONObject) result).getJSONArray(STD_OUT);
                }
            }
        } catch (Exception e) {
            log.error("getStdOut error", e);
        }
        return null;
    }

    public JSONObject createFaultInfo(ModelProcInstance modelProcInstance, PublishModelProc publishModelProc) {
        JSONObject jsObject = new JSONObject();
        jsObject.put(FLOW_INSTANCE_ID, modelProcInstance.getId());
        jsObject.put(FLOW_ID, modelProcInstance.getModelProcDefId());
        jsObject.put(STATUS, FlowStatus.FAILURE.getStatus());
        jsObject.put(START_TIME, System.currentTimeMillis());
        jsObject.put(NAME, publishModelProc.getName());
        jsObject.put(CAUSE, FAULT_MSG);
        jsObject.put(APP_ID, publishModelProc.getId());
        jsObject.put(TENANT_ID, publishModelProc.getTenantId());
        jsObject.put(PROJECT_ID, publishModelProc.getProjectId());
        jsObject.put(FLOW_TYPE, modelProcInstance.getFlowType());
        return jsObject;
    }
}
