package com.ikas.ai.auth.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.auth.model.SysTenantMenu;
import com.ikas.ai.common.model.SysPermission;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 租户菜单表(SysTenantMenu)表数据库访问层
 *
 * @author makejava
 * @since 2023-06-26 17:49:18
 */
@Mapper
public interface SysTenantMenuDao extends BaseMapper<SysTenantMenu> {

    List<SysTenantMenu> selectListByTenantId(Long tenantId);

    List<SysPermission> selectButtonList(Long menuId);

    @Delete("delete from t_sys_tenant_menu where tenant_id = #{tenantId}")
    void deleteByTenantId(Long tenantId);
}

