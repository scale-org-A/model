package com.ikas.ai.common.feign;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.constant.ServiceNameConstants;
import com.ikas.ai.common.feign.interceptor.FeignFlowInterceptor;
import com.ikas.ai.common.feign.interceptor.FeignInterceptorSpecial;
import com.ikas.ai.common.feign.loadBalancer.FlowLoadBalancerConfiguration;
import com.ikas.ai.common.model.dto.ModelProcDefDto;
import com.ikas.ai.common.model.dto.PublishProcDTO;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 流程运行操作
 * @author cui.haodong
 */
@Component
@LoadBalancerClient(value = ServiceNameConstants.MODELING_FLOW_SERVICE, configuration = FlowLoadBalancerConfiguration.class)
@FeignClient(contextId = "RemoteFlowClient", value = ServiceNameConstants.MODELING_FLOW_SERVICE, path="/flow", configuration = {FeignInterceptorSpecial.class, FeignFlowInterceptor.class})
public interface RemoteFlowClient {

    /**
     * 启动建模流程
     *
     * @param modelProcDefId
     * @return
     */
    @PostMapping("/start/{modelProcDefId}")
    JSONObject startFlow(@PathVariable("modelProcDefId") Long modelProcDefId, @RequestParam("userId") Long userId);

    /**
     * 指定id启动建模流程
     *
     * @param modelProcDefId
     * @param nodeId
     * @return
     */
    @PostMapping("/start/{modelProcDefId}/{nodeId}")
    JSONObject startFlow(@PathVariable("modelProcDefId") Long modelProcDefId, @PathVariable("nodeId") String nodeId, @RequestParam("userId") Long userId);

    /**
     * 从缓存执行流程
     *
     * @param modelProcDefId
     * @return
     */
    @PostMapping("/startFromCachedFlow/{modelProcDefId}")
    JSONObject startFromCachedFlow(@PathVariable("modelProcDefId") Long modelProcDefId, @RequestParam("userId") Long userId);

    /**
     * 获取流程启动所需资源
     * @param modelProcDef
     * @return
     */
    @PostMapping("/SysTenantResourceByProcDef/{modelProcDefId}")
    JSONObject getSysTenantResourceByProcDef(@PathVariable("modelProcDefId") Long modelProcDefId, @RequestBody ModelProcDefDto modelProcDef);

    /**
     * 启动发布建模流程
     *
     * @param modelProcDefId
     * @return
     */
    @PostMapping("/startPublish/{publishModelProcId}")
    JSONObject startPublishFlow(@RequestHeader("modelProcDefId") Long modelProcDefId, @PathVariable("publishModelProcId") Long publishModelProcId, @RequestBody PublishProcDTO publishProcDTO);

    /**
     * 停止建模流程
     *
     * param modelProcDefId
     * @param modelProcInstanceId
     * @return
     */
    @PostMapping("/stop/{modelProcInstanceId}")
    JSONObject stopFlow(@RequestHeader("modelProcDefId") Long modelProcDefId, @PathVariable("modelProcInstanceId") Long modelProcInstanceId);

    /**
     * 判断是否正在执行
     *
     * @param modelProcDefId
     * @param modelProcInstanceId
     * @return
     */
    @PostMapping("/isExecuting/{modelProcInstanceId}")
    JSONObject isExecuting(@RequestHeader("modelProcDefId") Long modelProcDefId, @PathVariable("modelProcInstanceId") Long modelProcInstanceId);

    /**
     * 判断应用是否正在执行
     *
     * @param modelProcDefId
     * @param modelProcInstanceId
     * @return
     */
    @PostMapping("/isPublishExecuting/{modelProcInstanceId}")
    JSONObject isPublishExecuting(@RequestHeader("modelProcDefId") Long modelProcDefId, @PathVariable("modelProcInstanceId") Long modelProcInstanceId);

    /**
     * 判断是否正在执行
     *
     * @param modelProcDefId
     * @return
     */
    @PostMapping("/isExecutingForProcDef/{modelProcDefId}")
    JSONObject isExecutingForProcDef(@PathVariable("modelProcDefId") Long modelProcDefId);

    /**
     * 指定某个节点停止执行
     * @param modelProcDefId
     * @param nodeInstanceId
     * @return
     */
    @PostMapping("/stopFlowForNodeId/{modelProcDefId}/{nodeInstanceId}")
    JSONObject stopFlowForNodeId(@PathVariable("modelProcDefId") Long modelProcDefId, @PathVariable("nodeInstanceId") String nodeInstanceId);

    /**
     * 停止到某节点
     * @param modelProcDefId
     * @param nodeInstanceId
     * @return
     */
    @PostMapping("/stopFlowToNodeId/{modelProcDefId}/{nodeInstanceId}")
    JSONObject stopFlowToNodeId(@PathVariable("modelProcDefId") Long modelProcDefId, @PathVariable("nodeInstanceId") String nodeInstanceId);

    /**
     * 从某节点停止
     *
     * @param modelProcDefId
     * @param nodeInstanceId
     * @return
     */
    @PostMapping("/stopFlowFromNodeId/{modelProcDefId}/{nodeInstanceId}")
    JSONObject stopFlowFromNodeId(@PathVariable("modelProcDefId") Long modelProcDefId, @PathVariable("nodeInstanceId") String nodeInstanceId);

    /**
     * 批量节点停止执行
     * @param modelProcDefId
     * @param nodeInstanceIds
     * @return
     */
    @PostMapping("/stopFlowForNodes/{modelProcDefId}")
    JSONObject stopFlowForNodes(@PathVariable("modelProcDefId") Long modelProcDefId, @RequestParam("nodeInstanceIds") List<String> nodeInstanceIds);

    /**
     * 优雅停止流程
     *
     * @param modelProcInstanceId
     * @param modelProcInstanceId
     *
     * @return
     */
    @PostMapping("/stopPublishFlow/{modelProcInstanceId}")
    JSONObject stopPublishFlow(@RequestHeader("modelProcDefId") Long modelProcDefId, @PathVariable("modelProcInstanceId") Long modelProcInstanceId);
}
