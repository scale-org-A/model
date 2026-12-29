package com.ikas.ai.auth.model.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class SysTenantSubmitAllReqDTO implements Serializable {

    private Long id;

    @NotNull(message = "租户基本信息必填")
    private SysTenantReqDTO sysTenant;
    @NotNull(message = "租户资源信息必填")
    private SysTenantResourceDTO sysTenantResourceDTO;
    @NotNull(message = "租户菜单信息必填")
    private SysTenantMenuAuthDTO sysTenantMenuAuthDTO;
    private SysTenantComponentDTO sysTenantComponentDTO;
}
