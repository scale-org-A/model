package com.ikas.ai.resourcecenter.module.datasource.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ikas.ai.anno.Log;
import com.ikas.ai.enums.LogTypeEnum;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.config.basic.EditGroup;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.StreamDataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.service.StreamDataSourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @desc: STREAM类型数据源 controller
 * @author: wx
 * @date: 2023/7/5 15:15
 * @version: V1.0
 */
@RestController
@RequestMapping("/datasource/stream")
public class StreamDataSourceController {

    @Autowired
    private StreamDataSourceService streamDataSourceService;

    @PutMapping
    @SaCheckPermission(value = "data:stream:add")
    @Log(title = "数据源管理", function= "新增STREAM数据源", desc = "新增STREAM数据源", paramExpression = "#dto.name",logType = LogTypeEnum.INSERT)
    public JsonResult add(@RequestBody @Validated StreamDataSourceDTO dto) {
        return JsonResult.ok(streamDataSourceService.addStreamDataSource(dto));
    }

    @PostMapping
    @SaCheckPermission(value = "data:stream:update")
    @Log(title = "数据源管理", function= "修改STREAM数据源", desc = "修改STREAM数据源", paramExpression = "#dto.name",logType = LogTypeEnum.UPDATE)
    public JsonResult update(@RequestBody @Validated(EditGroup.class) StreamDataSourceDTO dto) {
        return JsonResult.ok(streamDataSourceService.updateStreamDataSource(dto));
    }

    @DeleteMapping("/{id}")
    @SaCheckPermission(value = "data:stream:delete")
    @Log(title = "数据源管理", function= "删除STREAM数据源", desc = "删除STREAM数据源", serviceClass = StreamDataSourceService.class, method = "getById", field = "name", paramExpression = "#id",logType = LogTypeEnum.DELETE)
    public JsonResult delete(@PathVariable("id") Long id) {
        return JsonResult.ok(streamDataSourceService.deleteStreamDataSource(id));
    }

    @GetMapping("/{id}")
    @SaCheckPermission(value = "data:stream:update")
    public JsonResult get(@PathVariable("id") Long id) {
        return JsonResult.ok(streamDataSourceService.getStreamDataSource(id));
    }

    @GetMapping("/check/{id}")
    public JsonResult check(@PathVariable("id") Long id) {
        return JsonResult.ok(streamDataSourceService.checkStreamDataSource(id));
    }

}
