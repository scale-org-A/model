package com.ikas.ai.resourcecenter.module.modelmarket.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ikas.ai.BaseController;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.module.modelmarket.model.ModelMarket;
import com.ikas.ai.resourcecenter.module.modelmarket.model.dto.ModelMarketDTO;
import com.ikas.ai.resourcecenter.module.modelmarket.model.dto.ModelQueryDTO;
import com.ikas.ai.resourcecenter.module.modelmarket.service.ModelMarketService;
import com.ikas.ai.resourcecenter.module.modelmarket.service.ModelTypeService;
import com.ikas.ai.resourcecenter.module.modelmarket.vo.ModelTypeTreeNodeVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;

/**
 * @Classname ModelController
 * @Description 模型集市
 * @Version 1.0.0
 * @Date 2023/7/4 15:59
 * @Created by chen.junhong
 */
@Controller
@RequestMapping("/model")
public class ModelController extends BaseController {

    @Autowired
    private ModelMarketService modelMarketService;
    @Autowired
    private ModelTypeService modelTypeService;


    /**
     * 模型列表
     * @param modelDto
     * @return
     */
    @GetMapping("/pageQuery")
    @SaCheckPermission(value = "model:manage:list")
    public JsonResult pageQuery(ModelQueryDTO modelDto) {
        return JsonResult.ok(modelMarketService.pageQuery(modelDto));
    }


    /**
     * 导入模型
     * @param modelDto
     * @param multipartFile
     * @return
     */
    @PostMapping("/import")
    @SaCheckPermission(value = "model:manage:import")
    public JsonResult importModel(ModelMarketDTO modelDto,
                                  @RequestParam("file") MultipartFile multipartFile) {
        ModelMarket add = modelMarketService.importModel(modelDto, multipartFile);
        return JsonResult.ok(add);
    }

    /**
     * 导出模型
     * @param modelId
     * @return
     */
    @GetMapping("/export/{modelId}")
    @SaCheckPermission(value = "model:manage:export")
    public JsonResult exportModel(@PathVariable("modelId")Long modelId, HttpServletResponse response) {
        modelMarketService.exportModel(modelId, response);
        return JsonResult.ok();
    }


    /**
     * 查询模型详情
     * @param modelId 模型id
     * @return
     */
    @GetMapping("/{modelId}")
    public JsonResult getModel(@PathVariable("modelId")Long modelId) {
        return JsonResult.ok(modelMarketService.getById(modelId));
    }

    /**
     * 模型按类型分组
     * @return
     */
    @GetMapping("/treeByType")
    public JsonResult treeByModelType(){
        modelTypeService.getUserRootModelType();
        ModelTypeTreeNodeVo modelTypeTreeNodeVo = modelTypeService.treeByModelType();
        return JsonResult.ok(modelTypeTreeNodeVo);
    }

    @PutMapping("/audit")
    @SaCheckPermission(value = "model:manage:audit")
    public JsonResult audit(@RequestBody ModelMarketDTO modelDto) {
        modelMarketService.audit(modelDto);
        return JsonResult.ok();
    }


    /**
     * 删除
     * @param modelId 模型id
     * @return
     */
    @DeleteMapping("/{modelId}")
    @SaCheckPermission(value = "model:manage:delete")
    public JsonResult deleteModel(@PathVariable("modelId")Long modelId) {
        modelMarketService.deleteModel(modelId);
        return JsonResult.ok();
    }

    /**
     * 修改模型
     * @param modelDto
     * @return
     */
    @PostMapping("/update")
    @SaCheckPermission(value = "model:manage:update")
    public JsonResult update(@RequestBody ModelMarketDTO modelDto) {
        modelMarketService.update(modelDto);
        return JsonResult.ok();
    }

}
