package com.ikas.ai.server.module.flow.controller;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.flow.dto.ModelProcDefVersionDTO;
import com.ikas.ai.server.module.flow.model.ModelProcDefVersion;
import com.ikas.ai.server.module.flow.model.ModelProcParams;
import com.ikas.ai.server.module.flow.service.ModelProcDefVersionService;
import com.ikas.ai.server.module.model.model.ModelApp;
import com.ikas.ai.server.module.model.service.ModelAppService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 流程版本
 *
 * @ClassName: FlowVersionController
 * @author: qi.yilai
 * @create: 2024-12-10 14:15
 */
@RestController
@RequestMapping("/proc/version")
public class FlowVersionController {

    @Resource
    private ModelProcDefVersionService modelProcDefVersionService;

    @Resource
    private ModelAppService modelAppService;

    /**
     * 保存流程版本
     *
     * @param modelProcDefVersionDTO
     * @return
     */
    @PostMapping("/saveModelProcDefVersion")
    public JsonResult saveModelProcDefVersion(@RequestBody ModelProcDefVersionDTO modelProcDefVersionDTO) {
        return JsonResult.ok(modelProcDefVersionService.saveModelProcDefVersion(modelProcDefVersionDTO));
    }

    /**
     * 获取流程版本最大的版本号
     *
     * @param modelProcDefId 关联的流程id
     * @return
     */
    @GetMapping("/getMaxVersion/{modelProcDefId}")
    public JsonResult getMaxVersion(@PathVariable("modelProcDefId") Long modelProcDefId) {
        return JsonResult.ok(modelProcDefVersionService.maxVersion(modelProcDefId));
    }

    /**
     * 预览流程所有保存的版本
     *
     * @param modelProcDefId 关联的流程id
     * @return
     */
    @GetMapping("/listModelProcDefVersion/{modelProcDefId}")
    public JsonResult listModelProcDefVersion(@PathVariable("modelProcDefId") Long modelProcDefId) {
        return JsonResult.ok(modelProcDefVersionService.getDefVersionList(modelProcDefId));
    }

    /**
     * 预览流程所有保存的版本（简要版本）
     *
     * @param modelProcDefId 关联的流程id
     * @return
     */
    @GetMapping("/listSimplyModelProcDefVersion/{modelProcDefId}")
    public JsonResult listSimplyModelProcDefVersion(@PathVariable("modelProcDefId") Long modelProcDefId) {
        return JsonResult.ok(modelProcDefVersionService.getSimpleyDefVersionList(modelProcDefId));
    }

    /**
     * 删除某个历史版本
     *
     * @param id 流程版本的id
     * @return
     */
    @DeleteMapping("/deleteModelProcDefVersion/{id}")
    public JsonResult deleteModelProcDefVersion(@PathVariable("id") Long id) {
        List<ModelApp> apps = modelAppService.modelAppLinkFlowVersion(id);
        if (!CollectionUtil.isEmpty(apps)) {
            String name = apps.stream().map(ModelApp::getName).collect(Collectors.joining("、", "【", "】"));
            throw new BusinessException(String.format("该版本被应用%s关联，无法删除", name));
        }
        return JsonResult.ok(modelProcDefVersionService.removeById(id));
    }

    /**
     * 选择某个版本进行流程恢复
     *
     * @param id 流程版本的id
     * @return
     */
    @PostMapping("/rollBack/{id}")
    public JsonResult rollBack(@PathVariable("id") Long id) {
        return JsonResult.ok(modelProcDefVersionService.rollBack(id));
    }

    /**
     * 选择某个版本返回流程参数
     *
     * @param id 流程版本的id
     * @return
     */
    @GetMapping("/params/{id}")
    public JsonResult params(@PathVariable("id") Long id) {
        ModelProcDefVersion modelProcDefVersion = modelProcDefVersionService.getById(id);
        List<ModelProcParams> params = Lists.newArrayList();
        if (StringUtil.isNotEmpty(modelProcDefVersion.getFlowParam())) {
            params = JSON.parseArray(modelProcDefVersion.getFlowParam(), ModelProcParams.class);
        }
        return JsonResult.ok(params);
    }
}