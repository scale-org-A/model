package com.ikas.ai.server.module.flow.controller;

import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.anno.Log;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.enums.LogTypeEnum;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.flow.dto.*;
import com.ikas.ai.server.module.flow.model.ModelProcDef;
import com.ikas.ai.server.module.flow.service.*;
import com.ikas.ai.server.module.project.enums.ProcUserTypeEnum;
import com.ikas.ai.server.module.project.service.ModelProcUserService;
import com.ikas.ai.utils.FileUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.UUID;

/**
 * 建模中心-建模平台-流程操作
 */
@RestController
@RequestMapping("/model/proc/def")
public class ModelProcDefController {

    @Autowired
    private ModelProcDefService modelProcDefService;
    @Resource
    private ModelProcNodeExecService modelProcNodeExecService;
    @Resource
    private TypeInferService typeInferService;

    @Autowired
    private ModelProcParamsService modelProcParamsService;

    @Resource
    private ModelProcUserService modelProcUserService;

    @Resource
    private ModelProcNodeClassifyService modelProcNodeClassifyService;

    /**
     * 保存更新流程
     *
     * @param modelProcDefAddDTO
     */
    @PostMapping("/saveOrUpdate")
    @Log(title = "建模工程", function = "新增/修改建模工程", desc = "新增/修改建模工程", paramExpression = "#modelProcDefAddDTO.name", logType = LogTypeEnum.UPDATE)
    public JsonResult saveOrUpdate(@Validated @RequestBody ModelProcDefAddDTO modelProcDefAddDTO) {
        modelProcUserService.checkProjectUser(LoginHelper.getLoginUser(), ProcUserTypeEnum.USE, modelProcDefAddDTO.getModelProjectId());
        ModelProcDef modelProcDef = modelProcDefService.saveModelProcDef(modelProcDefAddDTO, LoginHelper.getLoginUser());
        return JsonResult.ok(modelProcDef);
    }


    /**
     * 更改流程名称
     *
     * @param modelProcDefModifyNameDTO
     */
    @PostMapping("/modify/name")
    @Log(title = "建模工程", function = "更改建模工程名称", desc = "更改建模工程名称", paramExpression = "#dto.name", logType = LogTypeEnum.UPDATE)
    public JsonResult modifyName(@Validated @RequestBody ModelProcDefModifyNameDTO modelProcDefModifyNameDTO) {
        modelProcUserService.checkProjectUserForProcDef(LoginHelper.getLoginUser(), ProcUserTypeEnum.USE, modelProcDefModifyNameDTO.getId());
        ModelProcDef modelProcDef = modelProcDefService.modifyName(modelProcDefModifyNameDTO, LoginHelper.getLoginUser());
        return JsonResult.ok(modelProcDef);
    }

    /**
     * 更新流程资源
     *
     * @param id
     * @param modelProcResourceDTO
     * @return
     */
    @PostMapping("/updateProcFlowResource/{id}")
    @Log(title = "建模工程", function = "更改建模工程名称", desc = "更改建模工程名称", serviceClass = ModelProcDefService.class, method = "getById", field = "name", paramExpression = "#id", logType = LogTypeEnum.UPDATE)
    public JsonResult updateProcFlowResource(@PathVariable("id") Long id, @RequestBody ModelProcResourceDTO modelProcResourceDTO) {
        return JsonResult.ok(modelProcDefService.saveModelProcFlowResource(id, modelProcResourceDTO));
    }

    /**
     * 更新流程执行次数
     *
     * @param id
     * @param cycleTimes
     * @return
     */
    @PostMapping("/updateProcFlowRecycleTimes/{id}/{cycleTimes}")
    @Log(title = "建模工程", function = "更新流程执行次数", desc = "更新流程执行次数", serviceClass = ModelProcDefService.class, method = "getById", field = "name", paramExpression = "#id", logType = LogTypeEnum.UPDATE)
    public JsonResult updateProcFlowRecycleTimes(@PathVariable("id") Long id, @PathVariable("cycleTimes") Integer cycleTimes) {
        return JsonResult.ok(modelProcDefService.updateProcFlowCycleTimes(id, cycleTimes));
    }

    /**
     * 更新流程计算引擎类型
     *
     * @return
     */
    @PostMapping("/updateProcFlowCalcType/{id}/{calcType}")
    @Log(title = "建模工程", function = "更新流程计算引擎类型", desc = "更新流程计算引擎类型", serviceClass = ModelProcDefService.class, method = "getById", field = "name", paramExpression = "#id", logType = LogTypeEnum.UPDATE)
    public JsonResult updateProcFlowCalcType(@PathVariable("id") Long id, @PathVariable("calcType") String calcType) {
        return JsonResult.ok(modelProcDefService.updateProcFlowCalcType(id, calcType));
    }

    /**
     * 删除流程
     *
     * @param id
     */
    @DeleteMapping("/delete/{id}")
    @Log(title = "建模工程", function = "删除流程", desc = "删除流程", serviceClass = ModelProcDefService.class, method = "getById", field = "name", paramExpression = "#id", logType = LogTypeEnum.UPDATE)
    public JsonResult delete(@PathVariable("id") Long id) {
        modelProcUserService.checkProjectUserForProcDef(LoginHelper.getLoginUser(), ProcUserTypeEnum.USE, id);
        modelProcDefService.delete(id);
        return JsonResult.ok();
    }

    /**
     * 显示流程
     *
     * @return
     */
    @GetMapping("/list/{projectId}")
    public JsonResult list(@PathVariable("projectId") long projectId) {
        return JsonResult.ok(modelProcDefService.getProcDefForSimplyInfo(projectId));
    }

    /**
     * 根据id获取流程
     *
     * @return
     */
    @GetMapping("/getById/{id}")
    public JsonResult getById(@PathVariable("id") long id) {
        return JsonResult.ok(modelProcDefService.getById(id));
    }


    /**
     * 根据节点id查询流程输出结果的表名
     *
     * @param nodeId
     * @param instanceId
     * @return
     */
    @GetMapping("/node/{nodeId}/{instanceId}")
    public JsonResult collectionByNodeId(@PathVariable("nodeId") Long nodeId,
                                         @PathVariable("instanceId") Long instanceId) {
        return JsonResult.ok(modelProcDefService.collectionByNodeId(nodeId, instanceId));
    }

    /**
     * 获取节点输出数据(D)的类型
     *
     * @return
     */
    @GetMapping("/columnType/{nodeId}/{instanceId}")
    public JsonResult columnType(@PathVariable("nodeId") Long nodeId,
                                 @PathVariable("instanceId") Long instanceId) {
        return JsonResult.ok(modelProcDefService.columnTypeByNodeId(nodeId, instanceId));
    }

    /**
     * 查询流程输出结果的表名
     *
     * @param instanceId
     * @return
     */
    @GetMapping("/node/{instanceId}")
    public JsonResult collection(@PathVariable("instanceId") Long instanceId) {
        return JsonResult.ok(modelProcDefService.collection(instanceId));
    }

    /**
     * 查询流程输出结果的表名
     *
     * @param instanceId
     * @return
     */
    @GetMapping("/node/instance/{instanceId}")
    public JsonResult collectionByInstanceId(@PathVariable("instanceId") Long instanceId) {
        return JsonResult.ok(modelProcDefService.collectionByInstanceId(instanceId));
    }


    /**
     * 查询所有节点类型及对应参数
     *
     * @return
     */
    @GetMapping("/node/list")
    public JsonResult nodeList() {
        return JsonResult.ok(modelProcDefService.nodeList());
    }

    /**
     * 获取算法节点分类
     *
     * @return
     */
    @GetMapping("/node/nodeClassify")
    public JsonResult nodeClassify() {
        return JsonResult.ok(modelProcNodeClassifyService.list());
    }

    /**
     * 获取节点输出字段
     *
     * @return 字段数组
     */
    @GetMapping("/node/output")
    public JsonResult getOutput(Long modelProcInstanceId, Long modelProcDefId, Long modelProcNodeId) {
        return JsonResult.ok(modelProcNodeExecService.getOutput(modelProcInstanceId, modelProcDefId, modelProcNodeId));
    }

    /**
     * 查询表中的时间分段集合
     */
    @GetMapping("/data/split")
    public JsonResult splitTable(@RequestParam String tableName) {
        return JsonResult.ok(modelProcDefService.splitTable(tableName));
    }


    /**
     * 查询指定表中指定范围集合列表
     */
    @GetMapping("/data")
    public JsonResult tableData(@RequestParam String tableName, @RequestParam String min, @RequestParam String max, @RequestParam String include) {
        if (include == null) {
            return JsonResult.ok(Collections.emptyList());
        }
        return JsonResult.ok(modelProcDefService.tableData(tableName, min, max, include));
    }


    /**
     * 查询指定表中指定范围集合列表(折线图、柱状图)
     */
    @GetMapping("/data/list")
    public JsonResult tableDataSplit(@RequestParam String tableName, @RequestParam String min, @RequestParam String max, @RequestParam String include) {
        if (include == null) {
            return JsonResult.ok(Collections.emptyList());
        }
        return JsonResult.ok(modelProcDefService.tableDataSplit(tableName, min, max, include));
    }

    /**
     * 查询指定表中指定范围集合列表（饼图）
     */
    @GetMapping("/data/group")
    public JsonResult tableDataGroup(@RequestParam String tableName, @RequestParam String min,
                                     @RequestParam String max, @RequestParam String include, @RequestParam(defaultValue = "10") int size) {
        if (include == null) {
            return JsonResult.ok(Collections.emptyList());
        }
        return JsonResult.ok(modelProcDefService.tableDataGroup(tableName, min, max, include, size));
    }

    /**
     * 导出流程
     *
     * @param procDefId
     * @return
     */
    @GetMapping("/exportProcDef/{procDefId}")
    @Log(title = "建模工程", function = "导出流程", desc = "导出流程", serviceClass = ModelProcDefService.class, method = "getById", field = "name", paramExpression = "#procDefId", logType = LogTypeEnum.EXPORT)
    public void exportProcDef(@PathVariable("procDefId") Long procDefId, HttpServletResponse response) {
        modelProcUserService.checkProjectUserForProcDef(LoginHelper.getLoginUser(), ProcUserTypeEnum.USE, procDefId);
        JSONObject exportResult = modelProcDefService.exportProcDef(procDefId);
        byte[] buffer = exportResult.toJSONString().getBytes(StandardCharsets.UTF_8);
        String filename = "FlowExport_" + procDefId + "_" + UUID.randomUUID().toString() + ".json";
        FileUtil.downLoadByStream(response, new ByteArrayInputStream(buffer), filename);
    }

    /**
     * 导入流程
     *
     * @param modelProjectId
     * @return
     */
    @PostMapping("/importProcDef/{modelProjectId}")
    @Log(title = "建模工程", function = "导入流程", desc = "导入流程", paramExpression = "#modelProcDefName", logType = LogTypeEnum.INSERT)
    public JsonResult importProcDef(@PathVariable("modelProjectId") @NotBlank(message = "工程id不能为空") Long modelProjectId,
                                    @RequestParam("modelProcDefName") @NotBlank(message = "工程名称不能为空") String modelProcDefName,
                                    @RequestBody JSONObject jsonObject) {
        modelProcUserService.checkProjectUserForProcDef(LoginHelper.getLoginUser(), ProcUserTypeEnum.USE, modelProjectId);
        ModelProcDef newModelProcDef = modelProcDefService.importProcDef(modelProjectId, modelProcDefName, jsonObject, LoginHelper.getLoginUser());
        return JsonResult.ok(newModelProcDef);
    }


    /**
     * 复制流程操作
     *
     * @param flowId      流程id
     * @param flowCopyDTO 流程参数
     * @return
     */
    @PostMapping("/copyFlow/{flowId}")
    @Log(title = "建模工程", function = "复制流程", desc = "复制流程", paramExpression = "#flowCopyDTO.flowName", logType = LogTypeEnum.UPDATE)
    public JsonResult copyFlow(@PathVariable("flowId") Long flowId, @RequestBody @Valid FlowCopyDTO flowCopyDTO) {
        modelProcUserService.checkProjectUserForProcDef(LoginHelper.getLoginUser(), ProcUserTypeEnum.USE, flowId);
        Assert.notBlank(flowCopyDTO.getFlowName(), "流程名称必填");
        Assert.notBlank(flowCopyDTO.getContent(), "流程内容必填");
        ModelProcDef procDef = modelProcDefService.getById(flowId);
        Assert.notNull(procDef, "复制的流程数据不存在");
        ModelProcDefAddDTO modelProcDefAddDTO = new ModelProcDefAddDTO();
        modelProcDefAddDTO.setModelProjectId(procDef.getModelProjectId());
        modelProcDefAddDTO.setName(flowCopyDTO.getFlowName());
        modelProcDefAddDTO.setContent(flowCopyDTO.getContent());
        ModelProcDef newProcDef = modelProcDefService.saveModelProcDef(modelProcDefAddDTO, LoginHelper.getLoginUser());
        modelProcParamsService.copyModelProcParams(procDef.getId(), newProcDef.getId());
        return JsonResult.ok();
    }

    /**
     * 静态数据输入类型推导
     *
     * @param tableName
     * @return
     */
    @GetMapping("/typeInferForReadData")
    public JsonResult typeInferForReadData(@RequestParam("tableName") String tableName) {
        return JsonResult.ok(typeInferService.inferReadData(tableName));
    }

    /**
     * 类型推导(静态数据输入除外)
     *
     * @return
     */
    @PostMapping("/typeInferForNode")
    public JsonResult typeInferForNode(@RequestBody TypeInferRequestDTO preNodeType) {
        return JsonResult.ok(typeInferService.typeInferForNode(preNodeType));
    }

    /**
     * 获取运行时流程参数
     *
     * @return
     */
    @GetMapping("/getRuntimeFlowParam")
    public JsonResult getRuntimeFlowParam(@RequestParam("modelProcInstanceId") Long modelProcInstanceId, @RequestParam("modelProcNodeId") Long modelProcNodeId) {
        return JsonResult.ok(modelProcNodeExecService.getRuntimeFlowParam(modelProcInstanceId, modelProcNodeId));
    }
}
