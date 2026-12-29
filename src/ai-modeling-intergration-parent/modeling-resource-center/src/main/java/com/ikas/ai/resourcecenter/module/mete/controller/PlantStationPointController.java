package com.ikas.ai.resourcecenter.module.mete.controller;


import cn.hutool.core.lang.Assert;
import com.ikas.ai.BaseController;
import com.ikas.ai.anno.Pageable;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.module.mete.model.PlantStationPoint;
import com.ikas.ai.resourcecenter.module.mete.model.vo.PlantStationPointVO;
import com.ikas.ai.resourcecenter.module.mete.service.PlantStationPointService;
import com.ikas.ai.resourcecenter.module.mete.service.PlantStationService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * 通用点名表(PlantStationPoint)表控制层
 *
 * @author makejava
 * @since 2024-06-06 14:18:43
 */
@RestController
@RequestMapping("/plantStationPoint")
public class PlantStationPointController extends BaseController {
    /**
     * 服务对象
     */
    @Resource
    private PlantStationPointService plantStationPointService;
    @Resource
    private PlantStationService plantStationService;

    /**
     * 分页查询所有数据
     *
     * @param plantStationPoint 查询实体
     * @return 所有数据
     */
    @GetMapping("/pageQuery")
    @Pageable(sortType = "desc", sortBy = "id")
    public JsonResult selectAll(PlantStationPoint plantStationPoint) {
        Assert.notNull(plantStationPoint.getPlantStationId(), "厂站ID必需");
        List<PlantStationPoint> list = this.plantStationPointService.selectAll(plantStationPoint);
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
        return JsonResult.ok(this.plantStationPointService.getById(id));
    }

    /**
     * 根据厂站id 查询通用点名列表
     *
     * @param plantStationId
     * @return
     */
    @GetMapping("/list/{plantStationId}")
    public JsonResult selectUnitListByPlantStationId(@PathVariable("plantStationId") Long plantStationId) {
        List<PlantStationPointVO> list = plantStationPointService.selectUnitListByPlantStationId(plantStationId);
        return JsonResult.ok(list);
    }

    /**
     * 根据厂站id 查询可用的通用点名列表
     *
     * @param plantStationId
     * @return
     */
    @GetMapping("/active/{plantStationId}")
    @Pageable(sortBy = "a.id" ,sortType = "desc")
    public JsonResult selectActiveUnitListByPlantStationId(@PathVariable("plantStationId") Long plantStationId,
                                                           @RequestParam(value = "name", required = false) String name) {
        List<PlantStationPointVO> list = plantStationPointService.selectActiveUnitListByPlantStationId(plantStationId, name);
        return JsonResult.ok(list);
    }

    /**
     * 新增数据
     *
     * @param plantStationPoint 实体对象
     * @return 新增结果
     */
    @PostMapping("/insert")
    public JsonResult insert(@RequestBody PlantStationPoint plantStationPoint) {
        plantStationService.validateOperation(plantStationPoint.getPlantStationId());
        return JsonResult.ok(this.plantStationPointService.saveInfo(plantStationPoint));
    }

    /**
     * 修改数据
     *
     * @param plantStationPoint 实体对象
     * @return 修改结果
     */
    @PutMapping("/update")
    public JsonResult update(@RequestBody PlantStationPoint plantStationPoint) {
        plantStationService.validateOperation(plantStationPoint.getPlantStationId());
        return JsonResult.ok(this.plantStationPointService.updateInfo(plantStationPoint));
    }

    /**
     * 删除数据
     *
     * @param idList 主键结合
     * @return 删除结果
     */
    @DeleteMapping
    public JsonResult delete(@RequestParam(name = "idList", required = false) String idList,
                             @RequestParam Boolean checked,
                             @RequestParam(name = "name", required = false) String name,
                             @RequestParam(name = "plantStationId", required = false) Long plantStationId) {
        plantStationService.validateOperation(plantStationId);
        this.plantStationPointService.deleteByIds(plantStationId, idList, checked, name);
        return JsonResult.ok();
    }

    /**
     * 导入csv文件
     *
     * @param file
     * @return
     */
    @PostMapping("/import")
    public JsonResult importCSV(MultipartFile file, Long plantStationId) {
        Assert.notNull(file, "CSV文件必填");
        Assert.notNull(plantStationId, "厂站ID必需");
        try {
            getFileSize(file.getInputStream());
        } catch (IOException ex) {
            throw new BusinessException(ex.getMessage());
        }
        plantStationService.validateOperation(plantStationId);
        plantStationPointService.importCSV(file, plantStationId);
        return JsonResult.ok();
    }

    private long getFileSize(InputStream inputStream) throws IOException {
        long size = 0;
        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            size += bytesRead;
            if (size > 10 * 1024 * 1024) {
                throw new BusinessException("CSV文件最大不能超过10M");
            }
        }
        return size;
    }
}

