package com.ikas.ai.gateway.filter;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.gateway.config.properties.CaptchaProperties;
import com.ikas.ai.gateway.handler.ValidateCodeHandler;
import com.ikas.ai.gateway.util.FilterRequestResponseUtil;
import com.ikas.ai.gateway.util.ServletUtils;
import com.ikas.ai.gateway.util.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 验证码过滤器
 * @author dbh
 */
@Component
@RequiredArgsConstructor
@SuppressWarnings("all")
public class ValidateCodeFilter extends AbstractGatewayFilterFactory<Object> {

    private static final String CODE = "code";

    private static final String UUID = "uuid";

    private final static String[] VALIDATE_URL = new String[] { "/login", "/register" };

    @Resource
    private ValidateCodeHandler validateCodeHandler;
    @Resource
    private CaptchaProperties captchaProperties;

    @Override
    public String name() {
        return "ValidateCodeFilter";
    }

    @Override
    public GatewayFilter apply(Object config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            // 非登录/注册请求或验证码关闭，不处理
            if (!StringUtils.containsAnyIgnoreCase(request.getURI().getPath(), VALIDATE_URL) || !captchaProperties.getEnabled()) {
                return chain.filter(exchange);
            }
            try {
                String rspStr = FilterRequestResponseUtil.resolveBodyFromRequest(request.getBody());
                JSONObject obj = JSONObject.parseObject(rspStr);
                String code = obj.getString(CODE);
                String uuid = obj.getString(UUID);
                validateCodeHandler.checkCapcha(code , uuid);
            } catch (Exception e) {
                return ServletUtils.webFluxResponseWriter(exchange.getResponse(), e.getMessage());
            }
            return chain.filter(exchange);
        };
    }

}
