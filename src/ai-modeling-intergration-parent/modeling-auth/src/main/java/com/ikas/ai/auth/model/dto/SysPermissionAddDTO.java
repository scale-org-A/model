package com.ikas.ai.auth.model.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class SysPermissionAddDTO implements Serializable {

    /**
     * 菜单编码
     */
    private String code;

    /**
     * 菜单名称
     */
    @NotBlank(message = "菜单名称必填")
    private String name;

    /**
     * 权限标志  system:user:add
     */
    private String permissions;

    /**
     * 级别
     */
    @NotNull(message = "菜单级别必填")
    @TableField(value = "menu_level")
    private Integer menuLevel;

    /**
     * 上级菜单编码
     */
    @NotBlank(message = "上级菜单必填")
    private Long pid;

    /**
     * 图标
     */
    private String icon;

    /**
     * 顺序
     */
    private Integer orderby = 0;
    /**
     * 权限路径
     */
    private String url;
    /**
     * 菜单类型 0：目录   1：菜单   2：按钮
     */
    @NotNull(message = "菜单类型必填")
    private Integer type;

    /**
     * 是否隐藏 0：是   1：否
     */
    private Integer hidden = 1;

    /**
     * 重定向路径
     */
    private String redirect;
    /**
     * 组件
     */
    private String component;

    /**
     * ztree属性
     */
    private Boolean open;

}
