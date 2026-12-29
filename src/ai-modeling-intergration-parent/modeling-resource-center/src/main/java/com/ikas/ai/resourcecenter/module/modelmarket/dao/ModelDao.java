package com.ikas.ai.resourcecenter.module.modelmarket.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.resourcecenter.module.modelmarket.model.Model;
import com.ikas.ai.resourcecenter.module.modelmarket.model.dto.AuthorizeModelDTO;
import com.ikas.ai.resourcecenter.module.modelmarket.model.dto.ModelAuthorizeRangeDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ModelDao extends BaseMapper<Model> {

    List<Model> selectAuthList(@Param("authorizeModelDTOList") List<AuthorizeModelDTO> authorizeModelDTOList,
                           @Param("tenantId") Long tenantId,
                           @Param("userName")String userName);

    List<Model> selectUserDefineList(@Param("tenantId") Long tenantId,
                               @Param("userName")String userName);

    List<ModelAuthorizeRangeDTO> getByOrgIdList(@Param("orgIdList") List<Long> orgIdList);
    List<ModelAuthorizeRangeDTO> getByGroupIdList(@Param("groupIdList") List<Long> groupIdList);
    List<ModelAuthorizeRangeDTO> getByUserIdList(@Param("userIdList") List<Long> userIdList);
    List<ModelAuthorizeRangeDTO> getByRoleIdList(@Param("roleIdList") List<Long> roleIdList);
}
