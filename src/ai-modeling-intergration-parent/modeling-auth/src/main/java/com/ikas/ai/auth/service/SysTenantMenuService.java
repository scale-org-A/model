package com.ikas.ai.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.auth.model.SysTenantMenu;
import com.ikas.ai.auth.model.dto.SysTenantMenuAuthDTO;

/**
 * 租户菜单表(SysTenantMenu)表服务接口
 *
 * @author makejava
 * @since 2023-06-26 17:49:19
 */
public interface SysTenantMenuService extends IService<SysTenantMenu> {

    void menuAuth(SysTenantMenuAuthDTO sysTenantMenuAuthDTO);
}

