package com.ikas.ai.resourcecenter.module.datasource.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import com.ikas.ai.anno.Log;
import com.ikas.ai.common.miniIO.MyMinioClient;
import com.ikas.ai.enums.LogTypeEnum;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.config.basic.EditGroup;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DirDataSourceAddOrUpdateDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DirDataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DirDataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.DataSourceVO;
import com.ikas.ai.resourcecenter.module.datasource.service.DirDataSourceService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @desc: 目录类型数据源 controller
 * 选择多个文件上传
 * 如果选择的文件只有csv和xlsx格式则可以合并成为一个csv
 * 第一列为time，后序列名分别为文件名称（测点编码）
 * @author: wx
 * @date: 2023/7/13 14:32
 * @version: V1.0
 */
@RestController
@RequestMapping("/datasource/dir")
public class DirDataSourceController {

    @Resource
    private MyMinioClient myMinioClient;
    @Resource
    private DirDataSourceService dirDataSourceService;

    /**
     * 新版新增和修改接口 -- modify by dbh
     *
     * @param dirDataSourceDTO
     * @return
     */
    @PostMapping("/submit")
    @SaCheckPermission(value = {"data:dir:add", "data:dir:update"}, mode = SaMode.OR)
    @Log(title = "数据源管理", function = "新增/修改目录数据源",  desc = "新增/修改目录数据源", serviceClass = DirDataSourceService.class, method = "getDirDataSource", field = "name", paramExpression = "#dirDataSourceDTO.id",logType = LogTypeEnum.UPDATE)
    public JsonResult addDirAllFile(@RequestBody @Validated DirDataSourceAddOrUpdateDTO dirDataSourceDTO) {
        DataSourceVO<DirDataSource> dataSourceVO = dirDataSourceService.addDirAllFileInfo(dirDataSourceDTO);
        return JsonResult.ok(dataSourceVO);
    }


    /**
     * 旧版 --新增文件夹数据源接口
     *
     * @param dto
     * @return
     */
    @PutMapping
    @SaCheckPermission(value = "data:dir:add")
    @Log(title = "数据源管理", function = "新增目录数据源",  desc = "新增目录数据源", paramExpression = "#dirDataSourceDTO.name",logType = LogTypeEnum.INSERT)
    public JsonResult add(@Validated DirDataSourceDTO dto) {
        return JsonResult.ok(dirDataSourceService.addDirDataSource(dto));
    }

    @DeleteMapping("/{id}")
    @SaCheckPermission(value = "data:dir:delete")
    @Log(title = "数据源管理", function = "删除目录数据源",  desc = "删除目录数据源", serviceClass = DirDataSourceService.class, method = "getById", field = "name", paramExpression = "#id",logType = LogTypeEnum.DELETE)
    public JsonResult delete(@PathVariable("id") Long id) {
        return JsonResult.ok(dirDataSourceService.deleteDirDataSource(id));
    }

    @PostMapping
    @SaCheckPermission(value = "data:dir:update")
    @Log(title = "数据源管理", function = "修改目录数据源",  desc = "修改目录数据源", paramExpression = "#dirDataSourceDTO.name",logType = LogTypeEnum.UPDATE)
    public JsonResult update(@RequestBody @Validated(EditGroup.class) DataSourceDTO<?> dto) {
        return JsonResult.ok(dirDataSourceService.updateDirDataSource(dto));
    }

    @GetMapping("/{id}")
    @SaCheckPermission(value = "data:dir:update")
    public JsonResult get(@PathVariable("id") Long id) {
        return JsonResult.ok(dirDataSourceService.getDirDataSource(id));
    }

    @GetMapping("/file/url")
    public JsonResult getPresignedObjectUrl(@RequestParam("bucket") String bucket, @RequestParam("object") String object) {
        return JsonResult.ok(myMinioClient.getPresignedObjectUrl(bucket, object));
    }

}
