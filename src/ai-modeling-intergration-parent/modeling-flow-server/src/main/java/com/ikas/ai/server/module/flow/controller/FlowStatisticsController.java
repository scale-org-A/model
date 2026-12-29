package com.ikas.ai.server.module.flow.controller;

import com.ikas.ai.framework.flowLoop.impl.NormalFlowEventLoop;
import com.ikas.ai.framework.flowLoop.impl.PublishFlowEventLoop;
import com.ikas.ai.handle.JsonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @Description: 流程统计接口
 * @Author: qi.yilai
 * @Date: 2023/12/14 15:36
 * @Version: 1.0.0
 **/
@RestController
@RequestMapping("/flow/statistics")
public class FlowStatisticsController {

    @Resource
    private PublishFlowEventLoop publishFlowEventLoop;

    @Resource
    private NormalFlowEventLoop normalFlowEventLoop;

    /**
     * 获取所有正在执行的应用流程实例
     *
     * @return
     */
    @GetMapping("/getAllPublishExecuting")
    public JsonResult getAllPublishExecuting() {
        return JsonResult.ok(publishFlowEventLoop.getAllExecuting());
    }

    /**
     * 获取建模的流程快照
     *
     * @param flowInstance
     * @return
     */
    @GetMapping("/getNormalFlowSnapshot/{flowInstance}")
    public JsonResult getNormalFlowSnapshot(@PathVariable("flowInstance") Long flowInstance) {
        return JsonResult.ok(normalFlowEventLoop.getFlowSnapshot(flowInstance));
    }

    /**
     * 获取应用的流程快照
     *
     * @param flowInstance
     * @return
     */
    @GetMapping("/getPublishFlowSnapshot/{flowInstance}")
    public JsonResult getPublishFlowSnapshot(@PathVariable("flowInstance") Long flowInstance) {
        return JsonResult.ok(publishFlowEventLoop.getFlowSnapshot(flowInstance));
    }
}
