package com.ikas.ai.resourcecenter.module.modelmarket.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ikas.ai.BaseController;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.module.modelmarket.model.ModelMarket;
import com.ikas.ai.resourcecenter.module.modelmarket.model.dto.ModelMarketDTO;
import com.ikas.ai.resourcecenter.module.modelmarket.service.ModelFileService;
import com.ikas.ai.resourcecenter.module.modelmarket.service.ModelMarketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


/**
 * 模型文件库
 *
 * @author hubowei
 * @email hu.bowei@ikasinfo.com
 * @date 2022-12-12 17:47:23
 */
@RestController
@RequestMapping("/model/file")
public class ModelFileController extends BaseController {
    @Autowired
    private ModelFileService modelFileService;
    @Autowired
    private ModelMarketService modelMarketService;

    /**
     * 根据工程id查询分组后的模型名和模型文件
     * @param modelProjectId
     * @return
     */
    @GetMapping(value = "/queryModelLibrary")
    @SaCheckPermission(value = "model:center")
    public JsonResult queryModelLibrary(@RequestParam(value = "modelProjectId", required = false) Long modelProjectId){
        return JsonResult.ok(modelFileService.queryModelLibrary(modelProjectId));
    }

    /**
     * 新增模型分享
     * @param modelMarketDto
     * @return
     */
    @PostMapping("/addShare")
    public JsonResult addModelShare(@RequestBody ModelMarketDTO modelMarketDto) {
        ModelMarket add = modelMarketService.addModelShare(modelMarketDto);
        return JsonResult.ok(add);
    }

}
