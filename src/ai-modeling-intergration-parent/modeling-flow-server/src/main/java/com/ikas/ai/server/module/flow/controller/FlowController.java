package com.ikas.ai.server.module.flow.controller;

import cn.hutool.core.bean.BeanUtil;
import com.ikas.ai.common.model.dto.ModelProcDefDto;
import com.ikas.ai.framework.exception.NoEndChainNodeException;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.flow.model.ModelProcDef;
import com.ikas.ai.server.module.flow.model.dto.PublishProcDTO;
import com.ikas.ai.server.module.flow.service.FlowService;
import com.ikas.ai.server.module.flow.service.SysTenantResourceServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 流程运行操作
 * @author cui.haodong
 */
@RestController
@RequestMapping("/flow")
public class FlowController {

    @Autowired
    private FlowService flowService;
    @Autowired
    private SysTenantResourceServiceImpl sysTenantResourceService;

    /**
     * 启动建模流程
     *
     * @param modelProcDefId
     * @return
     */
    @PostMapping("/start/{modelProcDefId}")
    public JsonResult startFlow(@PathVariable("modelProcDefId") Long modelProcDefId, @RequestParam("userId") Long userId) {
        return JsonResult.ok(flowService.startFlow(modelProcDefId, userId));
    }

    /**
     * 启动发布建模流程
     *
     * @param publishModelProcId
     * @return
     */
    @PostMapping("/startPublish/{publishModelProcId}")
    public JsonResult startPublishFlow(@PathVariable("publishModelProcId") Long publishModelProcId, @RequestBody PublishProcDTO publishProcDTO) {
        return JsonResult.ok(flowService.startPublishFlow(publishModelProcId, publishProcDTO));
    }

    /**
     * 指定节点启动建模流程
     *
     * @param modelProcDefId
     * @param nodeId
     * @return
     */
    @PostMapping("/start/{modelProcDefId}/{nodeId}")
    JsonResult startFlow(@PathVariable("modelProcDefId") Long modelProcDefId, @PathVariable("nodeId") String nodeId, @RequestParam("userId") Long userId) throws NoEndChainNodeException {
        return JsonResult.ok(flowService.startFlow(modelProcDefId, nodeId, userId));
    }

    /**
     * 从缓存执行流程
     *
     * @param modelProcDefId
     * @return
     */
    @PostMapping("/startFromCachedFlow/{modelProcDefId}")
    JsonResult startFromCachedFlow(@PathVariable("modelProcDefId") Long modelProcDefId, @RequestParam("userId") Long userId) throws NoEndChainNodeException {
        return JsonResult.ok(flowService.startFromCachedFlow(modelProcDefId, userId));
    }

    /**
     * 停止建模流程
     *
     * @param modelProcInstanceId
     * @return
     */
    @PostMapping("/stop/{modelProcInstanceId}")
    public JsonResult stopFlow(@PathVariable("modelProcInstanceId") Long modelProcInstanceId) {
        return JsonResult.ok(flowService.stopFlow(modelProcInstanceId));
    }

    /**
     * 判断是否正在执行
     *
     * @param modelProcInstanceId
     * @return
     */
    @PostMapping("/isExecuting/{modelProcInstanceId}")
    public JsonResult isExecuting(@PathVariable("modelProcInstanceId") Long modelProcInstanceId) {
        return JsonResult.ok(flowService.isExecuting(modelProcInstanceId));
    }

    /**
     * 判断应用是否正在执行
     *
     * @param modelProcInstanceId
     * @return
     */
    @PostMapping("/isPublishExecuting/{modelProcInstanceId}")
    JsonResult isPublishExecuting(@PathVariable("modelProcInstanceId") Long modelProcInstanceId) {
        return JsonResult.ok(flowService.isPublishExecuting(modelProcInstanceId));
    }

    /**
     * 判断是否正在执行
     *
     * @param modelProcId
     * @return
     */
    @PostMapping("/isExecutingForProcDef/{modelProcId}")
    JsonResult isExecutingForProcDef(@PathVariable("modelProcId") Long modelProcId) {
        return JsonResult.ok(flowService.isExecutingForProcDef(modelProcId));
    }

    /**
     * 指定某个节点停止执行
     * @param modelProcDefId
     * @param nodeInstanceId
     * @return
     */
    @PostMapping("/stopFlowForNodeId/{modelProcDefId}/{nodeInstanceId}")
    JsonResult stopFlowForNodeId(@PathVariable("modelProcDefId") Long modelProcDefId, @PathVariable("nodeInstanceId") String nodeInstanceId) {
        return JsonResult.ok(flowService.stopFlowForNode(modelProcDefId, nodeInstanceId));
    }

    /**
     * 停止至某个节点
     * @param modelProcDefId
     * @param nodeInstanceId
     * @return
     */
    @PostMapping("/stopFlowToNodeId/{modelProcDefId}/{nodeInstanceId}")
    JsonResult stopFlowToNodeId(@PathVariable("modelProcDefId") Long modelProcDefId, @PathVariable("nodeInstanceId") String nodeInstanceId) {
        return JsonResult.ok(flowService.stopFlowToNode(modelProcDefId, nodeInstanceId));
    }

    /**
     * 从某个节点停止执行
     *
     * @param modelProcDefId
     * @param nodeInstanceId
     * @return
     */
    @PostMapping("/stopFlowFromNodeId/{modelProcDefId}/{nodeInstanceId}")
    JsonResult stopFlowFromNodeId(@PathVariable("modelProcDefId") Long modelProcDefId, @PathVariable("nodeInstanceId") String nodeInstanceId) {
        return JsonResult.ok(flowService.stopFlowFromNode(modelProcDefId, nodeInstanceId));
    }

    /**
     * 批量节点停止执行
     * @param modelProcDefId
     * @param nodeInstanceIds
     * @return
     */
    @PostMapping("/stopFlowForNodes/{modelProcDefId}")
    JsonResult stopFlowForNodes(@PathVariable("modelProcDefId") Long modelProcDefId, @RequestParam("nodeInstanceIds") List<String> nodeInstanceIds) {
        return JsonResult.ok(flowService.stopFlowForNodes(modelProcDefId, nodeInstanceIds));
    }

    /**
     * 优雅停止流程
     * @param modelProcInstanceId
     * @return
     */
    @PostMapping("/stopPublishFlow/{modelProcInstanceId}")
    JsonResult stopPublishFlow(@PathVariable("modelProcInstanceId") Long modelProcInstanceId) {
        return JsonResult.ok(flowService.stopPublishFlow(modelProcInstanceId));
    }

    /**
     * 获取流程启动所需资源
     * @param modelProcDefDto
     * @return
     */
    @PostMapping("/SysTenantResourceByProcDef/{modelProcDefId}")
    public JsonResult getSysTenantResourceByProcDef(@PathVariable("modelProcDefId") Long modelProcDefId, @RequestBody ModelProcDefDto modelProcDefDto){
        ModelProcDef modelProcDef = new ModelProcDef();
        BeanUtil.copyProperties(modelProcDefDto, modelProcDef);
        return JsonResult.ok(sysTenantResourceService.getSysTenantResourceByProcDef(modelProcDef));
    }
}
