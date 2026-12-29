package com.ikas.ai.resourcecenter.module.mete.controller;


import cn.hutool.core.lang.Assert;
import com.ikas.ai.BaseController;
import com.ikas.ai.anno.Pageable;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.module.mete.model.PlantStationUnit;
import com.ikas.ai.resourcecenter.module.mete.model.dto.PlantStationUnitDTO;
import com.ikas.ai.resourcecenter.module.mete.service.PlantStationService;
import com.ikas.ai.resourcecenter.module.mete.service.PlantStationUnitService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 厂站机组表(PlantStationUnit)表控制层
 *
 * @author makejava
 * @since 2024-06-06 14:18:43
 */
@RestController
@RequestMapping("/plantStationUnit")
public class PlantStationUnitController extends BaseController {
    /**
     * 服务对象
     */
    @Resource
    private PlantStationUnitService plantStationUnitService;
    @Resource
    private PlantStationService plantStationService;

    /**
     * 分页查询所有数据
     * @param plantStationUnit 查询实体
     * @return 所有数据
     */
    @GetMapping("/pageQuery")
    @Pageable(sortType = "desc", sortBy = "id")
    public JsonResult queryAll(PlantStationUnit plantStationUnit) {
        Assert.notNull(plantStationUnit.getPlantStationId(), "厂站ID必需");
        List<PlantStationUnit> list = this.plantStationUnitService.selectAll(plantStationUnit);
        return JsonResult.ok(list);
    }

    /**
     * 查询所有数据
     * @param plantStationUnit
     * @return
     */
    @GetMapping("/selectAll")
    public JsonResult selectAll(PlantStationUnit plantStationUnit) {
        Assert.notNull(plantStationUnit.getPlantStationId(), "厂站ID必需");
        List<PlantStationUnit> list = this.plantStationUnitService.selectAll(plantStationUnit);
        return JsonResult.ok(list);
    }

    /**
     * 通过主键查询单条数据
     *
     * @param id 主键
     * @return 单条数据
     */
    @GetMapping("/get/{id}")
    public JsonResult selectOne(@PathVariable("id") Long id) {
        return JsonResult.ok(this.plantStationUnitService.getById(id));
    }

    /**
     * 根据厂站id 查询机组列表
     * @param plantStationId
     * @return
     */
    @GetMapping("/list/{plantStationId}")
    public JsonResult selectUnitListByPlantStationId(@PathVariable("plantStationId") Long plantStationId){
        List<PlantStationUnit> list = plantStationUnitService.selectUnitListByPlantStationId(plantStationId);
        return JsonResult.ok(list);
    }


    /**
     * 新增数据或修改数据
     *
     * @param plantStationUnitDTO 实体对象
     * @return 新增结果
     */
    @PostMapping("/insertOrUpdate")
    public JsonResult insertOrUpdate(@RequestBody @Valid PlantStationUnitDTO plantStationUnitDTO) {
        this.plantStationUnitService.insertOrUpdate(plantStationUnitDTO);
        return JsonResult.ok();
    }



    /**
     * 删除数据
     *
     * @param idList 主键结合
     * @return 删除结果
     */
    @DeleteMapping
    public JsonResult delete(@RequestParam("idList") List<Long> idList, @RequestParam("plantStationId") Long plantStationId) {
        Assert.notEmpty(idList, "ID必需");
        Assert.notNull(plantStationId, "厂站ID必需");
        plantStationService.validateOperation(plantStationId);
        this.plantStationUnitService.deleteByIds(plantStationId, idList);
        return JsonResult.ok();
    }



}

