package com.ikas.ai.utils;

import org.apache.commons.lang3.StringUtils;

/**
 * @ClassName: FlowUrlUtils
 * @description: 流程引擎处理 url
 * @author: qi.yilai
 * @create: 2025-07-01 15:22
 */
public class FlowUrlUtils {
    private static final String CONTEXT_URL = "context_url";
    /**
     * 开始占位符
     */
    public static final String PLACEHOLDER_PREFIX = "{";
    /**
     * 结束占位符
     */
    public static final String PLACEHOLDER_SUFFIX = "}";

    private static final char CONTEXT_SPLIT = '/';

    public static String getFlowUrl(String url, String contextUrl) {
        if (url == null || StringUtils.isEmpty(url) || StringUtils.isEmpty(contextUrl)) {
            return url;
        }
        StringBuffer buf = new StringBuffer(url);
        int startIndex = buf.indexOf(PLACEHOLDER_PREFIX);
        if (startIndex == -1) {
            return url;
        }
        int endIndex = buf.indexOf(PLACEHOLDER_SUFFIX, startIndex + PLACEHOLDER_PREFIX.length());
        if (endIndex == -1) {
            return url;
        }
        String placeholder = buf.substring(startIndex + PLACEHOLDER_PREFIX.length(), endIndex);
        if (placeholder.equals(CONTEXT_URL)) {
            if (url.charAt(startIndex - 1) == CONTEXT_SPLIT && contextUrl.startsWith(String.valueOf(CONTEXT_SPLIT))) {
                startIndex = startIndex - 1;
            }
            buf.replace(startIndex, endIndex + PLACEHOLDER_SUFFIX.length(), contextUrl);
        }
        return buf.toString();
    }

    public static void main(String[] args) {
        System.out.println(getFlowUrl("http://192.168.1.1:8080/flow/api/{context_url}?weight=xxx", "/v1/flow/start"));
        System.out.println(getFlowUrl("http://192.168.1.1:8080/flow/api/{context_url}?weight=xxx", "v1/flow/start"));
        System.out.println(getFlowUrl("http://192.168.1.1:8080,192.168.1.2:8081/flow/api/{context_url}?weight=xxx", "v1/flow/start"));
    }
}