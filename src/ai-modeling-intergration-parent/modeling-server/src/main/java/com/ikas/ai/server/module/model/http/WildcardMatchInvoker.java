package com.ikas.ai.server.module.model.http;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.flow.http.RandomHttpInvoker;
import com.ikas.ai.framework.model.HttpInvokeResult;
import com.ikas.ai.utils.FlowUrlUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

import java.util.List;

/**
 * @Description: 验证表达式接口
 * @Author: qi.yilai
 * @Date: 2022/10/21 16:06
 * @Version: 1.0.0
 **/
@Slf4j
public class WildcardMatchInvoker implements RandomHttpInvoker<JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/wildcard/match";

    public WildcardMatchInvoker(String checkRemoteHost) {
        this.checkRemoteHost = checkRemoteHost;
    }

    public HttpInvokeResult<JSONObject> invoke(List<String> columns, String expression, boolean caseSensitive) {
        JSONObject body = new JSONObject();
        body.put("data_columns", columns);
        body.put("expression", expression);
        body.put("ignore_case", caseSensitive);
        try {
            HttpInvokeResult<JSONObject> result = invokePostRequest(body);
            if (result.getCode() != HttpStatus.OK.value()) {
                log.error("调用应用资源接口失败, cause={}", JSONObject.toJSON(result));
            }
            return result;
        } catch (Exception exception) {
            return HttpInvokeResult.<JSONObject>builder().code(HttpStatus.BAD_REQUEST.value()).message("调用接口异常").build();
        }
    }

    private String checkRemoteHost;

    @Override
    public String requestUrl() {
        return FlowUrlUtils.getFlowUrl(checkRemoteHost, CONTEXT_URL);
    }


}
