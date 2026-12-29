package com.ikas.ai.resourcecenter.module.mete.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.resourcecenter.module.mete.model.PlantStationUnit;
import com.ikas.ai.resourcecenter.module.mete.model.dto.PlantStationUnitDTO;

import java.util.List;

/**
 * 厂站机组表(PlantStationUnit)表服务接口
 *
 * @author makejava
 * @since 2024-06-06 14:18:43
 */
public interface PlantStationUnitService extends IService<PlantStationUnit> {

    List<PlantStationUnit> selectAll(PlantStationUnit plantStationUnit);

    void deleteByIds(Long plantStationId, List<Long> idList);

    void insertOrUpdate(PlantStationUnitDTO plantStationUnitDTO);

    List<PlantStationUnit> selectUnitListByPlantStationId(Long plantStationId);

    PlantStationUnit selectOneByName(Long plantStationId, String plantUnitName);

    List<PlantStationUnit> selectPlantStationUnitIdList(Long plantStationId);
}

