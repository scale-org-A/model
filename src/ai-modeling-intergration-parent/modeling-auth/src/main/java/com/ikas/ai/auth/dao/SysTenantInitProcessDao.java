package com.ikas.ai.auth.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.auth.model.SysTenantInitProcess;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

/**
 * 租户初始化过程记录表(SysTenantInitProcess)表数据库访问层
 *
 * @author makejava
 * @since 2023-06-26 17:49:18
 */
@Mapper
public interface SysTenantInitProcessDao extends BaseMapper<SysTenantInitProcess> {

    @Delete("delete from t_sys_tenant_init_process where tenant_id = #{tenantId}")
    void deleteByTenantId(Long tenantId);
}

