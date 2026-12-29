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
 * @date: 2024/8/9 17:30
 */
@Builder
@Data
@Accessors(chain = true)
@TableName(value = "t_sys_role_component")
public class SysRoleComponent extends Model<SysRoleComponent> {
    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 角色id
     */
    @TableField(value = "role_id")
    private Long roleId;
    /**
     * 组件名
     */
    @TableField(value = "component_name")
    private String componentName;
    /**
     * 租户id
     */
    @TableField(value = "tenant_id")
    private Long tenantId;
}
