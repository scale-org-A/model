package com.ikas.ai.server.module.resource.dao;

import com.ikas.ai.server.module.model.model.dto.ModelAppResourceDTO;
import com.ikas.ai.server.module.resource.model.ResourceUseQuery;
import com.ikas.ai.server.module.resource.model.vo.ResourceUseRespVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ResourceAnalysisDao {

    List<ResourceUseRespVO> selectTenantResource(ResourceUseQuery resourceUseQuery);

    List<ResourceUseRespVO> usePageQuery(ResourceUseQuery resourceUseQuery);

    List<ResourceUseRespVO> publishPageQuery(ResourceUseQuery resourceUseQuery);

    List<ResourceUseRespVO> unPublishPageQuery(ResourceUseQuery resourceUseQuery);

    List<ModelAppResourceDTO> selectAll(Long tenantId);

}
