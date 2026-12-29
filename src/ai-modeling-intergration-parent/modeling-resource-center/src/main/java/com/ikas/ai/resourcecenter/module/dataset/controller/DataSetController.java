package com.ikas.ai.resourcecenter.module.dataset.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.github.pagehelper.PageInfo;
import com.ikas.ai.anno.Log;
import com.ikas.ai.enums.LogTypeEnum;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.module.dataset.model.dto.DataSetDTO;
import com.ikas.ai.resourcecenter.module.dataset.model.dto.DataSetSaveDTO;
import com.ikas.ai.resourcecenter.module.dataset.model.po.DataSet;
import com.ikas.ai.resourcecenter.module.dataset.service.DataSetFilesService;
import com.ikas.ai.resourcecenter.module.dataset.service.DataSetService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Map;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/7/6 13:41
 * @version: V1.0
 */
@Api(tags = "数据集控制器")
@RequestMapping("/dataset")
@RestController
public class DataSetController {

    @Resource
    private DataSetService dataSetService;
    @Resource
    private DataSetFilesService dataSetFilesService;

    /**
     * 数据集分页
     *
     * @param dto
     * @return
     */
    @GetMapping("/pageQuery")
    @SaCheckPermission(value = {"dataset:manage:list"})
    public JsonResult pageQuery(DataSetDTO dto) {
        return JsonResult.ok(new PageInfo<>(dataSetService.pageQuery(dto)));
    }

    @ApiOperation("查询数据集分页-建模平台引用")
    @GetMapping("/search")
    @SaCheckPermission(value = {"model:center"})
    public JsonResult search(DataSetDTO dto) {
        return JsonResult.ok(new PageInfo<>(dataSetService.listSets(dto)));
    }

    @ApiOperation("查询数据集")
    @GetMapping("/{objId}")
    public JsonResult findDataSet(@PathVariable("objId") Long objId) {
        return JsonResult.ok(dataSetService.findDataSet(objId));
    }

    @ApiOperation("保存数据集")
    @PutMapping
    @SaCheckPermission(value = "dataset:manage:add")
    @Log(title = "数据集管理", function = "新增数据集", desc = "新增数据集", paramExpression = "#dto.name", logType = LogTypeEnum.INSERT)
    public JsonResult saveDataSet(@RequestBody DataSetSaveDTO dto) {
        return JsonResult.ok(dataSetService.saveDataSet(dto));
    }

    @ApiOperation("修改数据集")
    @PostMapping("/{objId}")
    @SaCheckPermission(value = "dataset:manage:update")
    @Log(title = "数据集管理", function = "修改数据集", desc = "修改数据集", paramExpression = "#dto.name", logType = LogTypeEnum.UPDATE)
    public JsonResult updateDataSet(@RequestBody DataSetSaveDTO dto, @PathVariable("objId") Long objId) {
        dto.setId(objId);
        return JsonResult.ok(dataSetService.updateDataSet(dto));
    }

    @ApiOperation("数据集暂存sql")
    @PostMapping("/updateSql/{objId}")
    public JsonResult updateSql(@RequestBody DataSetSaveDTO dto, @PathVariable("objId") Long objId) {
        dto.setId(objId);
        return JsonResult.ok(dataSetService.updateSql(dto));
    }

    @ApiOperation("删除数据集")
    @DeleteMapping("/{objId}")
    @SaCheckPermission(value = "dataset:manage:delete")
    @Log(title = "数据集管理", function = "删除数据集", desc = "删除数据集", serviceClass = DataSetService.class, method = "getById", field = "name", paramExpression = "#objId", logType = LogTypeEnum.DELETE)
    public JsonResult deleteDataSet(@PathVariable("objId") Long objId) {
        return JsonResult.ok(dataSetService.deleteDataSet(objId));
    }

    @ApiOperation("静态数据集列表查询")
    @GetMapping("/staticDataSetList")
    public JsonResult staticDataSetList() {
        return JsonResult.ok((dataSetService.staticDataSetList()));
    }

    @ApiOperation("根据dataSetId查询files")
    @GetMapping("/getFilesByDataSetId/{dataSetId}")
    public JsonResult getFilesByDataSetId(@PathVariable("dataSetId") Long dataSetId) {
        return JsonResult.ok(dataSetFilesService.getByDataSetId(dataSetId));
    }

    /**
     * 数据集分享
     */
    @PostMapping("/shareDataSet")
    public JsonResult shareDataSet(@RequestBody Map<String, String> params) {
        dataSetService.shareDataSet(params);
        return JsonResult.ok();
    }

    /**
     * 数据集数据查看
     */
    @GetMapping("/dataView/{dataSetId}/{page}/{pageSize}")
    public JsonResult dataView(@PathVariable("dataSetId") Long dataSetId, @PathVariable("page") Integer page, @PathVariable("pageSize") Integer pageSize) {
        return JsonResult.ok(dataSetService.dataView(dataSetId, page, pageSize));
    }

    /**
     * 建模工程-可视化图标 专用
     * 查询指定表中指定范围集合列表
     */
    @GetMapping("/data/{dataSetId}/{page}/{pageSize}")
    public JsonResult tableData(@PathVariable Long dataSetId, @PathVariable("page") Integer page, @PathVariable("pageSize") Integer pageSize, @RequestParam("includes") String includes) {
        if (StringUtils.isEmpty(includes)) {
            return JsonResult.ok(Collections.emptyList());
        }
        return JsonResult.ok(dataSetService.tableData(dataSetId, page, pageSize, includes));
    }


    /**
     * 建模工程-可视化图标 专用
     * 查询指定表中指定范围集合列表(折线图、柱状图)
     */
    @GetMapping("/data/list/{dataSetId}/{page}/{pageSize}")
    public JsonResult tableDataSplit(@PathVariable Long dataSetId, @PathVariable("page") Integer page, @PathVariable("pageSize") Integer pageSize, @RequestParam("includes") String includes) {
        if (StringUtils.isEmpty(includes)) {
            return JsonResult.ok(Collections.emptyList());
        }
        return JsonResult.ok(dataSetService.tableDataList(dataSetId, page, pageSize, includes));
    }

    /**
     * 建模工程-可视化图标 专用
     * 查询指定表中指定范围集合列表（饼图）
     */
    @GetMapping("/data/group/{dataSetId}/{page}/{pageSize}")
    public JsonResult tableDataGroup(@PathVariable Long dataSetId, @PathVariable("page") Integer page, @PathVariable("pageSize") Integer pageSize, @RequestParam("includes") String includes) {
        if (StringUtils.isEmpty(includes)) {
            return JsonResult.ok(Collections.emptyList());
        }
        return JsonResult.ok(dataSetService.tableDataGroup(dataSetId, page, pageSize, includes));
    }

    /**
     * 数据源生成数据集
     */
    @PostMapping("/datasource/generateDataset/{datasourceId}")
    @Log(title = "数据集管理", function = "数据源生成数据集", desc = "数据源生成数据集", serviceClass = DataSetService.class, method = "getById", field = "name", paramExpression = "#dto.id", logType = LogTypeEnum.INSERT)
    public JsonResult dsGenerateDataset(@PathVariable("datasourceId") Long datasourceId, @RequestBody DataSetSaveDTO dto) {
        return JsonResult.ok(dataSetService.dsGenerateDataset(datasourceId, dto));
    }

    /**
     * 获取数据集对应的CK表名
     *
     * @param dataSetId
     * @return
     */
    @GetMapping("/selectTableName/{dataSetId}")
    public JsonResult selectTableName(@PathVariable("dataSetId") Long dataSetId) {
        DataSet dataSet = dataSetService.getById(dataSetId);
        String clusterTableName = dataSet.getClusterTableName();
        return JsonResult.ok(clusterTableName);
    }

    @GetMapping("/getByClusterTableName/{clusterTableName}")
    public JsonResult getByClusterTableName(@PathVariable("clusterTableName") String clusterTableName) {
        return JsonResult.ok(dataSetService.getByClusterTableName(clusterTableName));
    }

}
