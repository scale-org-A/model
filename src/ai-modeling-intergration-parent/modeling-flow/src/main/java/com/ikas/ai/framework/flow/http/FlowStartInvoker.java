package com.ikas.ai.framework.flow.http;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.model.HttpInvokeResult;
import com.ikas.ai.utils.FlowUrlUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

/**
 * @Description: 流程启动的时候执行接口
 * @Author: qi.yilai
 * @Date: 2022/10/21 16:06
 * @Version: 1.0.0
 **/
@Slf4j
public class FlowStartInvoker implements HttpInvoker<Void> {

    private static final String TENANT_ID = "tenant_id";
    private static final String PROJECT_ID = "project_id";
    private static final String FLOW_ID = "flow_id";
    private static final String FLOW_INSTANCE_ID = "flow_instance_id";
    private static final String APP_ID = "app_id";
    private static final String MODE = "mode";
    private static final String CALC_TYPE = "calc_type";
    private static final String FLOW_RESOURCE = "flow_resource";
    private static final String FLOW_TYPE = "flow_type";
    private static final String CONTEXT_URL = "/api/algorithm/flow/start";

    public FlowStartInvoker(String checkRemoteHost, JSONObject flowResource, String mode) {
        this.checkRemoteHost = checkRemoteHost;
        this.flowResource = flowResource;
        this.mode = mode;
    }

    public HttpInvokeResult<Void> invoke(Long tenantId, Long projectId, Long flowId, Long flowInstanceId, Long appId, String calcType, String flowType) {
        JSONObject body = new JSONObject();
        body.put(TENANT_ID, tenantId);
        body.put(PROJECT_ID, projectId);
        body.put(FLOW_ID, flowId);
        body.put(APP_ID, appId);
        body.put(FLOW_INSTANCE_ID, flowInstanceId);
        body.put(MODE, this.mode);
        body.put(FLOW_RESOURCE, this.flowResource);
        body.put(CALC_TYPE, calcType);
        body.put(FLOW_TYPE, flowType);
        try {
            HttpInvokeResult<Void> result = invokePostRequest(body);
            if (result.getCode() != HttpStatus.OK.value()) {
                log.error("调用流程启动接口失败, cause={}", JSONObject.toJSON(result));
            }
            return result;
        } catch (Exception exception) {
            log.error("调用流程启动接口失败", exception);
            return HttpInvokeResult.DEFAULT_INVOKE_ERROR;
        }
    }

    private String checkRemoteHost;

    // model：轻量模式light、单机模式local、集群模式cluster
    private String mode;

    // 流程资源(cpu、ram, 进程数、并行度等spark参数)
    private JSONObject flowResource = new JSONObject();

    @Override
    public String requestUrl() {
        return FlowUrlUtils.getFlowUrl(checkRemoteHost, CONTEXT_URL);
    }
}
