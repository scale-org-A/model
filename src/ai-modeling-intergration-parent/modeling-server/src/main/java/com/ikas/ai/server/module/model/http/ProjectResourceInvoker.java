package com.ikas.ai.server.module.model.http;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.flow.http.ArrayHttpInvoker;
import com.ikas.ai.framework.model.HttpInvokeArrayResult;
import com.ikas.ai.server.module.model.model.vo.ModelProjectResourceVo;
import com.ikas.ai.utils.FlowUrlUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

/**
 * @Description: 工程资源接口
 * @Author: qi.yilai
 * @Date: 2022/10/21 16:06
 * @Version: 1.0.0
 **/
@Slf4j
public class ProjectResourceInvoker implements ArrayHttpInvoker<ModelProjectResourceVo> {

    private static final String TENANT_ID = "tenant_id";
    private static final String PROJECT_ID = "project_id";
    private static final String CONTEXT_URL = "/api/algorithm/project/resource";

    public ProjectResourceInvoker(String checkRemoteHost) {
        this.checkRemoteHost = checkRemoteHost;
    }

    public HttpInvokeArrayResult<ModelProjectResourceVo> invoke(Long tenantId, Long projectId) {
        JSONObject body = new JSONObject();
        body.put(TENANT_ID, tenantId);
        body.put(PROJECT_ID, projectId);
        try {
            HttpInvokeArrayResult<ModelProjectResourceVo> result = invokePostRequest(body);
            if (result.getCode() != HttpStatus.OK.value()) {
                log.error("调用应用资源接口失败, cause={}", JSONObject.toJSON(result));
            }
            return result;
        } catch (Exception exception) {
            return HttpInvokeArrayResult.<ModelProjectResourceVo>builder().code(HttpStatus.BAD_REQUEST.value()).message("调用接口异常").build();
        }
    }

    private String checkRemoteHost;

    @Override
    public String requestUrl() {
        return FlowUrlUtils.getFlowUrl(checkRemoteHost, CONTEXT_URL);
    }
}
