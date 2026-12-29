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
public class AuthorizationReqDTO implements Serializable {
    //org: 组织结构， role:角色， group:组
    @NotBlank(message = "类型[org: 组织结构， role:角色， group:组, public: 公共]必填")
    private String type;
    //角色id
    private List<Long> roleIds;
    //组id
    private List<Long> groupIds;
    //用户id
    private List<Long> userIds;

}
