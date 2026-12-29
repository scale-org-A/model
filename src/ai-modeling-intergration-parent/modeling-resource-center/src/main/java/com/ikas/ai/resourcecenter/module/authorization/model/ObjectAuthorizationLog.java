package com.ikas.ai.resourcecenter.module.authorization.model;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 授权记录日志表(ObjectAuthorizationLog)表实体类
 * @author makejava
 * @since 2023-09-07 11:28:11
 */
@Data
@TableName(value = "t_object_authorization_log")
public class ObjectAuthorizationLog extends Model<ObjectAuthorizationLog> {
    //主键
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    //授权主体类型
    private String type;
    //授权主体id
    @TableField(value = "authorization_id")
    private Long authorizationId;
    @TableField(value = "database_name")
    private String databaseName;
    @TableField(value = "table_name")
    private String tableName;
    //授权范围
    @TableField(value = "auth_range")
    private String authRange;
    //授权时间
    @TableField(value = "auth_time")
    private Date authTime;
    //租户id
    @TableField(value = "tenant_id")
    private Long tenantId;

}

