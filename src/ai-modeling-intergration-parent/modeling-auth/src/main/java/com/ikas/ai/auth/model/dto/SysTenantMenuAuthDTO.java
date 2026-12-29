package com.ikas.ai.auth.model.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class SysTenantMenuAuthDTO implements Serializable {
    //租户
    @NotNull(message = "租户必填")
    private Long tenantId;
    //所选菜单列表
    @NotEmpty(message = "所选菜单不能为空")
    private List<Long> selectList;

}
