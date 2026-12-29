package com.ikas.ai.resourcecenter.module.mete.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.resourcecenter.module.mete.model.PlantStation;
import com.ikas.ai.resourcecenter.module.mete.model.vo.PlantStationVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PlantStationDao extends BaseMapper<PlantStation> {

    List<PlantStationVO> pageQuery(@Param("userName") String userName, @Param("tenantId") Long tenantId, @Param("name") String name);

}
