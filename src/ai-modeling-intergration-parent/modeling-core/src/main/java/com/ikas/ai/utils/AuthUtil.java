package com.ikas.ai.utils;

import cn.dev33.satoken.stp.StpUtil;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.model.SysUser;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/7/8 10:51
 * @version: V1.0
 */
public class AuthUtil {

    public static Long getTenantId() {
        Object tenantId = StpUtil.getTokenSession().get(GlobalConstants.LOGIN_USER_TENANT_ID);
        return Long.valueOf(String.valueOf(tenantId));
    }

    public static String getUsername() {
        SysUser sysUser = getUser();
        return sysUser.getUserName();
    }

    public static Long getUserId() {
        SysUser sysUser = getUser();
        return sysUser.getId();
    }

    public static SysUser getUser() {
        return (SysUser) StpUtil.getTokenSession().get(GlobalConstants.LOGIN_USER_KEY);
    }

}
