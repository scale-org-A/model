package com.ikas.ai.resourcecenter.module.mete.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.resourcecenter.module.mete.model.PlantStationPoint;
import com.ikas.ai.resourcecenter.module.mete.model.vo.PlantStationPointVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 通用点名表(PlantStationPoint)表数据库访问层
 *
 * @author makejava
 * @since 2024-06-06 14:18:43
 */
@Mapper
public interface PlantStationPointDao extends BaseMapper<PlantStationPoint> {

    List<PlantStationPointVO> selectActiveUnitListByPlantStationId(@Param("plantStationId") Long plantStationId,
                                                                   @Param("name") String name);

    void saveOrUpdateBatch(@Param("pointList") List<PlantStationPoint> pointList);
}

