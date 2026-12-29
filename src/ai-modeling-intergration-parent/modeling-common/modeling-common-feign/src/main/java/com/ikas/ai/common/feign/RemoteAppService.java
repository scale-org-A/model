package com.ikas.ai.common.feign;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.constant.ServiceNameConstants;
import com.ikas.ai.common.feign.factory.RemoteAppFallbackFactory;
import com.ikas.ai.common.feign.interceptor.FeignInterceptor;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * app服务
 * @author: xu.yi
 * @create time: 2023/10/18
 * @Description: TODO
 */
@Component
@FeignClient(contextId = "remoteAppService", value = ServiceNameConstants.MODELING_SERVICE, configuration = {FeignInterceptor.class}, fallbackFactory = RemoteAppFallbackFactory.class)
public interface RemoteAppService {

    /**
     * 流程内容
     * @param appId
     * @return 通用返回
     */
    @GetMapping("/model/app/flowContent/{appId}")
    JSONObject queryFlowContentByAppid(@PathVariable("appId") Long appId);

    /**
     * 获取服务器总cpu内存资源
     * @param tenantId
     * @return
     */
    @GetMapping("/model/app/resource/totalResource")
    JSONObject totalResource(@RequestParam("tenantId") Long tenantId);

    /**
     * 获取服务磁盘总容量
     * @return
     */
    @GetMapping("/model/app/resource/totalDiskCapacity")
    JSONObject totalDiskCapacity();
}