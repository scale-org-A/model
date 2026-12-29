package com.ikas.ai.server.module.flow.controller;

import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.flow.dto.ModelProcParamsAddDTO;
import com.ikas.ai.server.module.flow.service.ModelProcParamsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


/**
 * 建模中心-建模平台-建模流程参数
 *
 * @author hubowei
 * @email hu.bowei@ikasinfo.com
 * @date 2023-02-14 15:10:23
 */
@RestController
@RequestMapping("/model/proc/def/params")
public class ModelProcParamsController {

    @Autowired
    private ModelProcParamsService modelProcParamsService;


    /**
     * 根据流程id 获取流程对应所有的参数
     *
     * @return
     */
    @GetMapping("/list/{modelProcDefId}")
    public JsonResult list(@PathVariable("modelProcDefId") long modelProcDefId) {
        return JsonResult.ok(modelProcParamsService.getProcDefParams(modelProcDefId));
    }

    /**
     * 保存或修改流程参数
     * @param dto
     */
    @PostMapping("/saveOrUpdate")
    public JsonResult saveOrUpdate(@Validated @RequestBody ModelProcParamsAddDTO dto) {
        modelProcParamsService.saveOrUpdate(dto, LoginHelper.getLoginUser());
        return JsonResult.ok();
    }

}
