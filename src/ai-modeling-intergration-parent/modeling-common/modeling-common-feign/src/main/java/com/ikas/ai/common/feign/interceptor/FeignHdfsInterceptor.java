package com.ikas.ai.common.feign.interceptor;

import com.ikas.ai.common.constant.GlobalConstants;
import feign.RequestInterceptor;
import feign.RequestTemplate;

/**
 * feign拦截器, 在feign请求发出之前，加入一些操作
 * @author dbh
 */
public class FeignHdfsInterceptor implements RequestInterceptor {

    private final String INNER = GlobalConstants.INNER;

    // 为 Feign 的 RCP调用 添加请求头
    @Override
    public void apply(RequestTemplate requestTemplate) {
        requestTemplate.header(INNER, INNER);
    }

}
