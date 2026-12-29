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
 * 租户菜单表(SysTenantMenu)表实体类
 *
 * @author makejava
 * @since 2023-06-26 17:49:19
 */
@Data
@Builder
@Accessors(chain = true)
@TableName(value = "t_sys_tenant_menu")
public class SysTenantMenu extends Model<SysTenantMenu> {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    //租户id
    @TableField(value = "tenant_id")
    private Long tenantId;
    //菜单id
    @TableField(value = "menu_id")
    private Long menuId;


}

