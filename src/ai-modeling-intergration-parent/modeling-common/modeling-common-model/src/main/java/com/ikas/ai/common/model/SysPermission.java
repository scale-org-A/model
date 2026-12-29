package com.ikas.ai.common.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

@Data
@SuperBuilder
@Accessors(chain = true)
@TableName("t_sys_menu")
@AllArgsConstructor
@NoArgsConstructor
public class SysPermission extends BaseEntity<Long,SysPermission> {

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
     * 父菜单名称
     */
    @TableField(exist = false)
    private String pName;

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
    @TableField(exist = false)
    private Boolean open;

    @TableField(exist = false)
    private List<SysPermission> childrenList = new ArrayList<>();

    @Override
    public String toString() {
        return "Permission{" +
                "id=" + id +
                ", code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", permissions='" + permissions + '\'' +
                ", menuLevel=" + menuLevel +
                ", pid=" + pid +
                ", pName='" + pName + '\'' +
                ", icon='" + icon + '\'' +
                ", orderby=" + orderby +
                ", url='" + url + '\'' +
                ", type=" + type +
                ", open=" + open +
                ", childrenList=" + childrenList +
                '}';
    }


}