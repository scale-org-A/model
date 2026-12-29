package com.ikas.ai.server.schedule.task;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.Consts;
import com.ikas.ai.common.feign.RemoteFlowClient;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.enums.FlowStatus;
import com.ikas.ai.framework.flow.FlowType;
import com.ikas.ai.framework.flow.http.FlowAppClearInvoker;
import com.ikas.ai.framework.flow.http.FlowStopInvoker;
import com.ikas.ai.framework.flow.http.NodeForceStopInvoker;
import com.ikas.ai.server.module.flow.model.ModelProcInstance;
import com.ikas.ai.server.module.flow.model.ModelProcNodeExec;
import com.ikas.ai.server.module.flow.service.ModelProcInstanceService;
import com.ikas.ai.server.module.flow.service.ModelProcNodeExecService;
import com.ikas.ai.server.module.model.model.AppFinishLog;
import com.ikas.ai.server.module.model.service.AppFinishLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Description: 检测应用是否执行(针对流程引擎flow-server重启造成流程异常停止，进行异常处理)
 * @Author: qi.yilai
 * @Date: 2023/12/19 19:09
 * @Version: 1.0.0
 **/
@Component
@Slf4j
@Async("schedule")
public class ModelProcInstancePublishCheckTask {

    private static final String FLOW_INSTANCE_ID = "flowInstanceId";  //流程实例id
    private static final String FLOW_ID = "flowId";
    private static final String END_TIME = "endTime";
    private static final String APP_ID = "appId";
    private static final String TENANT_ID = "tenantId";
    private static final String PROJECT_ID = "projectId";
    private static final String STATUS = "status";
    private static final String CAUSE = "cause";
    private static final String FLOW_TYPE = "flowType";
    private static final String BATCH_FULL_FLOW = "BATCH_FULL_FLOW";
    private static final String PUBLISH_PROC_KEY = "publish:proc:instances:";

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Value("${publish.flow.finish.topic}")
    private String topic;

    @Value("${flow.algorithm.node.remoteHost}")
    private String flowInvokeHost;

    @Value(value = "${spring.cloud.nacos.discovery.group}")
    private String group;

    @Autowired
    private RemoteFlowClient remoteFlowClient;

    @Autowired
    private ModelProcInstanceService modelProcInstanceService;

    @Resource
    private AppFinishLogService appFinishLogService;

    @Resource
    private ModelProcNodeExecService modelProcNodeExecService;

    @Scheduled(cron = "0/30 * * * * ?")
    public void check() {
        log.info("服务启动检测发布流程是否正常运行");
        // 等待RedisUtil初始化成功
        Map<String, JSONObject> instanceIds = RedisUtil.Hash.all(PUBLISH_PROC_KEY + group, JSONObject.class);
        if (!CollectionUtils.isEmpty(instanceIds)) {
            for (Map.Entry<String, JSONObject> entry : instanceIds.entrySet()) {
                String instanceId = entry.getKey();
                JSONObject value = entry.getValue();
                Long flowId = value.getLong(FLOW_ID);

                JSONObject result = remoteFlowClient.isPublishExecuting(flowId, Long.parseLong(instanceId));
                int code = result.getIntValue(Consts.JSON_RESULT_CODE);
                if (code != HttpStatus.OK.value()) {
                    log.error("get flow execute status failure:{}", result.toJSONString());
                } else {
                    boolean executing = result.getBoolean(Consts.JSON_RESULT_DATA);
                    ModelProcInstance modelProcInstance = modelProcInstanceService.getById(Long.parseLong(instanceId));
                    if (!executing) {
                        if (modelProcInstance.isExecuting()) {
                            value.put(END_TIME, System.currentTimeMillis());
                            rabbitTemplate.convertAndSend(topic, value);
                            updateProcInstance(modelProcInstance);
                            updateAppFinishLog(value);
                            // 上一次启动的流程引擎早已停止，调用接口停止backend-spark应用
                            stopFlow(value);
                        }
                        RedisUtil.Hash.del(PUBLISH_PROC_KEY + group, instanceId);
                        log.info("发布流程异常记录处理完成,flowId={},instanceId={}", flowId, instanceId);
                    }
                }
            }
        }
        log.info("服务启动检测发布流程已经完成");
    }

    /**
     * 停止 backend-spark流程
     */
    private void stopFlow(JSONObject object) {
        FlowStopInvoker flowStopInvoker = new FlowStopInvoker(flowInvokeHost);
        FlowAppClearInvoker flowAppClearInvoker = new FlowAppClearInvoker(flowInvokeHost);
        try {
            Long flowId = object.getLong(FLOW_ID);
            Long appId = object.getLong(APP_ID);
            Long instanceId = object.getLong(FLOW_INSTANCE_ID);
            Long tenantId = object.getLong(TENANT_ID);
            Long projectId = object.getLong(PROJECT_ID);
            String flowType = object.getString(FLOW_TYPE);
            if (flowType.equals(FlowType.BATCH_FULL_FLOW.name()) || flowType.equals(FlowType.SYNC_FULL_FLOW.name())) {
                stopAlgorithm(tenantId, projectId, flowId, instanceId, appId, flowType);
                flowAppClearInvoker.invoke(tenantId, projectId, flowId, instanceId, appId, flowType);
            } else {
                stopAlgorithm(tenantId, projectId, flowId, instanceId, appId, flowType);
                flowStopInvoker.invoke(tenantId, projectId, flowId, instanceId, appId, flowType);
            }
            log.info("stop app flow success fowId = {}, appId= {}, instanceId = {}", flowId, appId, instanceId);
        } catch (Exception e) {
            log.error("stop app flow error,info= {}", object.toJSONString(), e);
        }
    }

    private void updateProcInstance(ModelProcInstance modelProcInstance) {
        modelProcInstance.setStatus(FlowStatus.FAILURE.getStatus());
        modelProcInstanceService.updateById(modelProcInstance);
    }

    private void updateAppFinishLog(JSONObject jsonObject) {
        String flowType = jsonObject.getString(FLOW_TYPE);
        if (flowType.equals(BATCH_FULL_FLOW)) {
            Long instanceId = jsonObject.getLong(FLOW_INSTANCE_ID);
            Integer status = jsonObject.getInteger(STATUS);
            String cause = jsonObject.getString(CAUSE);

            AppFinishLog appFinishLog = new AppFinishLog();
            appFinishLog.setId(instanceId);
            appFinishLog.setStatus(status);
            appFinishLog.setErrMsg(cause);
            appFinishLogService.updateById(appFinishLog);
        }
    }

    /**
     * 停止正在运行的算法
     *
     * @param tenantId
     * @param projectId
     * @param flowId
     * @param instanceId
     * @param appId
     */
    private void stopAlgorithm(Long tenantId, Long projectId, Long flowId, Long instanceId, Long appId, String flowType) {
        List<ModelProcNodeExec> execs = modelProcNodeExecService.getModelProcNodeExec(instanceId);
        execs = execs.stream().filter(exec -> exec.getStatus().equals(AlgorithmNodeStatus.INVOKED.getStatus())).collect(Collectors.toList());
        NodeForceStopInvoker nodeForceStopInvoker = new NodeForceStopInvoker(flowInvokeHost);
        for (ModelProcNodeExec exec : execs) {
            nodeForceStopInvoker.invoke(tenantId, projectId, flowId, instanceId, exec.getModelProcNodeId(), exec.getId(), appId, flowType);
            log.info("stop app node success,tenantId = {}, projectId = {}, flowId = {}, instanceId = {}, nodeId = {}, appId = {}", tenantId, projectId, flowId, instanceId, exec.getModelProcNodeId(), appId);
        }
    }
}
