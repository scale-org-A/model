package com.ikas.ai.common.feign;

import com.ikas.ai.common.constant.ServiceNameConstants;
import com.ikas.ai.common.feign.interceptor.FeignInterceptorSpecial;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;

@Component
@FeignClient(contextId = "RemoteLicenseClient", value = ServiceNameConstants.MODELING_LICENSE, configuration = {FeignInterceptorSpecial.class})
public interface RemoteLicenseService {
    @GetMapping("/license/getLicense")
    Boolean getLicense();
}
