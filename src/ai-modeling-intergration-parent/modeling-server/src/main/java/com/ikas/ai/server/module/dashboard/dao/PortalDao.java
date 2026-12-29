package com.ikas.ai.server.module.dashboard.dao;

import com.ikas.ai.server.module.dashboard.model.*;
import com.ikas.ai.server.module.resource.model.vo.ResourceUseRespVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PortalDao {

    Long modelTotal(Long tenantId);

    List<ModelTelplateChild> modelTelplate(Long tenantId);

    List<AlgorithmModelChild> modelAlgorithm(Long tenantId);

    List<ResultSourceVO> resultSource(Long tenantId);

    List<DataAccessChildVO> dataAccess(Long tenantId);

    @Select("select count(1) as num from t_data_source where type = #{type} and tenant_id = #{tenantId}")
    Long countByType(@Param("type") String type, @Param("tenantId") Long tenantId);

    List<ModelComponentChildVO> modelingComponent(Long tenantId);

    long countDataSet(Long tenantId);

    List<InvocationTrendVO> invocationTrend(@Param("queryTag") String queryTag,@Param("tenantId") Long tenantId);

    List<InvocationTopVO> invocationTop10(@Param("queryTag") String queryTag,@Param("tenantId") Long tenantId);

    List<ResourceUseRespVO> listProjectInfo(Long tenantId);

    List<ResourceUseRespVO> listTenantProjectInfo();

    Long countTemplate(Long tenantId);

    Long countAlgorithmModel(Long tenantId);

    Long countSysComp(Long tenantId);

    Long countCustomComp(Long tenantId);

    Long countApiNum(Long tenantId);

    Long countFileNum(Long tenantId);

    Long countDatabaseNum(Long tenantId);

    Long countDataSetNum(Long tenantId);

    Long countStreamNum(Long tenantId);

    Long countTableNum(Long tenantId);

}
