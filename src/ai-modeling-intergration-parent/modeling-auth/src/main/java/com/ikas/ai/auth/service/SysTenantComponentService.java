package com.ikas.ai.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.auth.model.SourceComponent;
import com.ikas.ai.auth.model.SysTenantComponent;
import com.ikas.ai.auth.model.dto.SysTenantComponentDTO;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.model.base.PageQuery;
import com.ikas.ai.common.model.dto.TemplateNodeDto;

import java.util.List;

/**
 * @author: wang.qining
 * @date: 2024/8/9 14:28
 */
public interface SysTenantComponentService extends IService<SysTenantComponent> {
    void componentAuth(SysTenantComponentDTO sysTenantComponentDTO);

    List<SourceComponent> componentList(PageQuery query);

    List<TemplateNodeDto> selectComponentByTenant(Long roleId, Long tenantId);

    void setComponent(Long tenantId, Long roleId, List<String> componentList);

    List<TemplateNodeDto> getUserComponents(SysUser sysUser);
}
