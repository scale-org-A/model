package com.ikas.ai.common.feign.interceptor;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import feign.RequestInterceptor;
import feign.RequestTemplate;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;

/**
 * @Description: 针对流程的feign拦截器
 * @Author: qi.yilai
 * @Date: 2023/10/24 18:00
 * @Version: 1.0.0
 **/
public class FeignFlowInterceptor implements RequestInterceptor {
    private static final String MODEL_PROC_DEF_ID = "modelProcDefId";

    @Override
    public void apply(RequestTemplate requestTemplate) {
        Map<String, Collection<String>> params = requestTemplate.queries();
        if (params.containsKey(MODEL_PROC_DEF_ID)) {
            requestTemplate.header(MODEL_PROC_DEF_ID, params.get(MODEL_PROC_DEF_ID).toArray(new String[0])[0]);
        }

        if (Objects.nonNull(requestTemplate.body()) && requestTemplate.body().length > 0) {
            JSONObject body = JSONObject.parseObject(new String(requestTemplate.body()));
            if (body.containsKey(MODEL_PROC_DEF_ID)) {
                requestTemplate.header(MODEL_PROC_DEF_ID, body.get(MODEL_PROC_DEF_ID).toString());
            }
        }

        Map<String, String> pathVariables = parsePathVariables(requestTemplate);
        if (pathVariables.containsKey(MODEL_PROC_DEF_ID)) {
            requestTemplate.header(MODEL_PROC_DEF_ID, pathVariables.get(MODEL_PROC_DEF_ID).toString());
        }

        boolean contain = requestTemplate.headers().containsKey(MODEL_PROC_DEF_ID);
        if (!contain) {
            throw new UnsupportedOperationException("[header]或[请求参数]或[路径参数]必须携带modelProcDefId");
        }
    }

    private Map<String, String> parsePathVariables(RequestTemplate requestTemplate) {
        Map<String, String> pathVariables = Maps.newHashMap();

        String originUrl = requestTemplate.methodMetadata().template().url();
        String url = requestTemplate.url();

        int index = originUrl.indexOf("?");
        if (index > 0) {
            originUrl = originUrl.substring(0, index);
        }

        index = url.indexOf("?");
        if (index > 0) {
            url = url.substring(0, index);
        }

        String[] pathSegments = url.split("/");
        String[] originPathSegments = originUrl.split("/");
        for (int i = 0 ; i < originPathSegments.length; i ++) {
            String segment = originPathSegments[i];
            if (segment.startsWith("{") && segment.endsWith("}")) {
                pathVariables.put(segment.substring(1, segment.length() -1), pathSegments[i]);
            }
        }
        return pathVariables;
    }
}
