package com.ikas.ai.server.module.model.http;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.flow.http.ArrayHttpInvoker;
import com.ikas.ai.framework.model.HttpInvokeArrayResult;
import com.ikas.ai.server.module.model.model.vo.ModelAppResourceVo;
import com.ikas.ai.utils.FlowUrlUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

import java.util.List;

/**
 * @Description: 应用资源接口
 *   <p>
 *     appName生成规则如下：
 *     建模流程：              tenantId_projectId_-1_flowInstanceId
 *     批处理、流处理、同步处理： tenantId_projectId_appId_0
 *  </p>
 * @Author: qi.yilai
 * @Date: 2022/10/21 16:06
 * @Version: 1.0.0
 **/
@Slf4j
public class AppResourceInvoker implements ArrayHttpInvoker<ModelAppResourceVo> {

    private static final String APP_NAMES = "appNames";
    private static final String CONTEXT_URL = "/api/algorithm/app/resource";

    public AppResourceInvoker(String checkRemoteHost) {
        this.checkRemoteHost = checkRemoteHost;
    }

    public HttpInvokeArrayResult<ModelAppResourceVo> invoke(List<String> appNames) {
        JSONObject body = new JSONObject();
        body.put(APP_NAMES, appNames);
        try {
            HttpInvokeArrayResult<ModelAppResourceVo> result = invokePostRequest(body);
            if (result.getCode() != HttpStatus.OK.value()) {
                log.error("调用应用资源接口失败, cause={}", JSONObject.toJSON(result));
            }
            return result;
        } catch (Exception exception) {
            return HttpInvokeArrayResult.<ModelAppResourceVo>builder().code(HttpStatus.BAD_REQUEST.value()).message("调用接口异常").build();
        }
    }

    private String checkRemoteHost;

    @Override
    public String requestUrl() {
        return FlowUrlUtils.getFlowUrl(checkRemoteHost, CONTEXT_URL);
    }
}
