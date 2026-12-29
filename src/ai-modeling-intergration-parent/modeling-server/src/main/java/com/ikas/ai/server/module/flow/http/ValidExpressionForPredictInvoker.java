package com.ikas.ai.server.module.flow.http;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.flow.http.RandomHttpInvoker;
import com.ikas.ai.framework.model.HttpInvokeResult;
import com.ikas.ai.utils.FlowUrlUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

import java.util.List;

/**
 * 条件判断表达式检验
 */
@Slf4j
public class ValidExpressionForPredictInvoker implements RandomHttpInvoker<List<JSONObject>> {

    private static final String CONTEXT_URL = "/api/algorithm/valid/expressionForPredict";
    private static final String EXPRESSIONS = "expressions";

    public ValidExpressionForPredictInvoker(String checkRemoteHost) {
        this.checkRemoteHost = checkRemoteHost;
    }

    public HttpInvokeResult<List<JSONObject>> invoke(List<String> expressions) {
        JSONObject body = new JSONObject();
        body.put(EXPRESSIONS, expressions);
        try {
            HttpInvokeResult<List<JSONObject>> result = invokePostRequest(body);
            if (result.getCode() != HttpStatus.OK.value()) {
                log.error("调用应用资源接口失败, cause={}", JSONObject.toJSON(result));
            }
            return result;
        } catch (Exception exception) {
            return HttpInvokeResult.<List<JSONObject>>builder().code(HttpStatus.BAD_REQUEST.value()).message("调用接口异常").build();
        }
    }

    private String checkRemoteHost;

    @Override
    public String requestUrl() {
        return FlowUrlUtils.getFlowUrl(checkRemoteHost, CONTEXT_URL);
    }
}
