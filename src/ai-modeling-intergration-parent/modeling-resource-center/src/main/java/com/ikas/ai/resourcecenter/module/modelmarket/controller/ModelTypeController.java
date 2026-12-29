package com.ikas.ai.resourcecenter.module.modelmarket.controller;

import com.ikas.ai.BaseController;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.module.modelmarket.model.dto.ModelTypeDTO;
import com.ikas.ai.resourcecenter.module.modelmarket.service.ModelTypeService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @Classname ModelTypeController
 * @Description 模型分类管理
 * @Version 1.0.0
 * @Date 2023/7/5 10:25
 * @Created by chen.junhong
 */
@RestController
@RequestMapping("/model/type")
public class ModelTypeController extends BaseController {


    @Resource
    private ModelTypeService modelTypeService;

    /**
     * 获取模型的树形结构
     * @return
     */
    @GetMapping(value = "/tree")
    public JsonResult getDeviceTypeTree() {
        return JsonResult.ok(modelTypeService.getModelTypeTree());
    }

    /**
     * 新建类型
     * @param modelTypeDTO
     * @return
     */
    @PostMapping("/add")
    public JsonResult add(@RequestBody ModelTypeDTO modelTypeDTO) {
        return JsonResult.ok(modelTypeService.add(modelTypeDTO));
    }


    /**
     * 模型移动到新节点
     * @param modelTypeDTO
     * @return
     */
    @PutMapping("/moveModel")
    public JsonResult moveModel(@RequestBody ModelTypeDTO modelTypeDTO) {
        modelTypeService.moveModel(modelTypeDTO.getParentId(), modelTypeDTO.getModelId());
        return JsonResult.ok();
    }

    /**
     * 删除模型分类
     * @param modelTypeId 模型类型id
     * @return
     */
    @DeleteMapping("/{modelTypeId}")
    public JsonResult deleteModel(@PathVariable("modelTypeId")Long modelTypeId) {
        modelTypeService.deleteModelType(modelTypeId);
        return JsonResult.ok();
    }

    /**
     * 重命名类型
     * @return
     */
    @PutMapping("/rename")
    public JsonResult rename(@RequestBody ModelTypeDTO modelTypeDTO) {
        modelTypeService.rename(modelTypeDTO.getId(), modelTypeDTO.getNewName());
        return JsonResult.ok();
    }

}
