package com.ikas.ai.framework.flow.http;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.ikas.ai.common.model.TriangleTunple;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.framework.exception.HttpTimeoutException;
import com.ikas.ai.framework.model.HttpInvokeArrayResult;
import com.ikas.ai.framework.model.HttpInvokeResult;
import com.ikas.ai.utils.RestTemplateUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.RetryCallback;
import org.springframework.retry.support.RetryTemplate;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;

/**
 * @ClassName: ArrayHttpInvoker
 * @description: 主要是针对多个ip同时调用，返回结构进行合并返回
 * @author: qi.yilai
 * @create: 2024-12-25 14:48
 */
public interface ArrayHttpInvoker<T> {
    Logger logger = LoggerFactory.getLogger(HttpInvoker.class);

    String HTTP_PROTOCOL_START = "HTTP://";
    String HTTPS_PROTOCOL_START = "HTTPS://";
    String CONTEXT_SPLIT = "/";
    String DATA = "data";

    /**
     * spring retry
     */
    RetryTemplate retryTemplate = RetryTemplate.builder().maxAttempts(3)
            .exponentialBackoff(3000, 2, 60000)
            .retryOn(Exception.class).build();


    default HttpInvokeArrayResult<T> invokeRequest0(JSONObject params, HttpMethod method) throws Exception  {
        HttpInvokeArrayResult<T> results = new HttpInvokeArrayResult();
        results.setCode(HttpStatus.OK.value());

        TriangleTunple<String, String, String> triangleTunple = parseHosts(requestUrl());
        String[] urls = getRealUrl(triangleTunple);
        for (String url : urls) {
            long start = System.currentTimeMillis();
            logger.info("{} request url = {}, request params: {}", getClass().getSimpleName(), url, params.toJSONString());
            HttpInvokeResult<T> result = null;
            // 重试机制
            try {
                result = retryTemplate.execute((RetryCallback<HttpInvokeResult<T>, Exception>) ctx -> {
                    ResponseEntity<JSONObject> jsonObjectHttpEntity = null;
                    if (method == HttpMethod.GET) {
                        jsonObjectHttpEntity = RestTemplateUtil.get(url, JSONObject.class, params);
                    } else if (method == HttpMethod.POST) {
                        jsonObjectHttpEntity = RestTemplateUtil.post(url, params, JSONObject.class);
                    } else if (method == HttpMethod.DELETE) {
                        jsonObjectHttpEntity = RestTemplateUtil.delete(url, JSONObject.class, params);
                    }
                    if (jsonObjectHttpEntity.getStatusCode() == HttpStatus.REQUEST_TIMEOUT ||
                            jsonObjectHttpEntity.getStatusCode() == HttpStatus.GATEWAY_TIMEOUT ||
                            jsonObjectHttpEntity.getStatusCode() == HttpStatus.BAD_GATEWAY ||
                            jsonObjectHttpEntity.getStatusCode() == HttpStatus.SERVICE_UNAVAILABLE) {
                        logger.info("请求超时，{}", jsonObjectHttpEntity);
                        throw new HttpTimeoutException("请求超时");
                    }
                    JSONObject body = jsonObjectHttpEntity.getBody();
                    long end = System.currentTimeMillis();
                    logger.info("{} request url = {} result: {}, spend={}ms", getClass().getSimpleName(), url, Objects.isNull(body) ? "" : body.toJSONString(), (end - start));
                    Object data = body.get(DATA);
                    HttpInvokeResult<T> tmpResult = JSONObject.toJavaObject(body, HttpInvokeResult.class);
                    tmpResult.setData(convert(data));
                    return tmpResult;
                });
            } catch (Exception e) {
                if (!allowError()) {
                    throw e;
                } else {
                    logger.error("{} request url = {} error", getClass().getSimpleName(), url, e);
                    continue;
                }
            }
            if (result.getCode() == HttpStatus.OK.value()) {
                List<T> data = results.getData();
                if (Objects.isNull(data)) {
                    data = Lists.newArrayList();
                }
                if (result.getData() instanceof List) {
                    data.addAll((List)result.getData());
                } else if (result.getData() instanceof Set) {
                    data.addAll((Set)result.getData());
                } else if (Objects.nonNull(result.getData())){
                    data.add(result.getData());
                }
                results.setData(data);
            } else if (!allowError()) {
                results.setCode(HttpStatus.BAD_REQUEST.value());
                results.setMessage(StringUtils.isNotEmpty(result.getMessage()) ? result.getMessage() : String.format("请求%s异常,返回状态码%d", url, results.getCode()));
                return results;
            }
        }
        return results;
    }

    /**
     * 允许调用部分url调用错误
     * @return
     */
    default boolean allowError() {
        return true;
    }

    /**
     * 接口Post调用
     * @param params
     * @return
     */
    default HttpInvokeArrayResult<T> invokePostRequest(JSONObject params) throws Exception {
        return invokeRequest0(params, HttpMethod.POST);
    }

    /**
     * 调用Get请求
     *
     * @param params
     * @return
     * @throws Exception
     */
    default HttpInvokeArrayResult<T> invokeGetRequest(Map<String, Object> params) throws Exception {
        return invokeRequest0(new JSONObject(params), HttpMethod.GET);
    }

    /**
     * 请求的 requestUrl
     * @return
     */
    String requestUrl();

    /**
     * 类型转换
     *
     * @param data
     * @return
     */
    default T convert(Object data) {
        ParameterizedType type = (ParameterizedType)(getClass().getGenericInterfaces()[0]);
        Type argType = type.getActualTypeArguments()[0];

        Class<T> clazz;
        if (argType instanceof Class) {
            // 普通泛型 xxInvoker<T>
            clazz  = (Class<T>)(type.getActualTypeArguments()[0]);
        } else {
            throw new BusinessException("ArrayHttpInvoker<T>泛型T只支持普通类型，不支持集合");
        }

        if (Objects.isNull(data) || clazz == Void.class) {
            return null;
        }
        if (data instanceof JSONObject) {
            return ((JSONObject) data).toJavaObject(clazz);
        } else if (data instanceof LinkedHashMap) {
            return JSON.parseObject(JSON.toJSONString(data)).toJavaObject(clazz);
        } else if (data instanceof HashMap) {
            return new JSONObject((HashMap)data).toJavaObject(clazz);
        } else if (data instanceof JSONArray) {
            List<?> list =  JSON.parseArray(data.toString(), clazz);
            return (T)list;
        } else if (data instanceof ArrayList) {
            List<?> list =  JSON.parseArray(JSON.toJSONString(data), clazz);
            return (T)list;
        } else {
            String tmp = data.toString();
            if (clazz == Byte.class) {
                return (T)Byte.valueOf(tmp);
            } else if (clazz == Short.class) {
                return (T)Short.valueOf(tmp);
            }  else if (clazz == Integer.class) {
                return (T)Integer.valueOf(tmp);
            } else if (clazz == Long.class) {
                return (T)Long.valueOf(tmp);
            } else if (clazz == Boolean.class) {
                return (T)Boolean.valueOf(tmp);
            } else if (clazz == String.class) {
                return (T)tmp;
            } else {
                throw new UnsupportedOperationException(String.format("data 无法转换，type=%s -> targetType=%s", data.getClass().getSimpleName(), clazz.getSimpleName()));
            }
        }
    }

    static TriangleTunple<String, String, String> parseHosts(String url) {
        String protocol = "";
        String context;
        int startIndex  = 0;

        if (url.toUpperCase().startsWith(HTTP_PROTOCOL_START)) {
            startIndex = HTTP_PROTOCOL_START.length();
            protocol = HTTP_PROTOCOL_START.toLowerCase();
        } else if (url.toUpperCase().startsWith(HTTPS_PROTOCOL_START)) {
            startIndex = HTTPS_PROTOCOL_START.length();
            protocol = HTTPS_PROTOCOL_START.toLowerCase();
        } else {
            startIndex = 0;
        }
        int endIndex = url.indexOf(CONTEXT_SPLIT, startIndex);
        if (endIndex == -1) {
            endIndex = url.length();
        }
        String hosts = url.substring(startIndex, endIndex);
        context = url.substring(endIndex);

        if (logger.isDebugEnabled()) {
            logger.debug("parse url host = {}", hosts);
        }
        return TriangleTunple.of(protocol, hosts, context);
    }

    /**
     * 返回所有的真实url数组
     *
     * @param triangleTunple
     * @return
     */
    static String[] getRealUrl(TriangleTunple<String, String, String> triangleTunple) {
        String[] hosts = StringUtils.split(triangleTunple.getData2(), ",");
        String[] urls = new String[hosts.length];
        for (int i = 0; i < hosts.length; i++) {
            urls[i] = triangleTunple.getData1() + hosts[i] + triangleTunple.getData3();
        }
        return urls;
    }
}