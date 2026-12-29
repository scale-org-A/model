package com.ikas.ai.auth.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.auth.model.SysTenantResource;
import com.ikas.ai.auth.model.vo.SysTenantResourceVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 租户资源表(SysTenantResource)表数据库访问层
 *
 * @author makejava
 * @since 2023-06-26 17:49:19
 */
@Mapper
public interface SysTenantResourceDao extends BaseMapper<SysTenantResource> {

    List<SysTenantResourceVO> selectListByTenantId(Long tenantId);

    List<SysTenantResource> selectUseResources();

    @Delete("delete from t_sys_tenant_resource where tenant_id = #{tenantId}")
    void deleteByTenantId(Long tenantId);
}

