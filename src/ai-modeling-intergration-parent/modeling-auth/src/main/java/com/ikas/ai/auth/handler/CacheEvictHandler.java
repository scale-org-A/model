package com.ikas.ai.auth.handler;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import com.ikas.ai.auth.dao.SysPermissionDao;
import com.ikas.ai.auth.dao.SysRoleDao;
import com.ikas.ai.common.model.SysPermission;
import com.ikas.ai.common.model.SysRole;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.redis.utils.JedisUtil;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.CollectionUtil;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class CacheEvictHandler {

    @Resource
    private SysRoleDao sysRoleDAO;
    @Resource
    private SysPermissionDao sysPermissionDAO;

    /**
     * 更新redis缓存信息
     * @param userNames
     */
    public void clearCacheByUserName(List<String> userNames){
        if(CollUtil.isEmpty(userNames)){
            return;
        }
        //刷新用户会话信息
        SysUser sysUser = LoginHelper.getLoginUser();
        //更新角色信息
        List<SysRole> sysRoleList = sysRoleDAO.getRoleListById(sysUser.getTenantId(), sysUser.getId());
        if(CollUtil.isNotEmpty(sysRoleList)){
            List<Long> roleList = sysRoleList.stream().map(SysRole::getId).collect(Collectors.toList());
            if(!CollectionUtil.isEmpty(roleList)) {
                List<String> roleIds = roleList.stream().map(id -> String.valueOf(id)).collect(Collectors.toList());
                sysUser.setRoleIds(roleIds);
            }
            //更新菜单权限信息
            List<SysPermission> permissionByRole = sysPermissionDAO.findPermissionByRole(roleList, sysUser.getTenantId());
            List<String> menuList = permissionByRole.stream().filter(Objects::nonNull).map(SysPermission::getPermissions).collect(Collectors.toList());
            sysUser.setPermissionList(menuList);
        } else {
            sysUser.setRoleIds(null);
            sysUser.setPermissionList(null);
        }
        StpUtil.getTokenSession().set(GlobalConstants.LOGIN_USER_KEY, sysUser);
    }

}
