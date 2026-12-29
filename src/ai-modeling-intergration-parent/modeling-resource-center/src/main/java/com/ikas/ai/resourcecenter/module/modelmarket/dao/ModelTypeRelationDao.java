package com.ikas.ai.resourcecenter.module.modelmarket.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.resourcecenter.module.modelmarket.model.ModelTypeRelation;
import com.ikas.ai.resourcecenter.module.modelmarket.model.dto.AuthorizeModelDTO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 模型和模型类型关系表 Mapper 接口
 * </p>
 *
 * @author chenjunhong
 * @since 2023-07-11
 */
public interface ModelTypeRelationDao extends BaseMapper<ModelTypeRelation> {

    List<AuthorizeModelDTO> getAuthorizeModelInfo(@Param("user") SysUser loginUser,
                                                  @Param("userWorkGroupIds") List<Long> userWorkGroupIds);

    List<AuthorizeModelDTO> getAuthorizeModelInfoByTenantId(@Param("user") SysUser user);

    List<ModelTypeRelation> getList(@Param("tenantId")Long tenantId,
                              @Param("userName")String userName,
                              @Param("modelTypeIdList")List<Long> modelTypeIdList);

    void insertOrUpdate(List<ModelTypeRelation> list);

}
