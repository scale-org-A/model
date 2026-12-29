package com.ikas.ai.resourcecenter.module.authorization.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class AuthorizationDetailVO  implements Serializable {
    private Long id;
    //授权类型
    private String type;
    //授权主表id
    private Long authorizationId;
    //组织id
    private Long orgId;
    //部门名称
    private String orgName;
    //角色id
    private Long roleId;
    //角色名称
    private String roleName;
    //组id
    private Long groupId;
    //分组名称
    private String groupName;
    //用户id
    private Long userId;
    //用户名称
    private String realName;
    //租户id
    private Long tenantId;

}
