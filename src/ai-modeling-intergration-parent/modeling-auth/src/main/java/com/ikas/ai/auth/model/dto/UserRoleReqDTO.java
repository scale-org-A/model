package com.ikas.ai.auth.model.dto;


import lombok.Data;

import javax.validation.constraints.NotEmpty;

import java.util.List;

@Data
public class UserRoleReqDTO {

    @NotEmpty(message = "用户不能为空")
    private List<Long> userId;
    @NotEmpty(message = "角色不能为空")
    private List<Long> roleId;
    private Long tenantId;
}
