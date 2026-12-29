package com.ikas.ai.framework.flow.http;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.HttpInvokeResult;
import com.ikas.ai.framework.node.Node;
import com.ikas.ai.utils.FlowUrlUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

/**
 * @Description: 节点强制停止调用http
 * @Author: qi.yilai
 * @Date: 2022/10/21 16:07
 * @Version: 1.0.0
 **/
@Slf4j
public class NodeForceStopInvoker implements HttpInvoker<Boolean> {

    private static final String FLOW_ID = "flow_id";
    private static final String FLOW_INSTANCE_ID = "flow_instance_id";
    private static final String NODE_ID = "node_id";
    private static final String NODE_INSTANCE_ID = "node_instance_id";
    private static final String PROJECT_ID = "project_id";
    private static final String CONTEXT_URL = "/api/algorithm/stop";
    private static final String TENANT_ID = "tenant_id";
    private static final String APP_ID = "app_id";
    private static final String FLOW_TYPE = "flow_type";

    public NodeForceStopInvoker(String checkRemoteHost) {
        this.checkRemoteHost = checkRemoteHost;
    }

    public HttpInvokeResult<Boolean> invoke(Long tenantId, Long projectId, Long flowId, Long flowInstanceId, long nodeId, long nodeInstanceId, Long appId, String flowType) {
        JSONObject body = new JSONObject();
        body.put(PROJECT_ID, projectId);
        body.put(FLOW_ID, flowId);
        body.put(FLOW_INSTANCE_ID, flowInstanceId);
        body.put(NODE_ID, nodeId);
        body.put(NODE_INSTANCE_ID, nodeInstanceId);
        body.put(TENANT_ID, tenantId);
        body.put(APP_ID, appId);
        body.put(FLOW_TYPE, flowType);
        try {
            HttpInvokeResult<Boolean> result = invokePostRequest(body);
            if (result.getCode() != HttpStatus.OK.value()) {
                log.error("调用算法停止接口失败, cause={}", JSONObject.toJSON(result));
                return HttpInvokeResult.DEFAULT_STOP_NODE_ERROR;
            }
            return result;
        } catch (Exception exception) {
            return HttpInvokeResult.DEFAULT_STOP_NODE_ERROR;
        }
    }

    public HttpInvokeResult<Boolean> invoke(Flow flow, Node node) {
        return invoke(flow.tenantId(), node.projectId(), node.flowId(), node.flowInstanceId(), node.nodeId(), node.instanceId(), flow.appId(), flow.type().name());
    }

    private String checkRemoteHost;

    @Override
    public String requestUrl() {
        return FlowUrlUtils.getFlowUrl(checkRemoteHost, CONTEXT_URL);
    }
}
