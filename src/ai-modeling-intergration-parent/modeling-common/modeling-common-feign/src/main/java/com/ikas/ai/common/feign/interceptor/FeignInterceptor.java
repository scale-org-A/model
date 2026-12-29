package com.ikas.ai.common.feign.interceptor;

import cn.dev33.satoken.same.SaSameUtil;
import cn.dev33.satoken.stp.StpUtil;
import feign.RequestInterceptor;
import feign.RequestTemplate;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * feign拦截器, 在feign请求发出之前，加入一些操作
 * @author dbh
 */
public class FeignInterceptor implements RequestInterceptor {


    // 为 Feign 的 RCP调用 添加请求头Same-Token 
    @Override
    public void apply(RequestTemplate requestTemplate) {
        requestTemplate.header(SaSameUtil.SAME_TOKEN, SaSameUtil.getToken());
        requestTemplate.header(StpUtil.getTokenName(), StpUtil.getTokenValue());
    }

}
