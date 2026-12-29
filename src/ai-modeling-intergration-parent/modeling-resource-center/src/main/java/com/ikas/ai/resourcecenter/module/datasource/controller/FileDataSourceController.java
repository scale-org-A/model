package com.ikas.ai.resourcecenter.module.datasource.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.github.pagehelper.PageHelper;
import com.ikas.ai.anno.Log;
import com.ikas.ai.enums.LogTypeEnum;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.config.basic.EditGroup;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.FileDataSourceAddOrUpdateDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.FileDataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.FileDataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.DataSourceVO;
import com.ikas.ai.resourcecenter.module.datasource.service.FileDataSourceService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @desc: 文件类型数据源 controller
 * @author: wx
 * @date: 2023/7/7 17:28
 * @version: V1.0
 */
@RestController
@RequestMapping("/datasource/file")
public class FileDataSourceController {

    @Resource
    private FileDataSourceService fileDataSourceService;

    @GetMapping("/test")
    public String test() {
        return JsonResult.success("success");
    }

    /**
     * 新增和修改接口，---最新版本（文件上传替换成minio分片上传）
     *
     * @param fileDataSourceAddOrUpdateDTO
     * @return
     */
    @PostMapping("/insertOrUpdate")
    @SaCheckPermission(value = "data:file:add")
    @Log(title = "数据源管理", function= "新增/修改文件数据源", desc = "新增/修改文件数据源", serviceClass = FileDataSourceService.class, method = "getFileDataSource", field = "name", paramExpression = "#fileDataSourceAddOrUpdateDTO.id",logType = LogTypeEnum.UPDATE)
    public JsonResult insertOrUpdate(@RequestBody @Validated FileDataSourceAddOrUpdateDTO fileDataSourceAddOrUpdateDTO) {
        DataSourceVO<FileDataSource> dataSourceVO = fileDataSourceService.insertOrUpdate(fileDataSourceAddOrUpdateDTO);
        return JsonResult.ok(dataSourceVO);
    }

    @PutMapping
    @SaCheckPermission(value = "data:file:add")
    @Log(title = "数据源管理", function= "新增文件数据源", desc = "新增文件数据源", paramExpression = "#dto.name",logType = LogTypeEnum.INSERT)
    public JsonResult add(@Validated FileDataSourceDTO dto) {
        return JsonResult.ok(fileDataSourceService.addFileDataSource2(dto));
    }

    @DeleteMapping("/{id}")
    @SaCheckPermission(value = "data:file:delete")
    @Log(title = "数据源管理", function= "删除文件数据源", desc = "删除文件数据源", serviceClass = FileDataSourceService.class, method = "getById", field = "name", paramExpression = "#id",logType = LogTypeEnum.DELETE)
    public JsonResult delete(@PathVariable("id") Long id) {
        return JsonResult.ok(fileDataSourceService.deleteFileDataSource(id));
    }

    @PostMapping
    @SaCheckPermission(value = "data:file:update")
    @Log(title = "数据源管理", function= "修改文件数据源", desc = "修改文件数据源", paramExpression = "#dto.name",logType = LogTypeEnum.UPDATE)
    public JsonResult update(@RequestBody @Validated(EditGroup.class) DataSourceDTO<?> dto) {
        return JsonResult.ok(fileDataSourceService.updateFileDataSource(dto));
    }

    /**
     * 获取详情
     *
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @SaCheckPermission(value = "data:file:update")
    public JsonResult get(@PathVariable("id") Long id) {
        return JsonResult.ok(fileDataSourceService.getFileDataSource(id));
    }

    @GetMapping("/list")
    @SaCheckPermission(value = "data:file:list")
    public JsonResult page(DataSourceQueryDTO dto) {
        return JsonResult.ok(PageHelper.startPage(dto.getPageNum(), dto.getPageSize(), dto.getOrderBy()).doSelectPageInfo(() -> fileDataSourceService.listFileDataSource(dto)));
    }

    @GetMapping("/types")
    public JsonResult types() {
        return JsonResult.ok(fileDataSourceService.listFileType());
    }

}
