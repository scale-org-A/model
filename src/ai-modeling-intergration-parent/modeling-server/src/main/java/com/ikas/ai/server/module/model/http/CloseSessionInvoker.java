package com.ikas.ai.server.module.model.http;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.flow.http.HttpInvoker;
import com.ikas.ai.framework.model.HttpInvokeResult;
import com.ikas.ai.utils.FlowUrlUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

/**
 * @Description: 关闭session对象
 * @Author: qi.yilai
 * @Date: 2024年9月20日15:36:29
 * @Version: 1.0.0
 **/
@Slf4j
public class CloseSessionInvoker implements HttpInvoker<Boolean> {

    private static final String CONTEXT_URL = "/api/algorithm/app/close";

    public CloseSessionInvoker(String checkRemoteHost) {
        this.checkRemoteHost = checkRemoteHost;
    }

    public HttpInvokeResult<Boolean> invoke(JSONObject body) {
        try {
            HttpInvokeResult<Boolean> result = invokePostRequest(body);
            if (result.getCode() != HttpStatus.OK.value()) {
                log.error("调用应用资源接口失败, cause={}", JSONObject.toJSON(result));
            }
            return result;
        } catch (Exception exception) {
            return HttpInvokeResult.<Boolean>builder().code(HttpStatus.BAD_REQUEST.value()).message("调用接口异常").build();
        }
    }

    private String checkRemoteHost;

    @Override
    public String requestUrl() {
        return FlowUrlUtils.getFlowUrl(checkRemoteHost, CONTEXT_URL);
    }

}
