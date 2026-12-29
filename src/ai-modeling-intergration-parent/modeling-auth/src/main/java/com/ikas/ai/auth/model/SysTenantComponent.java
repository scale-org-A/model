package com.ikas.ai.auth.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author: wang.qining
 * @date: 2024/8/9 14:29
 */
@Data
@Builder
@Accessors(chain = true)
@TableName(value = "t_sys_tenant_component")
public class SysTenantComponent extends Model<SysTenantComponent> {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    //租户id
    @TableField(value = "tenant_id")
    private Long tenantId;
    //组件名
    @TableField(value = "component_name")
    private String componentName;
}
