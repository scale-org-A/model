package com.ikas.ai.server.module.model.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 租户资源表(SysTenantResource)表实体类
 *
 * @author makejava
 * @since 2023-06-26 17:49:19
 */
@Data
@Builder
@Accessors(chain = true)
@TableName(value = "t_sys_tenant_resource")
public class SysTenantResource extends Model<SysTenantResource> {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    //租户id
    @TableField(value = "tenant_id")
    private Long tenantId;

    //资源配置类型， self: 租户本身，app: 应用程序
    @TableField(value = "config_type")
    private String configType;

    //json配置信息
    @TableField(value = "config_json")
    private String configJson;

    //配置类型
    @TableField(value = "type")
    private String type;


    //创建人
    @TableField(value = "create_by")
    private String createBy;

    //创建时间
    @TableField(value = "create_time")
    private Date createTime;


}

