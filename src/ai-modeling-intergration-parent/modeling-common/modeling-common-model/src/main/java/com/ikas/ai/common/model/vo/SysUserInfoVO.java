package com.ikas.ai.common.model.vo;

import com.ikas.ai.common.model.SysPermission;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@Accessors(chain = true)
public class SysUserInfoVO implements Serializable {

    private Long id;

    private String userName;

    private String realName;

    private Long orgId;

    private Long orgCode;

    private Long tenantId;

    private Long postId;
    /**
     * 用户状态 : 用户状态, 0禁用 1正常 2删除
     */
    private Integer status;
    /**
     头像
     */
    private String avatar;
    private String phone;
    private String email;
    /**
     * 菜单集合列表
     */
    private List<String> menuList;
    /**
     * 角色集合
     */
    private List<String> roleList;
    /**
     * 权限集合
     */
    List<SysPermission> permissionList;

}
