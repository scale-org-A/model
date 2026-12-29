package com.ikas.ai.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.auth.model.SysTenantResource;
import com.ikas.ai.auth.model.dto.SysTenantResourceDTO;
import com.ikas.ai.common.model.vo.SysTenantResourceConfigVO;

import java.util.List;

/**
 * 租户资源表(SysTenantResource)表服务接口
 *
 * @author makejava
 * @since 2023-06-26 17:49:19
 */
public interface SysTenantResourceService extends IService<SysTenantResource> {

    void validateParams(SysTenantResourceDTO sysTenantResourceDTO);

    void resourceSetting(SysTenantResourceDTO sysTenantResourceDTO);

    List<SysTenantResourceConfigVO> listConfig(Long tenantId, String configType);

    void addTenantResource(Long tenantId);

    void updateTenantResource(SysTenantResourceDTO sysTenantResourceDTO);

}

