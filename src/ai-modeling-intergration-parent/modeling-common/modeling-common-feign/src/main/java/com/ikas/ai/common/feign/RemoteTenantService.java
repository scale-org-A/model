package com.ikas.ai.common.feign;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.constant.ServiceNameConstants;
import com.ikas.ai.common.feign.factory.RemoteTenantFallbackFactory;
import com.ikas.ai.common.feign.interceptor.FeignInterceptor;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 文件服务
 * @author dbh
 */
@Component
@FeignClient(contextId = "remoteTenantService", value = ServiceNameConstants.AUTH_SERVICE, configuration = {FeignInterceptor.class}, fallbackFactory = RemoteTenantFallbackFactory.class)
public interface RemoteTenantService {

    /**
     * 获取租户资源信息
     * @param tenantId
     * @return
     */
    @GetMapping("/sys/tenant/resource/list/{tenantId}")
    public JSONObject list(@PathVariable("tenantId") Long tenantId,@RequestParam("configType") String configType);

    /**
     * 获取所有租户资源汇总
     * @param configType
     * @return
     */
    @GetMapping("/sys/tenant/resource/listAll")
    public JSONObject listAll(@RequestParam("configType") String configType);

}
