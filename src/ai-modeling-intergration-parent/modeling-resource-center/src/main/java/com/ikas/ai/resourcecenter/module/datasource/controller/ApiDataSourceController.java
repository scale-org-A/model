package com.ikas.ai.resourcecenter.module.datasource.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.github.pagehelper.PageHelper;
import com.ikas.ai.anno.Log;
import com.ikas.ai.enums.LogTypeEnum;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.config.basic.APIGroup;
import com.ikas.ai.resourcecenter.config.basic.EditGroup;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.ApiDataSourceAccessDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.ApiDataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.service.ApiDataSourceService;
import com.ikas.ai.resourcecenter.module.datasource.service.PermissionCheckService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @desc: API类型数据源 controller
 * @author: wx
 * @date: 2023/7/5 15:15
 * @version: V1.0
 */
@RestController
@RequestMapping("/datasource/api")
public class ApiDataSourceController {

    @Autowired
    private ApiDataSourceService apiDataSourceService;
    @Resource
    private PermissionCheckService permissionCheckService;

    @PutMapping
    @SaCheckPermission(value = "data:api:add")
    @Log(title = "数据源管理", function = "新增API数据源",  desc = "新增API数据源", paramExpression = "#dto.name",logType = LogTypeEnum.INSERT)
    public JsonResult add(@RequestBody @Validated(APIGroup.class) DataSourceDTO<ApiDataSourceDTO> dto) {
        return JsonResult.ok(apiDataSourceService.addApiDataSource(dto));
    }

    @PostMapping
    @SaCheckPermission(value = "data:api:update")
    @Log(title = "数据源管理", function = "修改API数据源",  desc = "修改API数据源", paramExpression = "#dto.name",logType = LogTypeEnum.UPDATE)
    public JsonResult update(@RequestBody @Validated(value = {EditGroup.class, APIGroup.class}) DataSourceDTO<ApiDataSourceDTO> dto) {
        return JsonResult.ok(apiDataSourceService.updateApiDataSource(dto));
    }

    @DeleteMapping("/{id}")
    @SaCheckPermission(value = "data:api:delete")
    @Log(title = "数据源管理", function = "删除API数据源",  desc = "删除API数据源", serviceClass = ApiDataSourceService.class, method = "getById", field = "name", paramExpression = "#id",logType = LogTypeEnum.DELETE)
    public JsonResult delete(@PathVariable("id") Long id) {
        return JsonResult.ok(apiDataSourceService.deleteApiDataSource(id));
    }

    @GetMapping("/{id}")
    @SaCheckPermission(value = "data:api:update")
    public JsonResult get(@PathVariable("id") Long id) {
        return JsonResult.ok(apiDataSourceService.getApiDataSource(id));
    }

    @GetMapping("/list")
    @SaCheckPermission(value = "data:api:list")
    public JsonResult page(DataSourceQueryDTO dto) {
        return JsonResult.ok(PageHelper.startPage(dto.getPageNum(), dto.getPageSize(), dto.getOrderBy()).doSelectPageInfo(() -> apiDataSourceService.listApiDataSource(dto)));
    }

    @PostMapping("/access")
    public JsonResult access(@RequestBody @Validated ApiDataSourceAccessDTO dto) {
//        Boolean permission = permissionCheckService.checkPermission(dto.getId(), AuthTypeEnum.API);
//        Assert.isTrue(permission, ()-> new BusinessException("您无权查看"));
        return JsonResult.ok(apiDataSourceService.accessApiDataSource(dto));
    }

    @GetMapping("/check/{id}")
    public JsonResult check(@PathVariable("id") Long id) {
        return JsonResult.ok(apiDataSourceService.checkApiDataSource(id));
    }

    @GetMapping("/check")
    public JsonResult check(@RequestParam String url, @RequestParam HttpMethod method) {
        return JsonResult.ok(apiDataSourceService.checkApiDataSource(url, method));
    }

}
