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
 * (AuthorizationTables)表实体类
 * @author makejava
 * @since 2023-07-07 15:43:52
 */
@Data
@SuperBuilder
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "t_object_authorization_db")
public class AuthorizationDB implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    @TableField(value = "type")
    private String type;
    //授权主表id
    @TableField(value = "authorization_id")
    private Long authorizationId;
    //数据库名称
    @TableField(value = "database_name")
    private String databaseName;
    //组织id
    @TableField(value = "org_id")
    private Long orgId;
    //角色id
    @TableField(value = "role_id")
    private Long roleId;
    //分组id
    @TableField(value = "group_id")
    private Long groupId;
    //用户id
    @TableField(value = "user_id")
    private Long userId;
    @TableField(value = "tenant_id")
    private Long tenantId;

}

