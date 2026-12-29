package com.ikas.ai.auth.model.vo;


import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;

import java.util.List;

@Data
public class RoleAuthVO {

    @NotBlank(message = "角色id不能为空")
    private Long roleId;

    @NotEmpty(message = "权限列表不能为空")
    private List<Long> menuIdList;

    private Long tenantId;
}
