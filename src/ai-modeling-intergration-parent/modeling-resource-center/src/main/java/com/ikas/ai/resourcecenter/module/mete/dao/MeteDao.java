package com.ikas.ai.resourcecenter.module.mete.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.resourcecenter.module.mete.model.Mete;
import com.ikas.ai.resourcecenter.module.mete.model.dto.MetePageQueryDTO;
import com.ikas.ai.resourcecenter.module.mete.model.dto.UpdateMeteDataDTO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.MeteOptionVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.MetePageQueryVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.PlantStationVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface MeteDao extends BaseMapper<Mete> {

    List<MetePageQueryVO> pageQuery(MetePageQueryDTO metePageQueryDTO);

    void saveOrUpdateBatch(List<Mete> list);

    List<Mete> pageList(Map<String, Object> paramMap);

    List<MeteOptionVO> selectListByIds(@Param("plantStationId") Long plantStationId,@Param("plantUnitId") Long plantUnitId,@Param("plantPointId") Long plantPointId);

    void updatePlantStationUnitName(@Param("plantStationId") Long plantStationId, @Param("plantStationUnitId")Long plantStationUnitId,@Param("plantStationUnitName")String plantStationUnitName, @Param("tenantId")Long tenantId);

    void updatePlantStationPointName(@Param("plantStationId") Long plantStationId, @Param("plantStationPointId")Long plantStationPointId,@Param("plantStationPointName")String plantStationPointName, @Param("tenantId")Long tenantId);

    void updateNameNULL(@Param("plantStationId")Long plantStationId,@Param("objectId")String objectId, @Param("objectIdValue") Long objectIdValue, @Param("tenantId")Long tenantId);

}
