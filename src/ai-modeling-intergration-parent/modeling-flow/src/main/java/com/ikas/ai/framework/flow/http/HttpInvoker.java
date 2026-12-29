package com.ikas.ai.framework.flow.http;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.exception.HttpTimeoutException;
import com.ikas.ai.framework.model.HttpInvokeResult;
import com.ikas.ai.utils.FlowRestTemplateUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.RetryCallback;
import org.springframework.retry.support.RetryTemplate;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;

/**
 * @Description: 调用http接口(默认采用flowId基于ip数组取模，进行黏连)
 * @Author: qi.yilai
 * @Date: 2022/10/21 11:40
 * @Version: 1.0.0
 **/
public interface HttpInvoker<T> {
    Logger logger = LoggerFactory.getLogger(HttpInvoker.class);
    String DATA = "data";

    /**
     * spring retry
     */
    RetryTemplate retryTemplate = RetryTemplate.builder().maxAttempts(3)
            .exponentialBackoff(3000, 2, 60000)
            .retryOn(Exception.class).build();

    /**
     * 接口调用
     * @param params
     * @return
     */
    default HttpInvokeResult<T> invokePostRequest(JSONObject params) throws Exception {
        long start = System.currentTimeMillis();
        logger.info("{} request url = {}, request params: {}", getClass().getSimpleName(), requestUrl(), params.toJSONString());
        // 重试机制
        return retryTemplate.execute((RetryCallback<HttpInvokeResult<T>, Exception>) ctx -> {
            ResponseEntity<JSONObject> jsonObjectHttpEntity = FlowRestTemplateUtil.post(requestUrl(), params, JSONObject.class);
            if (jsonObjectHttpEntity.getStatusCode() == HttpStatus.REQUEST_TIMEOUT ||
                    jsonObjectHttpEntity.getStatusCode() == HttpStatus.GATEWAY_TIMEOUT ||
                    jsonObjectHttpEntity.getStatusCode() == HttpStatus.BAD_GATEWAY ||
                    jsonObjectHttpEntity.getStatusCode() == HttpStatus.SERVICE_UNAVAILABLE) {
                logger.info("请求超时，{}", jsonObjectHttpEntity);
                throw new HttpTimeoutException("请求超时");
            }
            JSONObject body = jsonObjectHttpEntity.getBody();
            long end = System.currentTimeMillis();
            logger.info("{} request url = {} result: {}, spend={}ms", getClass().getSimpleName(), requestUrl(), Objects.isNull(body) ? "" : body.toJSONString(), (end - start));
            Object data = body.get(DATA);
            HttpInvokeResult<T> result = JSONObject.toJavaObject(body, HttpInvokeResult.class);
            result.setData(convert(data));
            return result;
        });
    }

    default HttpInvokeResult<T> invokeGetRequest(Map<String, Object> params) throws Exception {
        long start = System.currentTimeMillis();
        logger.info("{} request url = {}, request params: {}", getClass().getSimpleName(), requestUrl(), JSON.toJSON(params));
        // 重试机制
        return retryTemplate.execute((RetryCallback<HttpInvokeResult<T>, Exception>) ctx -> {
            ResponseEntity<JSONObject> jsonObjectHttpEntity = FlowRestTemplateUtil.get(requestUrl(), JSONObject.class,  params);
            if (jsonObjectHttpEntity.getStatusCode() == HttpStatus.REQUEST_TIMEOUT ||
                    jsonObjectHttpEntity.getStatusCode() == HttpStatus.GATEWAY_TIMEOUT ||
                    jsonObjectHttpEntity.getStatusCode() == HttpStatus.BAD_GATEWAY ||
                    jsonObjectHttpEntity.getStatusCode() == HttpStatus.SERVICE_UNAVAILABLE) {
                logger.info("请求超时，{}", jsonObjectHttpEntity);
                throw new HttpTimeoutException("请求超时");
            }
            JSONObject body = jsonObjectHttpEntity.getBody();
            long end = System.currentTimeMillis();
            logger.info("{} request url = {} result: {}, spend={}ms", getClass().getSimpleName(), requestUrl(), Objects.isNull(body) ? "" : body.toJSONString(), (end - start));
            Object data = body.get(DATA);
            HttpInvokeResult<T> result = JSONObject.toJavaObject(body, HttpInvokeResult.class);
            result.setData(convert(data));
            return result;
        });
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
        Class<?> element = null;

        if (argType instanceof Class) {
            // 普通泛型 xxInvoker<T>
            clazz  = (Class<T>)(type.getActualTypeArguments()[0]);
        } else {
            type = (ParameterizedType)type.getActualTypeArguments()[0];
            clazz = (Class<T>)type.getRawType();
            element = (Class<T>)type.getActualTypeArguments()[0];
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
        }  else if (data instanceof JSONArray) {
            if (JSONArray.class.isAssignableFrom(clazz)) {
                return (T)data;
            } else {
                List<?> list =  JSON.parseArray(data.toString(), element);
                return (T)list;
            }
        } else if (data instanceof ArrayList) {
            List<?> list =  JSON.parseArray(JSON.toJSONString(data), element);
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
}
