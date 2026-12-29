package com.ikas.ai.resourcecenter.module.authorization.model;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;

/**
 * 授权明细表(AuthorizationDetail)表实体类
 *
 * @author makejava
 * @since 2023-07-07 15:43:51
 */
@Data
@SuperBuilder
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "t_object_authorization_detail")
public class AuthorizationDetail implements Serializable {
    //主键
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    //授权类型
    @TableField(value = "type")
    private String type;
    //授权主表id
    @TableField(value = "authorization_id")
    private Long authorizationId;
    //组织id
    @TableField(value = "org_id")
    private Long orgId;
    //角色id
    @TableField(value = "role_id")
    private Long roleId;
    //组id
    @TableField(value = "group_id")
    private Long groupId;
    //用户id
    @TableField(value = "user_id")
    private Long userId;
    //租户id
    @TableField(value = "tenant_id")
    private Long tenantId;

}

