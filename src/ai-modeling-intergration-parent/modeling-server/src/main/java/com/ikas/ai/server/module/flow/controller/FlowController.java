package com.ikas.ai.server.module.flow.controller;

import com.ikas.ai.anno.Log;
import com.ikas.ai.anno.Pageable;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.enums.LogTypeEnum;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.flow.dto.ModelProcPublishDTO;
import com.ikas.ai.server.module.flow.dto.ModelProcStatusDto;
import com.ikas.ai.server.module.flow.dto.ModelProcUserDefinedComponentDTO;
import com.ikas.ai.server.module.flow.dto.SubFlowTemplateDTO;
import com.ikas.ai.server.module.flow.model.ModelProcInstance;
import com.ikas.ai.server.module.flow.model.ModelProcLog;
import com.ikas.ai.server.module.flow.model.ModelProcUserDefinedComponent;
import com.ikas.ai.server.module.flow.service.*;
import com.ikas.ai.server.module.project.enums.ProcUserTypeEnum;
import com.ikas.ai.server.module.project.service.ModelProcUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 建模中心-建模平台-流程运行操作
 * @author cui.haodong
 */
@RestController
@RequestMapping("/flow")
public class FlowController {

    @Autowired
    private FlowService flowService;

    @Autowired
    private ModelProcLogService modelProcLogService;

    @Autowired
    private ModelProcInstanceService modelProcInstanceService;

    @Autowired
    private ModelProcDefService modelProcDefService;

    @Autowired
    private ModelProcUserDefinedComponentService modelProcUserDefinedComponentService;

    @Resource
    private ModelProcUserService modelProcUserService;

    /**
     * 启动建模流程
     *
     * @param modelProcDefId
     * @return
     */
    @PostMapping("/startFlow/{modelProcDefId}")
    @Log(title = "建模工程", function = "启动建模流程", desc = "启动建模流程", serviceClass = ModelProcDefService.class, method = "getById", field = "name", paramExpression = "#modelProcDefId", logType = LogTypeEnum.UPDATE)
    public JsonResult startFlow(@PathVariable("modelProcDefId") Long modelProcDefId) {
        modelProcUserService.checkProjectUserForProcDef(LoginHelper.getLoginUser(), ProcUserTypeEnum.USE, modelProcDefId);
        ModelProcStatusDto modelProcStatusDto = flowService.startFlow(modelProcDefId, LoginHelper.getLoginUser());
        return JsonResult.ok(modelProcStatusDto);
    }

    /**
     * 指定节点执行流程
     *
     * @param modelProcDefId
     * @param nodeId
     * @return
     */
    @PostMapping("/startFlow/{modelProcDefId}/{nodeId}")
    public JsonResult startFlow(@PathVariable("modelProcDefId") Long modelProcDefId, @PathVariable("nodeId") String nodeId) {
        modelProcUserService.checkProjectUserForProcDef(LoginHelper.getLoginUser(), ProcUserTypeEnum.USE, modelProcDefId);
        ModelProcStatusDto modelProcStatusDto = flowService.startFlow(modelProcDefId, nodeId, LoginHelper.getLoginUser());
        return JsonResult.ok(modelProcStatusDto);
    }

    /**
     * 从缓存节点执行流程
     *
     * @param modelProcDefId
     * @return
     */
    @PostMapping("/startFromCachedFlow/{modelProcDefId}")
    JsonResult startFromCachedFlow(@PathVariable("modelProcDefId") Long modelProcDefId) {
        modelProcUserService.checkProjectUserForProcDef(LoginHelper.getLoginUser(), ProcUserTypeEnum.USE, modelProcDefId);
        return JsonResult.ok(flowService.startFromCachedFlow(modelProcDefId, LoginHelper.getLoginUser()));
    }

    /**
     * 停止建模流程
     *
     * @param modelProcInstanceId
     * @return
     */
    @PostMapping("/stopFlow/{modelProcDefId}/{modelProcInstanceId}")
    @Log(title = "建模工程", function = "停止建模流程", desc = "停止建模流程", serviceClass = ModelProcDefService.class, method = "getById", field = "name", paramExpression = "#modelProcDefId", logType = LogTypeEnum.UPDATE)
    public JsonResult stopFlow(@PathVariable("modelProcDefId") Long modelProcDefId, @PathVariable("modelProcInstanceId") Long modelProcInstanceId) {
        modelProcUserService.checkProjectUserForProcDef(LoginHelper.getLoginUser(), ProcUserTypeEnum.USE, modelProcDefId);
        flowService.stopFlow(modelProcDefId, modelProcInstanceId);
        return JsonResult.ok();
    }

    /**
     * 获取当前流程所有的流程实例
     * @return
     */
    @GetMapping("/getFlowInstance/{modelProcDefId}")
    public JsonResult getFlowInstance(@PathVariable("modelProcDefId") Long modelProcDefId) {
        List<ModelProcInstance> modelProcInstances = modelProcInstanceService.selectByModelProcDefId(modelProcDefId);
        return JsonResult.ok(modelProcInstances);
    }


    /**
     * 获取当前最新流程实例
     * @return
     */
    @GetMapping("/getCurrentFlowInstance/{modelProcDefId}")
    public JsonResult getCurrentFlowInstance(@PathVariable("modelProcDefId") Long modelProcDefId) {
        ModelProcStatusDto modelProcStatusDto = modelProcInstanceService.getCurrentModelProcInstance(modelProcDefId);
        return JsonResult.ok(modelProcStatusDto);
    }

    /**
     * 查看流程状态(定时查询)
     *
     * @param modelProcInstanceId
     * @return
     */
    @GetMapping("/status/{modelProcInstanceId}")
    public JsonResult flowStatus(@PathVariable("modelProcInstanceId") Long modelProcInstanceId) {
        return JsonResult.ok(flowService.getModelProcInstanceStatus(modelProcInstanceId));
    }

    /**
     * 查询流程实例的日志
     *
     * @param modelProcInstanceId
     * @param previousLogId
     * @return
     */
    @GetMapping("/logs/{modelProcInstanceId}")
    @Pageable(sortBy = "", sortType = "", exportable=@Pageable.Excel(value = ModelProcLog.class))
    public JsonResult logs(@PathVariable("modelProcInstanceId") Long modelProcInstanceId, @RequestParam(name = "previousLogId", required = false) long previousLogId) {
        return JsonResult.ok(modelProcLogService.getModelProcLog(modelProcInstanceId, previousLogId));
    }

    /**
     * 指定某个节点停止执行
     * @param modelProcDefId
     * @param nodeInstanceId
     * @return
     */
    @PostMapping("/stopFlowForNodeId/{modelProcDefId}/{nodeInstanceId}")
    JsonResult stopFlowForNodeId(@PathVariable("modelProcDefId") Long modelProcDefId, @PathVariable("nodeInstanceId") String nodeInstanceId) {
        modelProcUserService.checkProjectUserForProcDef(LoginHelper.getLoginUser(), ProcUserTypeEnum.USE, modelProcDefId);
        return JsonResult.ok(flowService.stopFlowForNode(modelProcDefId, nodeInstanceId));
    }


    /**
     * 取消至某节点
     * @param modelProcDefId
     * @param nodeInstanceId
     * @return
     */
    @PostMapping("/stopFlowToNodeId/{modelProcDefId}/{nodeInstanceId}")
    @Log(title = "建模工程", function = "取消执行建模流程", desc = "取消执行建模流程", serviceClass = ModelProcDefService.class, method = "getById", field = "name", paramExpression = "#modelProcDefId", logType = LogTypeEnum.UPDATE)
    JsonResult stopFlowToNodeId(@PathVariable("modelProcDefId") Long modelProcDefId, @PathVariable("nodeInstanceId") String nodeInstanceId) {
        modelProcUserService.checkProjectUserForProcDef(LoginHelper.getLoginUser(), ProcUserTypeEnum.USE, modelProcDefId);
        return JsonResult.ok(flowService.stopFlowToNode(modelProcDefId, nodeInstanceId));
    }

    /**
     * 从某节点取消执行
     *
     * @param modelProcDefId
     * @param nodeInstanceId
     * @return
     */
    @Log(title = "建模工程", function = "取消执行建模流程", desc = "取消执行建模流程", serviceClass = ModelProcDefService.class, method = "getById", field = "name", paramExpression = "#modelProcDefId", logType = LogTypeEnum.UPDATE)
    @PostMapping("/stopFromNodeId/{modelProcDefId}/{nodeInstanceId}")
    JsonResult stopFromNodeId(@PathVariable("modelProcDefId") Long modelProcDefId, @PathVariable("nodeInstanceId") String nodeInstanceId) {
        modelProcUserService.checkProjectUserForProcDef(LoginHelper.getLoginUser(), ProcUserTypeEnum.USE, modelProcDefId);
        return JsonResult.ok(flowService.stopFromNodeId(modelProcDefId, nodeInstanceId));
    }

    /**
     * 批量节点停止执行
     * @param modelProcDefId
     * @param nodeInstanceIds
     * @return
     */
    @PostMapping("/stopFlowForNodes/{modelProcDefId}")
    @Log(title = "建模工程", function = "批量节点停止执行", desc = "批量节点停止执行", serviceClass = ModelProcDefService.class, method = "getById", field = "name", paramExpression = "#modelProcDefId", logType = LogTypeEnum.UPDATE)
    JsonResult stopFlowForNodes(@PathVariable("modelProcDefId") Long modelProcDefId, @RequestParam("nodeInstanceIds") List<String> nodeInstanceIds) {
        modelProcUserService.checkProjectUserForProcDef(LoginHelper.getLoginUser(), ProcUserTypeEnum.USE, modelProcDefId);
        return JsonResult.ok(flowService.stopFlowForNodes(modelProcDefId, nodeInstanceIds));
    }

    /**
     * 流程发布
     *
     * @param modelProcPublishDTO
     * @return
     */
    @PostMapping("/publish")
    @Log(title = "建模工程", function = "发布流程",
            desc = "发布流程【{0}】，发布应用【{1}】",
            paramExpression = {"#modelProcPublishDTO.procDefName", "#modelProcPublishDTO.appName"},
            logType = LogTypeEnum.UPDATE)
    JsonResult publish(@RequestBody ModelProcPublishDTO modelProcPublishDTO) {
        modelProcUserService.checkProjectUserForProcDef(LoginHelper.getLoginUser(), ProcUserTypeEnum.USE, modelProcPublishDTO.getProcDefId());
        modelProcPublishDTO.setCreateTime(new Date());
        modelProcPublishDTO.setUser(LoginHelper.getLoginUser());
        modelProcDefService.publish(modelProcPublishDTO);
        return JsonResult.ok();
    }

    /**
     * 保存建模自定义组件
     *
     * @param modelProcUserDefinedComponentDTO
     * @return
     */
    @PostMapping("/saveModelProcUserDefinedComponent")
    @Log(title = "建模工程", function = "保存建模自定义组件", desc = "保存建模自定义组件", paramExpression = "#modelProcUserDefinedComponentDTO.name", logType = LogTypeEnum.UPDATE)
    public JsonResult saveModelProcUserDefinedComponent(@RequestBody @Validated ModelProcUserDefinedComponentDTO modelProcUserDefinedComponentDTO) {
        ModelProcUserDefinedComponent modelProcUserDefinedComponent = modelProcUserDefinedComponentService.saveModelProcUserDefinedComponent(modelProcUserDefinedComponentDTO);
        return JsonResult.ok(modelProcUserDefinedComponent);
    }

    /**
     * 组件分享
     *
     * @return
     */
    @PostMapping("/shareModelProcUserDefinedComponent/{id}")
    @Log(title = "建模工程", function = "组件分享", desc = "组件分享", serviceClass = ModelProcUserDefinedComponentService.class, method = "getById", field = "name", paramExpression = "#id", logType = LogTypeEnum.OTHER)
    public JsonResult shareModelProcUserDefinedComponent(@PathVariable("id") Long id) {
        modelProcUserDefinedComponentService.shareModelProcUserDefinedComponent(id);
        return JsonResult.ok();
    }

    /**
     * 根据工程id获取自定义组件（包括工程内、外部导入、工程已分享）
     *
     * @param modelProjectId
     * @return
     */
    @GetMapping("/queryProcUserDefinedComponent/{modelProjectId}")
    public JsonResult queryProcUserDefinedComponent(@PathVariable(name = "modelProjectId") Long modelProjectId) {
        return JsonResult.ok(modelProcUserDefinedComponentService.getModelProcUserDefinedComponent(modelProjectId));
    }

    /**
     * 根据id删除工程自定义组件
     *
     * @param id
     * @return
     */
    @DeleteMapping("/deleteProcUserDefinedComponent/{id}")
    @Log(title = "建模工程", function = "删除工程自定义组件", desc = "删除工程自定义组件", serviceClass = ModelProcUserDefinedComponentService.class, method = "getById", field = "name", paramExpression = "#id", logType = LogTypeEnum.OTHER)
    public JsonResult deleteProcUserDefinedComponent(@PathVariable("id") Long id) {
        return JsonResult.ok(modelProcUserDefinedComponentService.removeById(id));
    }

    /**
     * 根据工程保存流程模板
     *
     * @param modelProcInstanceId
     * @param nodeId
     * @param subFlowTemplateDTO
     * @return
     */
    @PostMapping("/saveModelProcTemplate/{modelProcInstanceId}/{nodeId}")
    public JsonResult saveModelProcTemplate(@PathVariable("modelProcInstanceId") Long modelProcInstanceId,
                                            @PathVariable("nodeId") Long nodeId,
                                            @RequestBody @Validated SubFlowTemplateDTO subFlowTemplateDTO) {
        modelProcInstanceService.saveModelProcTemplate(modelProcInstanceId, nodeId, subFlowTemplateDTO);
        return JsonResult.ok();
    }

    /**
     * 获取建模的流程快照
     *
     * @param flowInstance
     * @return
     */
    @GetMapping("/getNormalFlowSnapshot/{flowInstance}")
    public JsonResult getNormalFlowSnapshot(@PathVariable("flowInstance") Long flowInstance) {
        return JsonResult.ok(flowService.getNormalFlowSnapshot(flowInstance));
    }

    /**
     * 获取应用的流程快照
     *
     * @param flowInstance
     * @return
     */
    @GetMapping("/getPublishFlowSnapshot/{flowInstance}")
    public JsonResult getPublishFlowSnapshot(@PathVariable("flowInstance") Long flowInstance) {
        return JsonResult.ok(flowService.getPublishFlowSnapshot(flowInstance));
    }
}
