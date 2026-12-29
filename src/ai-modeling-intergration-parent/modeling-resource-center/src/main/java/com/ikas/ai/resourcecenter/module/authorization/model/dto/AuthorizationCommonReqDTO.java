package com.ikas.ai.resourcecenter.module.authorization.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

@Data
@Builder
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class AuthorizationCommonReqDTO implements Serializable {
    //org: 组织结构， role:角色， group:组
    @NotBlank(message = "类型[org: 组织结构， role:角色， group:组]必填")
    private String type;
    //组织id
    private Long orgId;
    //角色id
    private Long roleId;
    //组id
    private Long groupId;
    //用户id
    private Long userId;

}
