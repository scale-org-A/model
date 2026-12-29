package com.ikas.ai.resourcecenter.module.modelmarket.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.resourcecenter.module.modelmarket.model.ModelMarket;
import com.ikas.ai.resourcecenter.module.modelmarket.model.dto.AuthorizeModelDTO;
import com.ikas.ai.resourcecenter.module.modelmarket.model.dto.ModelAuthorizeRangeDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author: xu.yi
 * @create time: 2023/8/9
 * @Description: TODO
 */
@Mapper
public interface ModelMarketDao extends BaseMapper<ModelMarket> {
    List<ModelMarket> selectAuthList(@Param("authorizeModelDTOList") List<AuthorizeModelDTO> authorizeModelDTOList,
                               @Param("tenantId") Long tenantId,
                               @Param("userName")String userName);

    List<ModelMarket> selectUserDefineList(@Param("tenantId") Long tenantId,
                                     @Param("userName")String userName);

    List<ModelAuthorizeRangeDTO> getByOrgIdList(@Param("orgIdList") List<Long> orgIdList);
    List<ModelAuthorizeRangeDTO> getByGroupIdList(@Param("groupIdList") List<Long> groupIdList);
    List<ModelAuthorizeRangeDTO> getByUserIdList(@Param("userIdList") List<Long> userIdList);
    List<ModelAuthorizeRangeDTO> getByRoleIdList(@Param("roleIdList") List<Long> roleIdList);
}
