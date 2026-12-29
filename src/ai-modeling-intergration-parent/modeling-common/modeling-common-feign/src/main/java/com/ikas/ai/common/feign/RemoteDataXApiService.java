package com.ikas.ai.common.feign;

import com.ikas.ai.common.constant.ServiceNameConstants;
import com.ikas.ai.common.feign.factory.RemoteAppFallbackFactory;
import com.ikas.ai.common.feign.interceptor.FeignInterceptor;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

/**
 * @author: wang.qining
 * @date: 2023/11/21 16:56
 */
@Component
@FeignClient(contextId = "remoteDataXApiService", value = ServiceNameConstants.MODELING_DATAX, configuration = {FeignInterceptor.class}, fallbackFactory = RemoteAppFallbackFactory.class)
public interface RemoteDataXApiService {

    /**
     * 执行datax任务
     *
     * @return 日志信息
     */
    @PostMapping("/execute/byJson")
    List<String> execute(@RequestBody Map<String, String> param);

}
