package com.ikas.ai.auth.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.auth.model.SysRoleComponent;
import com.ikas.ai.common.model.dto.TemplateNodeDto;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysRoleComponentDao extends BaseMapper<SysRoleComponent> {
    List<TemplateNodeDto> getComponentByRoleId(@Param("roleIds") List<Long> roleIds, @Param("tenantId") Long tenantId);

    @Delete("delete from t_sys_role_component where tenant_id = #{tenantId}")
    void deleteByTenantId(Long tenantId);
}
