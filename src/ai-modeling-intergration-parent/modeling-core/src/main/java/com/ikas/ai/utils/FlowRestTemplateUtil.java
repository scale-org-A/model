package com.ikas.ai.utils;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.ikas.ai.common.model.BinaryTuple;
import com.ikas.ai.common.model.TriangleTunple;
import com.ikas.ai.common.utils.CollectionUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestTemplate;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * RestTemplate 针对流程引擎远程调用工具类
 *
 * @author yilai.qi
 * @createDate 2020-12-07
 */
@Slf4j
public class FlowRestTemplateUtil {

    private static final RestTemplate restTemplate = createRestTemplate();
    private static final String FLOW_ID = "flow_id";
    private static final String WEIGHT = "weight";
    private static final String APP_ID = "app_id";
    private static final String HTTP = "http";
    private static final String HTTPS = "https";

    private static final String HTTP_PROTOCOL_START = "HTTP://";
    private static final String HTTPS_PROTOCOL_START = "HTTPS://";
    private static final String CONTEXT_SPLIT = "/";
    private static final String COMMA = ",";
    private static final String QUES_MARK = "?";
    private static final String QUERY_SPLIT = "&";
    private static final String EQUALS = "=";
    private static final Pattern PARAM_PLACE_HOLDER_PATTERN = Pattern.compile("^\\{.+\\}$");

    private static RestTemplate createRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.getMessageConverters().set(1, new StringHttpMessageConverter(StandardCharsets.UTF_8)); //
        restTemplate.setRequestFactory(simpleClientHttpRequestFactory());
        return restTemplate;
    }

    private static ClientHttpRequestFactory simpleClientHttpRequestFactory(){
        return new HttpComponentsClientHttpRequestFactory(httpClient());
    }

    private static CloseableHttpClient httpClient() {
        Registry<ConnectionSocketFactory> registry = RegistryBuilder.<ConnectionSocketFactory>create()
                .register(HTTP, PlainConnectionSocketFactory.getSocketFactory())
                .register(HTTPS, SSLConnectionSocketFactory.getSocketFactory())
                .build();
        PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager(registry);
        connectionManager.setMaxTotal(200);
        connectionManager.setDefaultMaxPerRoute(50);

        RequestConfig requestConfig = RequestConfig.custom()
                .setSocketTimeout(30000)
                .setConnectTimeout(30000)
                .setConnectionRequestTimeout(60000)
                .build();

        return HttpClientBuilder.create()
                .setDefaultRequestConfig(requestConfig)
                .setConnectionManager(connectionManager)
                .build();
    }

    // ----------------------------------GET-------------------------------------------------------

    /**
     * GET请求调用方式
     *
     * @param url          请求URL
     * @param responseType 返回对象类型
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> get(String url, Class<T> responseType) {
        url = getRealUrl(url, null, null, null, null);
        return restTemplate.getForEntity(url, responseType);
    }

    /**
     * GET请求调用方式
     *
     * @param url          请求URL
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，按顺序依次对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> get(String url, Class<T> responseType, Object... uriVariables) {
        url = getRealUrl(url, null, null, null, uriVariables);
        return restTemplate.getForEntity(url, responseType, uriVariables);
    }

    /**
     * GET请求调用方式
     *
     * @param url          请求URL
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，与Map中的key对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> get(String url, Class<T> responseType, Map<String, ?> uriVariables) {
        url = getRealUrl(url, null, null, uriVariables, null);
        return restTemplate.getForEntity(url, responseType, uriVariables);
    }

    /**
     * 带请求头的GET请求调用方式
     *
     * @param url          请求URL
     * @param headers      请求头参数
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，按顺序依次对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> get(String url, Map<String, String> headers, Class<T> responseType, Object... uriVariables) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setAll(headers);
        return get(url, httpHeaders, responseType, uriVariables);
    }

    /**
     * 带请求头的GET请求调用方式
     *
     * @param url          请求URL
     * @param headers      请求头参数
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，按顺序依次对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> get(String url, HttpHeaders headers, Class<T> responseType, Object... uriVariables) {
        HttpEntity<?> requestEntity = new HttpEntity<>(headers);
        return exchange(url, HttpMethod.GET, requestEntity, responseType, uriVariables);
    }

    /**
     * 带请求头的GET请求调用方式
     *
     * @param url          请求URL
     * @param headers      请求头参数
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，与Map中的key对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> get(String url, Map<String, String> headers, Class<T> responseType, Map<String, ?> uriVariables) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setAll(headers);
        return get(url, httpHeaders, responseType, uriVariables);
    }

    /**
     * 带请求头的GET请求调用方式
     *
     * @param url          请求URL
     * @param headers      请求头参数
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，与Map中的key对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> get(String url, HttpHeaders headers, Class<T> responseType, Map<String, ?> uriVariables) {
        HttpEntity<?> requestEntity = new HttpEntity<>(headers);
        return exchange(url, HttpMethod.GET, requestEntity, responseType, uriVariables);
    }

    // ----------------------------------POST-------------------------------------------------------

    /**
     * POST请求调用方式
     *
     * @param url          请求URL
     * @param responseType 返回对象类型
     * @return
     */
    public static <T> ResponseEntity<T> post(String url, Class<T> responseType) {
        url = getRealUrl(url, null, null, null, null);
        return restTemplate.postForEntity(url, HttpEntity.EMPTY, responseType);
    }

    /**
     * POST请求调用方式
     *
     * @param url          请求URL
     * @param requestBody  请求参数体
     * @param responseType 返回对象类型
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> post(String url, Object requestBody, Class<T> responseType) {
        url = getRealUrl(url, null, requestBody, null, null);
        return restTemplate.postForEntity(url, requestBody, responseType);
    }

    /**
     * POST请求调用方式
     *
     * @param url          请求URL
     * @param requestBody  请求参数体
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，按顺序依次对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> post(String url, Object requestBody, Class<T> responseType, Object... uriVariables) {
        url = getRealUrl(url, null, requestBody, null, uriVariables);
        return restTemplate.postForEntity(url, requestBody, responseType, uriVariables);
    }

    /**
     * POST请求调用方式
     *
     * @param url          请求URL
     * @param requestBody  请求参数体
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，与Map中的key对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> post(String url, Object requestBody, Class<T> responseType, Map<String, ?> uriVariables) {
        url = getRealUrl(url, null, requestBody, uriVariables, null);
        return restTemplate.postForEntity(url, requestBody, responseType, uriVariables);
    }

    /**
     * 带请求头的POST请求调用方式
     *
     * @param url          请求URL
     * @param headers      请求头参数
     * @param requestBody  请求参数体
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，按顺序依次对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> post(String url, Map<String, String> headers, Object requestBody, Class<T> responseType, Object... uriVariables) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setAll(headers);
        return post(url, httpHeaders, requestBody, responseType, uriVariables);
    }

    /**
     * 带请求头的POST请求调用方式
     *
     * @param url          请求URL
     * @param headers      请求头参数
     * @param requestBody  请求参数体
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，按顺序依次对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> post(String url, HttpHeaders headers, Object requestBody, Class<T> responseType, Object... uriVariables) {
        HttpEntity<Object> requestEntity = new HttpEntity<Object>(requestBody, headers);
        return post(url, requestEntity, responseType, uriVariables);
    }

    /**
     * 带请求头的POST请求调用方式
     *
     * @param url          请求URL
     * @param headers      请求头参数
     * @param requestBody  请求参数体
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，与Map中的key对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> post(String url, Map<String, String> headers, Object requestBody, Class<T> responseType, Map<String, ?> uriVariables) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setAll(headers);
        return post(url, httpHeaders, requestBody, responseType, uriVariables);
    }

    /**
     * 带请求头的POST请求调用方式
     *
     * @param url          请求URL
     * @param headers      请求头参数
     * @param requestBody  请求参数体
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，与Map中的key对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> post(String url, HttpHeaders headers, Object requestBody, Class<T> responseType, Map<String, ?> uriVariables) {
        HttpEntity<Object> requestEntity = new HttpEntity<Object>(requestBody, headers);
        return post(url, requestEntity, responseType, uriVariables);
    }

    /**
     * 自定义请求头和请求体的POST请求调用方式
     *
     * @param url           请求URL
     * @param requestEntity 请求头和请求体封装对象
     * @param responseType  返回对象类型
     * @param uriVariables  URL中的变量，按顺序依次对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> post(String url, HttpEntity<?> requestEntity, Class<T> responseType, Object... uriVariables) {
        url = getRealUrl(url, requestEntity.getHeaders(), requestEntity.getBody(), null, uriVariables);
        return restTemplate.exchange(url, HttpMethod.POST, requestEntity, responseType, uriVariables);
    }

    /**
     * 自定义请求头和请求体的POST请求调用方式
     *
     * @param url           请求URL
     * @param requestEntity 请求头和请求体封装对象
     * @param responseType  返回对象类型
     * @param uriVariables  URL中的变量，与Map中的key对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> post(String url, HttpEntity<?> requestEntity, Class<T> responseType, Map<String, ?> uriVariables) {
        url = getRealUrl(url, requestEntity.getHeaders(), requestEntity.getBody(), uriVariables, null);
        return restTemplate.exchange(url, HttpMethod.POST, requestEntity, responseType, uriVariables);
    }

    // ----------------------------------PUT-------------------------------------------------------

    /**
     * PUT请求调用方式
     *
     * @param url          请求URL
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，按顺序依次对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> put(String url, Class<T> responseType, Object... uriVariables) {
        return put(url, HttpEntity.EMPTY, responseType, uriVariables);
    }

    /**
     * PUT请求调用方式
     *
     * @param url          请求URL
     * @param requestBody  请求参数体
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，按顺序依次对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> put(String url, Object requestBody, Class<T> responseType, Object... uriVariables) {
        HttpEntity<Object> requestEntity = new HttpEntity<Object>(requestBody);
        return put(url, requestEntity, responseType, uriVariables);
    }

    /**
     * PUT请求调用方式
     *
     * @param url          请求URL
     * @param requestBody  请求参数体
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，与Map中的key对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> put(String url, Object requestBody, Class<T> responseType, Map<String, ?> uriVariables) {
        HttpEntity<Object> requestEntity = new HttpEntity<Object>(requestBody);
        return put(url, requestEntity, responseType, uriVariables);
    }

    /**
     * 带请求头的PUT请求调用方式
     *
     * @param url          请求URL
     * @param headers      请求头参数
     * @param requestBody  请求参数体
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，按顺序依次对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> put(String url, Map<String, String> headers, Object requestBody, Class<T> responseType, Object... uriVariables) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setAll(headers);
        return put(url, httpHeaders, requestBody, responseType, uriVariables);
    }

    /**
     * 带请求头的PUT请求调用方式
     *
     * @param url          请求URL
     * @param headers      请求头参数
     * @param requestBody  请求参数体
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，按顺序依次对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> put(String url, HttpHeaders headers, Object requestBody, Class<T> responseType, Object... uriVariables) {
        HttpEntity<Object> requestEntity = new HttpEntity<Object>(requestBody, headers);
        return put(url, requestEntity, responseType, uriVariables);
    }

    /**
     * 带请求头的PUT请求调用方式
     *
     * @param url          请求URL
     * @param headers      请求头参数
     * @param requestBody  请求参数体
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，与Map中的key对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> put(String url, Map<String, String> headers, Object requestBody, Class<T> responseType, Map<String, ?> uriVariables) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setAll(headers);
        return put(url, httpHeaders, requestBody, responseType, uriVariables);
    }

    /**
     * 带请求头的PUT请求调用方式
     *
     * @param url          请求URL
     * @param headers      请求头参数
     * @param requestBody  请求参数体
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，与Map中的key对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> put(String url, HttpHeaders headers, Object requestBody, Class<T> responseType, Map<String, ?> uriVariables) {
        HttpEntity<Object> requestEntity = new HttpEntity<Object>(requestBody, headers);
        return put(url, requestEntity, responseType, uriVariables);
    }

    /**
     * 自定义请求头和请求体的PUT请求调用方式
     *
     * @param url           请求URL
     * @param requestEntity 请求头和请求体封装对象
     * @param responseType  返回对象类型
     * @param uriVariables  URL中的变量，按顺序依次对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> put(String url, HttpEntity<?> requestEntity, Class<T> responseType, Object... uriVariables) {
        url = getRealUrl(url, requestEntity.getHeaders(), requestEntity.getBody(), null, uriVariables);
        return restTemplate.exchange(url, HttpMethod.PUT, requestEntity, responseType, uriVariables);
    }

    /**
     * 自定义请求头和请求体的PUT请求调用方式
     *
     * @param url           请求URL
     * @param requestEntity 请求头和请求体封装对象
     * @param responseType  返回对象类型
     * @param uriVariables  URL中的变量，与Map中的key对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> put(String url, HttpEntity<?> requestEntity, Class<T> responseType, Map<String, ?> uriVariables) {
        url = getRealUrl(url, requestEntity.getHeaders(), requestEntity.getBody(), uriVariables, null);
        return restTemplate.exchange(url, HttpMethod.PUT, requestEntity, responseType, uriVariables);
    }

    // ----------------------------------DELETE-------------------------------------------------------

    /**
     * DELETE请求调用方式
     *
     * @param url          请求URL
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，按顺序依次对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> delete(String url, Class<T> responseType, Object... uriVariables) {
        return delete(url, HttpEntity.EMPTY, responseType, uriVariables);
    }

    /**
     * DELETE请求调用方式
     *
     * @param url          请求URL
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，与Map中的key对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> delete(String url, Class<T> responseType, Map<String, ?> uriVariables) {
        return delete(url, HttpEntity.EMPTY, responseType, uriVariables);
    }

    /**
     * DELETE请求调用方式
     *
     * @param url          请求URL
     * @param requestBody  请求参数体
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，按顺序依次对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> delete(String url, Object requestBody, Class<T> responseType, Object... uriVariables) {
        HttpEntity<Object> requestEntity = new HttpEntity<Object>(requestBody);
        return delete(url, requestEntity, responseType, uriVariables);
    }

    /**
     * DELETE请求调用方式
     *
     * @param url          请求URL
     * @param requestBody  请求参数体
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，与Map中的key对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> delete(String url, Object requestBody, Class<T> responseType, Map<String, ?> uriVariables) {
        HttpEntity<Object> requestEntity = new HttpEntity<Object>(requestBody);
        return delete(url, requestEntity, responseType, uriVariables);
    }

    /**
     * 带请求头的DELETE请求调用方式
     *
     * @param url          请求URL
     * @param headers      请求头参数
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，按顺序依次对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> delete(String url, Map<String, String> headers, Class<T> responseType, Object... uriVariables) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setAll(headers);
        return delete(url, httpHeaders, responseType, uriVariables);
    }

    /**
     * 带请求头的DELETE请求调用方式
     *
     * @param url          请求URL
     * @param headers      请求头参数
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，按顺序依次对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> delete(String url, HttpHeaders headers, Class<T> responseType, Object... uriVariables) {
        HttpEntity<Object> requestEntity = new HttpEntity<Object>(headers);
        return delete(url, requestEntity, responseType, uriVariables);
    }

    /**
     * 带请求头的DELETE请求调用方式
     *
     * @param url          请求URL
     * @param headers      请求头参数
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，与Map中的key对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> delete(String url, Map<String, String> headers, Class<T> responseType, Map<String, ?> uriVariables) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setAll(headers);
        return delete(url, httpHeaders, responseType, uriVariables);
    }

    /**
     * 带请求头的DELETE请求调用方式
     *
     * @param url          请求URL
     * @param headers      请求头参数
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，与Map中的key对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> delete(String url, HttpHeaders headers, Class<T> responseType, Map<String, ?> uriVariables) {
        HttpEntity<Object> requestEntity = new HttpEntity<Object>(headers);
        return delete(url, requestEntity, responseType, uriVariables);
    }

    /**
     * 带请求头的DELETE请求调用方式
     *
     * @param url          请求URL
     * @param headers      请求头参数
     * @param requestBody  请求参数体
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，按顺序依次对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> delete(String url, Map<String, String> headers, Object requestBody, Class<T> responseType, Object... uriVariables) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setAll(headers);
        return delete(url, httpHeaders, requestBody, responseType, uriVariables);
    }

    /**
     * 带请求头的DELETE请求调用方式
     *
     * @param url          请求URL
     * @param headers      请求头参数
     * @param requestBody  请求参数体
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，按顺序依次对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> delete(String url, HttpHeaders headers, Object requestBody, Class<T> responseType, Object... uriVariables) {
        HttpEntity<Object> requestEntity = new HttpEntity<Object>(requestBody, headers);
        return delete(url, requestEntity, responseType, uriVariables);
    }

    /**
     * 带请求头的DELETE请求调用方式
     *
     * @param url          请求URL
     * @param headers      请求头参数
     * @param requestBody  请求参数体
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，与Map中的key对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> delete(String url, Map<String, String> headers, Object requestBody, Class<T> responseType, Map<String, ?> uriVariables) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setAll(headers);
        return delete(url, httpHeaders, requestBody, responseType, uriVariables);
    }

    /**
     * 带请求头的DELETE请求调用方式
     *
     * @param url          请求URL
     * @param headers      请求头参数
     * @param requestBody  请求参数体
     * @param responseType 返回对象类型
     * @param uriVariables URL中的变量，与Map中的key对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> delete(String url, HttpHeaders headers, Object requestBody, Class<T> responseType, Map<String, ?> uriVariables) {
        HttpEntity<Object> requestEntity = new HttpEntity<Object>(requestBody, headers);
        return delete(url, requestEntity, responseType, uriVariables);
    }

    /**
     * 自定义请求头和请求体的DELETE请求调用方式
     *
     * @param url           请求URL
     * @param requestEntity 请求头和请求体封装对象
     * @param responseType  返回对象类型
     * @param uriVariables  URL中的变量，按顺序依次对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> delete(String url, HttpEntity<?> requestEntity, Class<T> responseType, Object... uriVariables) {
        url = getRealUrl(url, requestEntity.getHeaders(), requestEntity.getBody(), null, uriVariables);
        return restTemplate.exchange(url, HttpMethod.DELETE, requestEntity, responseType, uriVariables);
    }

    /**
     * 自定义请求头和请求体的DELETE请求调用方式
     *
     * @param url           请求URL
     * @param requestEntity 请求头和请求体封装对象
     * @param responseType  返回对象类型
     * @param uriVariables  URL中的变量，与Map中的key对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> delete(String url, HttpEntity<?> requestEntity, Class<T> responseType, Map<String, ?> uriVariables) {
        url = getRealUrl(url, requestEntity.getHeaders(), requestEntity.getBody(), uriVariables, null);
        return restTemplate.exchange(url, HttpMethod.DELETE, requestEntity, responseType, uriVariables);
    }

    // ----------------------------------通用方法-------------------------------------------------------

    /**
     * 通用调用方式
     *
     * @param url           请求URL
     * @param method        请求方法类型
     * @param requestEntity 请求头和请求体封装对象
     * @param responseType  返回对象类型
     * @param uriVariables  URL中的变量，按顺序依次对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> exchange(String url, HttpMethod method, HttpEntity<?> requestEntity, Class<T> responseType, Object... uriVariables) {
        url = getRealUrl(url, requestEntity.getHeaders(), requestEntity.getBody(), null, uriVariables);
        return restTemplate.exchange(url, method, requestEntity, responseType, uriVariables);
    }

    /**
     * 通用调用方式
     *
     * @param url           请求URL
     * @param method        请求方法类型
     * @param requestEntity 请求头和请求体封装对象
     * @param responseType  返回对象类型
     * @param uriVariables  URL中的变量，与Map中的key对应
     * @return ResponseEntity 响应对象封装类
     */
    public static <T> ResponseEntity<T> exchange(String url, HttpMethod method, HttpEntity<?> requestEntity, Class<T> responseType, Map<String, ?> uriVariables) {
        url = getRealUrl(url, requestEntity.getHeaders(), requestEntity.getBody(), uriVariables,null);
        return restTemplate.exchange(url, method, requestEntity, responseType, uriVariables);
    }

    /**
     * 获取RestTemplate实例对象，可自由调用其方法
     *
     * @return RestTemplate实例对象
     */
    public static RestTemplate getRestTemplate() {
        return restTemplate;
    }

    /**
     * 通过FlowId 负载均衡获取对应真实URL
     *
     * @param url
     * @param httpHeaders
     * @param requestBody
     * @param uriVariablesMap
     * @param uriVariables
     * @return
     */
    public static String getRealUrl(String url, HttpHeaders httpHeaders, Object requestBody, Map<String, ?> uriVariablesMap, Object... uriVariables) {
        TriangleTunple<String, String, String> triangleTunple = parseHosts(url);
        Long flowId = parseFlowId(triangleTunple.getData3(), httpHeaders, requestBody, uriVariablesMap, uriVariables);
        if (Objects.isNull(flowId)) {
            return url;
        }
        Long appId = parseAppId(triangleTunple.getData3(), httpHeaders, requestBody, uriVariablesMap, uriVariables);
        if (Objects.isNull(appId)) {
            return url;
        }
        Map<String, Integer> weights = parseWeight(triangleTunple.getData3(), httpHeaders, requestBody, uriVariablesMap, uriVariables);
        String realHost = hostLoadBalance(triangleTunple.getData2(), flowId, appId, weights);
        return triangleTunple.getData1() + realHost + triangleTunple.getData3();
    }

    /**
     * 解析flowId （url 、 params 、header 、body）
     *
     * @param context
     * @param httpHeaders
     * @param requestBody
     * @param uriVariablesMap
     * @param uriVariables
     * @return
     */
    private static Long parseFlowId (String context, HttpHeaders httpHeaders,
                                     Object requestBody, Map<String, ?> uriVariablesMap, Object... uriVariables) {
        Long flowId = null;
        // 获取flow_id 过程 header -> body - > url
        if (Objects.isNull(flowId) && Objects.nonNull(httpHeaders) && httpHeaders.containsKey(FLOW_ID)) {
            flowId = Long.parseLong(httpHeaders.get(FLOW_ID).get(0));
        } else if (Objects.isNull(flowId) && Objects.nonNull(requestBody) && Objects.nonNull(BeanUtil.getFieldValue(requestBody, FLOW_ID))) {
            flowId = Long.parseLong(BeanUtil.getFieldValue(requestBody, FLOW_ID).toString());
        } else if (Objects.isNull(flowId) && StringUtils.isNotEmpty(context)) {
            int slot = context.indexOf(QUES_MARK);
            if (slot < 0) {
                return null;
            }
            String paramUrl =  context.substring(slot + 1);
            if (StringUtils.isEmpty(paramUrl)) {
                return null;
            }
            String[] kvs = paramUrl.split(QUERY_SPLIT);
            // 占位符数量
            int placeHolderNum = 0;
            for (String kv : kvs) {
                BinaryTuple<String, String> binaryTuple = parseKV(kv);
                String key = binaryTuple.getData1();
                String val = binaryTuple.getData2();

                Matcher matcher = PARAM_PLACE_HOLDER_PATTERN.matcher(val);
                boolean match;
                if (match = matcher.matches()) {
                    placeHolderNum ++;
                }

                if (FLOW_ID.equals(key)) {
                    if (match) {
                        String variableKey = val.substring(1, val.length() -1);
                        if (!CollectionUtil.isEmpty(uriVariablesMap) && uriVariablesMap.containsKey(variableKey)) {
                            return Long.parseLong(uriVariablesMap.get(variableKey).toString());
                        } else if (Objects.nonNull(uriVariables) && uriVariables.length >= placeHolderNum) {
                            return Long.parseLong(uriVariables[placeHolderNum -1].toString());
                        } else {
                            return null;
                        }
                    } else {
                        return Long.parseLong(val);
                    }
                }
            }

        }
        return flowId;
    }

    /**
     * 解析appId （url 、 params 、header 、body）
     *
     * @param context
     * @param httpHeaders
     * @param requestBody
     * @param uriVariablesMap
     * @param uriVariables
     * @return
     */
    private static Long parseAppId(String context, HttpHeaders httpHeaders,
                                     Object requestBody, Map<String, ?> uriVariablesMap, Object... uriVariables) {
        Long appId = null;
        // 获取 app_id 过程 header -> body - > url
        if (Objects.isNull(appId) && Objects.nonNull(httpHeaders) && httpHeaders.containsKey(APP_ID)) {
            appId = Long.parseLong(httpHeaders.get(APP_ID).get(0));
        } else if (Objects.isNull(appId) && Objects.nonNull(requestBody) && Objects.nonNull(BeanUtil.getFieldValue(requestBody, APP_ID))) {
            appId = Long.parseLong(BeanUtil.getFieldValue(requestBody, APP_ID).toString());
        } else if (Objects.isNull(appId) && StringUtils.isNotEmpty(context)) {
            int slot = context.indexOf(QUES_MARK);
            if (slot < 0) {
                return null;
            }
            String paramUrl =  context.substring(slot + 1);
            if (StringUtils.isEmpty(paramUrl)) {
                return null;
            }
            String[] kvs = paramUrl.split(QUERY_SPLIT);
            // 占位符数量
            int placeHolderNum = 0;
            for (String kv : kvs) {
                BinaryTuple<String, String> binaryTuple = parseKV(kv);
                String key = binaryTuple.getData1();
                String val = binaryTuple.getData2();

                Matcher matcher = PARAM_PLACE_HOLDER_PATTERN.matcher(val);
                boolean match;
                if (match = matcher.matches()) {
                    placeHolderNum ++;
                }

                if (APP_ID.equals(key)) {
                    if (match) {
                        String variableKey = val.substring(1, val.length() -1);
                        if (!CollectionUtil.isEmpty(uriVariablesMap) && uriVariablesMap.containsKey(variableKey)) {
                            return Long.parseLong(uriVariablesMap.get(variableKey).toString());
                        } else if (Objects.nonNull(uriVariables) && uriVariables.length >= placeHolderNum) {
                            return Long.parseLong(uriVariables[placeHolderNum -1].toString());
                        } else {
                            return null;
                        }
                    } else {
                        return Long.parseLong(val);
                    }
                }
            }
        }
        return appId;
    }

    private static Map<String, Integer> parseWeight (String context, HttpHeaders httpHeaders,
                                     Object requestBody, Map<String, ?> uriVariablesMap, Object... uriVariables) {
        String weightScript = null;
        // 获取weight 过程 header -> body - > url
        if (Objects.isNull(weightScript) && Objects.nonNull(httpHeaders) && httpHeaders.containsKey(WEIGHT)) {
            weightScript = httpHeaders.get(WEIGHT).get(0).toString();
        } else if (Objects.isNull(weightScript) && Objects.nonNull(requestBody) && Objects.nonNull(BeanUtil.getFieldValue(requestBody, WEIGHT))) {
            weightScript = BeanUtil.getFieldValue(requestBody, WEIGHT).toString();
        } else if (Objects.isNull(weightScript) && StringUtils.isNotEmpty(context)) {
            int slot = context.indexOf(QUES_MARK);
            if (slot < 0) {
                return null;
            }
            String paramUrl = context.substring(slot + 1);
            if (StringUtils.isEmpty(paramUrl)) {
                return null;
            }
            String[] kvs = paramUrl.split(QUERY_SPLIT);
            // 占位符数量
            int placeHolderNum = 0;
            for (String kv : kvs) {
                BinaryTuple<String, String> binaryTuple = parseKV(kv);
                String key = binaryTuple.getData1();
                String val = binaryTuple.getData2();

                Matcher matcher = PARAM_PLACE_HOLDER_PATTERN.matcher(val);
                boolean match;
                if (match = matcher.matches()) {
                    placeHolderNum ++;
                }

                if (WEIGHT.equals(key)) {
                    if (match) {
                        String variableKey = val.substring(1, val.length() - 1);
                        if (!CollectionUtil.isEmpty(uriVariablesMap) && uriVariablesMap.containsKey(variableKey)) {
                            weightScript = uriVariablesMap.get(variableKey).toString();
                        } else if (Objects.nonNull(uriVariables) && uriVariables.length >= placeHolderNum) {
                            weightScript = uriVariables[placeHolderNum - 1].toString();
                        }
                    } else {
                        weightScript = val;
                    }
                }
            }

        }
        if (StringUtils.isEmpty(weightScript)) {
            return null;
        }
        try {
            weightScript = URLDecoder.decode(weightScript, StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException e) {
            log.error("url权重解析异常", e);
            return null;
        }
        return JSON.parseObject(weightScript, new TypeReference<LinkedHashMap<String, Integer>>(){});
    }

    private static BinaryTuple<String, String> parseKV(String kv) {
        String[] array = StringUtils.split(kv, EQUALS);
        if (array.length != 2) {
            throw new IllegalArgumentException("http参数异常，格式必须为 key=value");
        }
        return BinaryTuple.of(array[0], array[1]);
    }

    private static TriangleTunple<String, String, String> parseHosts(String url) {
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

        if (log.isDebugEnabled()) {
            log.debug("parse url host = {}", hosts);
        }
        return TriangleTunple.of(protocol, hosts, context);
    }

    /**
     * 负载均衡策略：根据解析流程ID和应用ID保证IP黏连（同一个流程执行一个服务上面）
     *
     * @param hosts
     * @param flowId
     * @param weights
     * @return
     */
    private static String hostLoadBalance(String hosts, Long flowId, Long appId, Map<String, Integer> weights) {
        String[] hostArray = hosts.split(COMMA);
        int length = hostArray.length;
        if (length == 1) {
            return hosts;
        }
        // 优先使用appId作为负载均衡策略，然后使用flowId
        long loadBalanceId = appId > 0 ? appId : flowId;
        if (CollectionUtils.isEmpty(weights) || weights.size() != length) {
            int mod = (int)(loadBalanceId % length);
            return hostArray[mod];
        } else {
            int sum = weights.values().stream().mapToInt(Integer::intValue).sum();
            int mod = (int)(loadBalanceId % sum);
            int preValue = 0;
            for (String s : hostArray) {
                if (mod < weights.get(s) + preValue) {
                    return s;
                }
                preValue += weights.get(s);
            }
        }
        return hostArray[0];
    }
}

