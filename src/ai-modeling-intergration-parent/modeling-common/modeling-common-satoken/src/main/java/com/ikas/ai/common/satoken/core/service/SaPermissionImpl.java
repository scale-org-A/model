package com.ikas.ai.common.satoken.core.service;

import cn.dev33.satoken.stp.StpInterface;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * sa-token 权限管理实现类
 * @author dbh
 */
public class SaPermissionImpl implements StpInterface {



    /**
     * 获取菜单权限列表
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        SysUser loginUser = LoginHelper.getLoginUser();
        List<String> permissionList = loginUser.getPermissionList();
        return permissionList;
    }

    /**
     * 获取角色权限列表
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        SysUser loginUser = LoginHelper.getLoginUser();
        List<String> roles = loginUser.getRoleList();
        return roles;
    }
}
