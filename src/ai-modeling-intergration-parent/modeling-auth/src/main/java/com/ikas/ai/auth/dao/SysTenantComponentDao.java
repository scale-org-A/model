package com.ikas.ai.auth.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.auth.model.SourceComponent;
import com.ikas.ai.auth.model.SysTenantComponent;
import com.ikas.ai.common.model.dto.TemplateNodeDto;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysTenantComponentDao extends BaseMapper<SysTenantComponent> {
    List<SourceComponent> componentList();

    List<TemplateNodeDto> selectComponentListByTenant(Long tenantId);

    List<TemplateNodeDto> selectComponentListByRole(@Param("roleId") Long roleId);

    @Delete("delete from t_sys_tenant_component where tenant_id = #{tenantId}")
    void deleteByTenantId(Long tenantId);
}
