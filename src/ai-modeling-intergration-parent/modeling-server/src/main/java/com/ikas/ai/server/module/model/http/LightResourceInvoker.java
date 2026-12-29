package com.ikas.ai.server.module.model.http;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.flow.http.ArrayHttpInvoker;
import com.ikas.ai.framework.model.HttpInvokeArrayResult;
import com.ikas.ai.utils.FlowUrlUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

/**
 * @Description: 获取轻量资源
 * @Author: qi.yilai
 * @Date: 2024/9/20 15:47
 * @Version: 1.0.0
 **/
@Slf4j
public class LightResourceInvoker implements ArrayHttpInvoker<JSONObject> {

    private static final String CONTEXT_URL = "/api/algorithm/app/resource/light";

    public LightResourceInvoker(String checkRemoteHost) {
        this.checkRemoteHost = checkRemoteHost;
    }

    public HttpInvokeArrayResult<JSONObject> invoke() {
        try {
            HttpInvokeArrayResult<JSONObject> result = invokeGetRequest(new JSONObject());
            if (result.getCode() != HttpStatus.OK.value()) {
                log.error("调用应用资源接口失败, cause={}", JSONObject.toJSON(result));
            }
            return result;
        } catch (Exception exception) {
            return HttpInvokeArrayResult.<JSONObject>builder().code(HttpStatus.BAD_REQUEST.value()).message("调用接口异常").build();
        }
    }

    private String checkRemoteHost;

    @Override
    public String requestUrl() {
        return FlowUrlUtils.getFlowUrl(checkRemoteHost, CONTEXT_URL);
    }
}
