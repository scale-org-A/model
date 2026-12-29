package com.ikas.ai.resourcecenter.module.datasource.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import cn.dev33.satoken.same.SaSameUtil;
import com.github.pagehelper.PageInfo;
import com.ikas.ai.anno.Log;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.enums.LogTypeEnum;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceDataQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.service.DataSourceService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/7/8 10:23
 * @version: V1.0
 */
@RestController
@RequestMapping("/datasource")
public class DataSourceController {

    @Resource
    private DataSourceService dataSourceService;


    @PostMapping("/{id}/enable")
    @SaCheckPermission(value = {"data:db:stop", "data:file:stop", "data:dir:stop", "data:api:stop", "data:stream:stop"}, mode = SaMode.OR)
    @Log(title = "数据源管理", function = "启用数据源", desc = "启用数据源", serviceClass = DataSourceService.class, method = "getById", field = "name", paramExpression = "#id", logType = LogTypeEnum.UPDATE)
    public JsonResult enable(@PathVariable("id") Long id) {
        return JsonResult.ok(dataSourceService.enable(id));
    }

    @PostMapping("/{id}/disable")
    @SaCheckPermission(value = {"data:db:stop", "data:file:stop", "data:dir:stop", "data:api:stop", "data:stream:stop"}, mode = SaMode.OR)
    @Log(title = "数据源管理", function = "禁用数据源", desc = "禁用数据源", serviceClass = DataSourceService.class, method = "getById", field = "name", paramExpression = "#id", logType = LogTypeEnum.UPDATE)
    public JsonResult disable(@PathVariable("id") Long id) {
        return JsonResult.ok(dataSourceService.disable(id));
    }

    @GetMapping("/data")
    public JsonResult getDSData(DataSourceDataQueryDTO dto) {
        return JsonResult.ok(dataSourceService.getDataSourceData(dto));
    }

    @GetMapping("/search")
    public JsonResult list(DataSourceQueryDTO dto) {
        return JsonResult.ok(new PageInfo<>(dataSourceService.listDataSource(dto)));
    }

    @GetMapping("/tn")
    public JsonResult tn(HttpServletRequest request) {
        return JsonResult.ok(request.getHeader(SaSameUtil.SAME_TOKEN));
    }

    @ApiOperation("查询特定类型的授权数据源分页")
    @GetMapping("/search/specific")
    @SaCheckPermission(value = {"data:source:list", "data:api:list", "data:file:list", "data:dir:list", "data:stream:list"}, mode = SaMode.OR)
    public JsonResult listSpecificDataSource(DataSourceQueryDTO dto) {
        return JsonResult.ok(new PageInfo<>(dataSourceService.listSpecificDataSourceByUser(dto)));
    }

    @ApiOperation("查询特定类型的授权数据源不分页")
    @GetMapping("/modelcenter/specific")
    public JsonResult modelCenterDataSource(DataSourceQueryDTO dto) {
        return JsonResult.ok(dataSourceService.modelCenterSpecificDataSourceByUser(dto));
    }

    @ApiOperation("数据源各类型数量统计")
    @GetMapping("/group/count")
    public JsonResult datasourceCount() {
        return JsonResult.ok(dataSourceService.groupCount());
    }

    @ApiOperation("测点管理-关联数据源-数据源结构树")
    @GetMapping("/binding/mete/tree")
    public JsonResult bindDataSourceTree(@RequestParam(required = false, defaultValue = "true") Boolean readTable) {
        return JsonResult.ok(dataSourceService.getBindMeteDataSourceTree(LoginHelper.getLoginUser(), readTable));
    }

    @ApiOperation("新增数据集-数据库结构树")
    @GetMapping("/dataset/tree")
    public JsonResult datasetDBTree(@RequestParam(required = false, defaultValue = "true") Boolean readTable) {
        return JsonResult.ok(dataSourceService.getDataSetDBTree(LoginHelper.getLoginUser(), readTable));
    }
}
