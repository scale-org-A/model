package com.ikas.ai.resourcecenter.module.mete.controller;

import com.github.pagehelper.PageHelper;
import com.ikas.ai.anno.Pageable;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.config.basic.EditGroup;
import com.ikas.ai.resourcecenter.module.mete.model.PlantStation;
import com.ikas.ai.resourcecenter.module.mete.model.dto.PlantStationDTO;
import com.ikas.ai.resourcecenter.module.mete.model.dto.PlantStationQueryDTO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.PlantStationVO;
import com.ikas.ai.resourcecenter.module.mete.service.PlantStationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @desc: 测点数据分析-厂站管理
 * @author: wx
 * @date: 2023/10/17 13:45
 * @version: V1.0
 */
@RestController
@RequestMapping("/plantStation")
public class PlantStationController {

    @Autowired
    private PlantStationService plantStationService;

    /**
     * 历史分页查询- 保留
     * @param dto
     * @return
     */
    @GetMapping("/list")
    public JsonResult page(PlantStationQueryDTO dto) {
        return JsonResult.ok(PageHelper.startPage(dto.getPage(), dto.getSize(), dto.getOrderBy()).doSelectPageInfo(() -> plantStationService.listPlantStation(dto)));
    }

    /**
     * v1.6版本分页查询
     * @param name
     * @return
     * @author dbh
     */
    @GetMapping("/pageQuery")
    @Pageable(sortBy = "a.create_time", sortType = "desc")
    public JsonResult selectAll(String name){
        List<PlantStationVO> list =  plantStationService.pageQuery(name);
        return JsonResult.ok(list);
    }

    @PutMapping
    public JsonResult addPlantStation(@RequestBody @Validated PlantStationDTO dto) {
        return JsonResult.ok(plantStationService.addPlantStation(dto));
    }


    @PostMapping
    public JsonResult updatePlantStation(@RequestBody @Validated(value = {EditGroup.class}) PlantStationDTO dto) {
        return JsonResult.ok(plantStationService.updatePlantStation(dto));
    }

    @DeleteMapping("/{id}")
    public JsonResult deletePlantStation(@PathVariable("id") Long id) {
        return JsonResult.ok(plantStationService.deletePlantStation(id));
    }

    @GetMapping("/info/{id}")
    public JsonResult get(@PathVariable("id") Long id) {
        return JsonResult.ok(plantStationService.getById(id));
    }


    /**
     * 测点分析分页查询功能
     * @param dto
     * @return
     */
    @GetMapping("/all")
    public JsonResult all(PlantStationQueryDTO dto) {
        List<PlantStation> plantStations = plantStationService.listPlantStation(dto);
        return JsonResult.ok(plantStations);
    }

}
