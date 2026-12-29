package com.ikas.ai.resourcecenter.module.authorization.model.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author wu.yunfeng
 */
@Data
@ApiModel(value = "授权明细范围VO")
public class AuthDetailScopeVO implements Serializable {

    @ApiModelProperty("组织结构： org, 角色: role, 分组：group")
    private String type;

    @ApiModelProperty("授权主表id")
    private Long authorizationId;

    @ApiModelProperty("组织id")
    private Long orgId;

    @ApiModelProperty("组织名称")
    private Long orgName;

    @ApiModelProperty("角色id")
    private Long roleId;

    @ApiModelProperty("角色名称")
    private Long roleName;

    @ApiModelProperty("组id")
    private Long groupId;

    @ApiModelProperty("组名称")
    private String groupName;

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("用户名称")
    private String realName;

    @ApiModelProperty("租户id")
    private Long tenantId;

}
