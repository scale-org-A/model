package com.ikas.ai.framework.flow.http;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.flow.FlowType;
import com.ikas.ai.framework.model.HttpInvokeResult;
import com.ikas.ai.utils.FlowUrlUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

/**
 * @Description: 同步应用流程结束的时候执行接口
 * @Author: qi.yilai
 * @Date: 2022/10/21 16:06
 * @Version: 1.0.0
 **/
@Slf4j
public class FlowAppClearInvoker implements HttpInvoker<Void> {

    private static final String TENANT_ID = "tenant_id";
    private static final String PROJECT_ID = "project_id";
    private static final String FLOW_ID = "flow_id";
    private static final String APP_ID = "app_id";
    private static final String FLOW_INSTANCE_ID = "flow_instance_id";
    private static final String FLOW_TYPE = "flow_type";

    private static final String CONTEXT_URL = "/api/algorithm/app/clear";

    public FlowAppClearInvoker(String checkRemoteHost) {
        this.checkRemoteHost = checkRemoteHost;
    }

    public HttpInvokeResult<Void> invoke(Long tenantId, Long projectId, Long flowId, Long flowInstanceId, Long appId, String flowType) {
        JSONObject body = new JSONObject();
        body.put(TENANT_ID, tenantId);
        body.put(PROJECT_ID, projectId);
        body.put(FLOW_ID, flowId);
        body.put(APP_ID, appId);
        body.put(FLOW_INSTANCE_ID, flowInstanceId);
        body.put(FLOW_TYPE, flowType);
        try {
            HttpInvokeResult<Void> result = invokePostRequest(body);
            if (result.getCode() != HttpStatus.OK.value()) {
                log.error("调用应用清理接口失败, cause={}, statusCode = {}", JSONObject.toJSON(result), result.getCode());
            }
            return result;
        } catch (Exception exception) {
            log.error("调用应用清理接口失败", exception);
            return HttpInvokeResult.DEFAULT_INVOKE_ERROR;
        }
    }

    private String checkRemoteHost;

    @Override
    public String requestUrl() {
        return FlowUrlUtils.getFlowUrl(checkRemoteHost, CONTEXT_URL);
    }
}
