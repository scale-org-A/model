package com.ikas.ai.resourcecenter.module.components.controller;

import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.module.components.service.IFormulaFunctionService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author: wang.qining
 * @date: 2023/10/16 15:00
 */
@RestController
@RequestMapping("/function")
public class FunctionController {

    @Autowired
    private IFormulaFunctionService service;

    @GetMapping("/type/list")
    @ApiOperation(value = "函数类型列表")
    public JsonResult typeList() {
        return JsonResult.ok(service.getTypeList());
    }

    @GetMapping("/list")
    @ApiOperation(value = "函数列表（和函数列表一并返回，过滤由前端做）")
    public JsonResult list() {
        return JsonResult.ok(service.getList());
    }

    @PostMapping("/add")
    public JsonResult add(@RequestBody Map<String, String> param) {
        service.add(param.get("json"));
        return JsonResult.ok();
    }
}
