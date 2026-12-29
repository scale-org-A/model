package com.ikas.ai.common.feign;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.constant.ServiceNameConstants;
import com.ikas.ai.common.feign.interceptor.FeignInterceptorSpecial;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 流程实例统计操作接口
 */
@Component
@FeignClient(contextId = "RemoteFlowStatisticsClient", value = ServiceNameConstants.MODELING_FLOW_SERVICE, path="/flow/statistics", configuration = {FeignInterceptorSpecial.class})
public interface RemoteFlowStatisticsClient {
    /**
     * 获取所有正在执行的应用流程实例
     *
     * @return
     */
    @GetMapping("/getAllPublishExecuting")
    JSONObject getAllPublishExecuting();

    /**
     * 获取建模的流程快照
     *
     * @param flowInstance
     * @return
     */
    @GetMapping("/getNormalFlowSnapshot/{flowInstance}")
    JSONObject getNormalFlowSnapshot(@PathVariable("flowInstance") Long flowInstance);

    /**
     * 获取应用的流程快照
     *
     * @param flowInstance
     * @return
     */
    @GetMapping("/getPublishFlowSnapshot/{flowInstance}")
    JSONObject getPublishFlowSnapshot(@PathVariable("flowInstance") Long flowInstance);
}
