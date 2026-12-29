package com.ikas.ai.server.schedule.task;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.Consts;
import com.ikas.ai.common.feign.RemoteFlowClient;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.enums.FlowStatus;
import com.ikas.ai.framework.flow.http.FlowStopInvoker;
import com.ikas.ai.server.module.flow.model.ModelProcInstance;
import com.ikas.ai.server.module.flow.model.ModelProcNodeExec;
import com.ikas.ai.server.module.flow.service.ModelProcInstanceService;
import com.ikas.ai.server.module.flow.service.ModelProcNodeExecService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Description: 检查建模流程(针对流程引擎flow-server重启造成流程异常停止，进行异常处理)
 * @Author: qi.yilai
 * @Date: 2023年12月19日15:16:49
 * @Version: 1.0.0
 **/

@Component
@Slf4j
@Async("schedule")
public class ModelProcInstanceRunningCheckTask {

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
    private RemoteFlowClient remoteFlowClient;

    @Autowired
    private ModelProcInstanceService modelProcInstanceService;

    @Autowired
    private ModelProcNodeExecService modelProcNodeExecService;

    @Value("${flow.algorithm.node.remoteHost}")
    private String flowInvokeHost;

    @Scheduled(cron = "0/30 * * * * ?")
    public void check() {
        log.info("========== check 运行的流程是否正常 ==========");
        try {
            Map<String, JSONObject> instancesMap = RedisUtil.Hash.all(NORMAL_PROC_KEY + group, JSONObject.class);
            if (!CollectionUtils.isEmpty(instancesMap)) {
                for (JSONObject object : instancesMap.values()) {
                    Long flowId = object.getLong(FLOW_ID);
                    Long instanceId = object.getLong(FLOW_INSTANCE_ID);
                    JSONObject result = remoteFlowClient.isExecuting(flowId, instanceId);

                    int code = result.getIntValue(Consts.JSON_RESULT_CODE);
                    if (code != HttpStatus.OK.value()) {
                        log.error("get flow execute status failure:{}", result.toJSONString());
                    } else {
                        boolean executing = result.getBoolean(Consts.JSON_RESULT_DATA);
                        if (!executing) {
                            ModelProcInstance modelProcInstance = modelProcInstanceService.getById(instanceId);
                            if (Objects.nonNull(modelProcInstance) && modelProcInstance.isExecuting()) {
                                modelProcInstance.setStatus(FlowStatus.FAILURE.getStatus());
                                modelProcInstanceService.updateById(modelProcInstance);

                                List<ModelProcNodeExec> nodeExecs = modelProcNodeExecService.getModelProcNodeExec(modelProcInstance.getId());
                                nodeExecs.forEach(exec -> {
                                    if (exec.isExecuting()) {
                                        exec.setStatus(AlgorithmNodeStatus.FAILURE.getStatus());
                                        modelProcNodeExecService.updateById(exec);
                                    }
                                });
                                stopFlow(object);
                            }
                            RedisUtil.Hash.del(NORMAL_PROC_KEY + group, instanceId.toString());
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("检查失败", e);
        }
        log.info("========== check 运行的流程结束 ==========");
    }

    /**
     * 停止 backend-spark流程
     */
    private void stopFlow(JSONObject object) {
        FlowStopInvoker flowStopInvoker = new FlowStopInvoker(flowInvokeHost);
        try {
            Long flowId = object.getLong(FLOW_ID);
            Long appId = object.getLong(APP_ID);
            Long instanceId = object.getLong(FLOW_INSTANCE_ID);
            Long tenantId = object.getLong(TENANT_ID);
            Long projectId = object.getLong(PROJECT_ID);
            String flowType = object.getString(FLOW_TYPE);
            flowStopInvoker.invoke(tenantId, projectId, flowId, instanceId, appId, flowType);
            log.info("stop app flow success fowId = {}, appId= {}, instanceId = {}", flowId, appId, instanceId);
        } catch (Exception e) {
            log.error("stop app flow error,info= {}", object.toJSONString(), e);
        }
    }
}
