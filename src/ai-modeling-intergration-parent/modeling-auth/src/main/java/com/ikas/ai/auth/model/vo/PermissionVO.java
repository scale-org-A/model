package com.ikas.ai.auth.model.vo;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 生成按钮权限类
 */
@Data
public class PermissionVO {

    /**
     * 上级菜单id
     */
    @NotBlank(message = "上级菜单id必填")
    private Long menuId;

    /**
     * 父级菜单权限标志
     */
    @NotBlank(message = "请输入父级菜单权限")
    private String parentPermission;

    /**
     * 选择按钮标题
     */
    private String permissionTitles;

    /**
     * 是否新增 0：是 1：否  选否,则删除原来旧的
     */
    @NotNull(message = "请选择是否新增")
    private Integer additional;

    /**
     * 所选权限标志
     */
    @NotEmpty(message = "请选择需要生成的按钮权限")
    private List<String> permission;

    @Override
    public String toString() {
        return "PermissionVo{" +
                "menuId=" + menuId +
                ", parentPermission='" + parentPermission + '\'' +
                ", permissionTitles='" + permissionTitles + '\'' +
                ", additional=" + additional +
                ", permission=" + permission +
                '}';
    }
}
