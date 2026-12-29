package com.ikas.ai.server.module.model.http;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.flow.http.ArrayHttpInvoker;
import com.ikas.ai.framework.model.HttpInvokeArrayResult;
import com.ikas.ai.server.module.model.model.vo.ModelTenantResourceVo;
import com.ikas.ai.utils.FlowUrlUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

/**
 * @Description: 租户资源接口
 * @Author: qi.yilai
 * @Date: 2022/10/21 16:06
 * @Version: 1.0.0
 **/
@Slf4j
public class TenantResourceInvoker implements ArrayHttpInvoker<ModelTenantResourceVo> {

    private static final String TENANT_ID = "tenant_id";
    private static final String CONTEXT_URL = "/api/algorithm/tenant/resource";

    public TenantResourceInvoker(String checkRemoteHost) {
        this.checkRemoteHost = checkRemoteHost;
    }

    public HttpInvokeArrayResult<ModelTenantResourceVo> invoke(Long tenantId) {
        JSONObject body = new JSONObject();
        body.put(TENANT_ID, tenantId);
        try {
            HttpInvokeArrayResult<ModelTenantResourceVo> result = invokePostRequest(body);
            if (result.getCode() != HttpStatus.OK.value()) {
                log.error("调用应用资源接口失败, cause={}", JSONObject.toJSON(result));
            }
            return result;
        } catch (Exception exception) {
            return HttpInvokeArrayResult.<ModelTenantResourceVo>builder().code(HttpStatus.BAD_REQUEST.value()).message("调用接口异常").build();
        }
    }

    private String checkRemoteHost;

    @Override
    public String requestUrl() {
        return FlowUrlUtils.getFlowUrl(checkRemoteHost, CONTEXT_URL);
    }


}
