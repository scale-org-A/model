package com.ikas.ai.common.satoken.utils;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.context.model.SaStorage;
import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.SaLoginModel;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.constant.TokenConstants;
import com.ikas.ai.common.constant.UserConstants;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.redis.utils.JedisUtil;
import com.ikas.ai.common.satoken.enums.DeviceType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * 登录鉴权助手
 * <p>
 * user_type 为 用户类型 同一个用户表 可以有多种用户类型 例如 pc,app
 * deivce 为 设备类型 同一个用户类型 可以有 多种设备类型 例如 web,ios
 * 可以组成 用户类型与设备类型多对多的 权限灵活控制
 * <p>
 * 多用户体系 针对 多种用户类型 但权限控制不一致
 * 可以组成 多用户类型表与多设备类型 分别控制权限
 * @author dbh
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class LoginHelper {

    public static final String LOGIN_USER_KEY = GlobalConstants.LOGIN_USER_KEY;
    public static final String USER_TENANT_ID = GlobalConstants.LOGIN_USER_TENANT_ID;
    public static final String USER_ID_KEY = GlobalConstants.USER_ID_KEY;
    public static final String USER_NAME_KEY = GlobalConstants.USER_NAME_KEY;

    /**
     * 登录系统
     *
     * @param loginUser 登录用户信息
     */
    public static void login(SysUser loginUser) {
        loginByDevice(loginUser, null, null);
    }

    /**
     * 登录系统 基于 设备类型
     * 针对相同用户体系不同设备
     * @param timeOut 单位秒
     * @param deviceType 设备类型
     * @param loginUser 登录用户信息
     */
    public static void loginByDevice(SysUser loginUser, DeviceType deviceType, Long timeOut) {
        SaStorage storage = SaHolder.getStorage();
        storage.set(USER_ID_KEY, loginUser.getId());
        SaLoginModel model = new SaLoginModel();
        if (ObjectUtil.isNotNull(deviceType)) {
            model.setDevice(deviceType.getDevice());
        }
        if (ObjectUtil.isNotNull(timeOut)) {
            model.setTimeout(timeOut);
        }
        //密码清空
        loginUser.setPassword(null);
        StpUtil.login(loginUser.getId(), model.setExtra(USER_ID_KEY, loginUser.getId()));
        SaSession tokenSession = StpUtil.getTokenSession();
        tokenSession.set(LOGIN_USER_KEY, loginUser);
        tokenSession.set(USER_NAME_KEY, loginUser.getUserName());
        tokenSession.set(USER_TENANT_ID, loginUser.getTenantId());
    }

    /**
     * 获取用户(多级缓存)
     */
    public static SysUser getLoginUser() {
        Object obj = StpUtil.getTokenSession().get(LOGIN_USER_KEY);
        if (obj == null) {
            throw new RuntimeException("token过期，请重新登录");
        }
        SysUser loginUser = (SysUser)obj;
        return loginUser;
    }

    /**
     * 获取用户基于token
     */
    public static SysUser getLoginUser(String token) {
        Object loginId = StpUtil.getLoginId();
        if (loginId == null) {
            throw new RuntimeException("用户未登录");
        }
        // 获取当前登录用户信息
        SaSession saSession = StpUtil.getTokenSessionByToken(token);
        Object obj = saSession.get(GlobalConstants.LOGIN_USER_KEY);
        if (obj == null) {
            throw new RuntimeException("获取用户信息失败");
        }
        SysUser sysUser = (SysUser) obj;
        return sysUser;
    }

    /**
     * 获取用户id
     */
    public static Long getUserId() {
        Long userId;
        try {
            userId = SaHolder.getStorage().getLong(USER_ID_KEY);
            if (ObjectUtil.isNull(userId) || userId == 0L) {
                Object userIdKey = StpUtil.getExtra(USER_ID_KEY);
                if(userIdKey != null){
                    userId = Long.valueOf(Convert.toStr(userIdKey));
                    SaHolder.getStorage().set(USER_ID_KEY, userId);
                }
            }
        } catch (Exception e) {
            return null;
        }
        return userId;
    }

    /**
     * 获取用户账户
     */
    public static String getUsername() {
        return StpUtil.getTokenSession().getString(USER_NAME_KEY);
    }

    /**
     * 获取用户租户id
     * @return
     */
    public static Long getTenantId(){
        long tenantId = StpUtil.getTokenSession().getLong(USER_TENANT_ID);
        return tenantId;
    }


    /**
     * 是否为管理员
     * @param userName 用户账号
     * @return 结果
     */
    public static boolean isAdmin(String userName) {
        SysUser loginUser = getLoginUser();
        List<String> roleList = loginUser.getRoleList();
        return TokenConstants.ADMIN.equals(userName) || (CollUtil.isNotEmpty(roleList) && roleList.contains(UserConstants.SYS_SUPER_ROLE_KEY));
    }

    /**
     * 是否为管理员
     * @return
     */
    public static boolean isAdmin() {
        return isAdmin(getUsername());
    }

    /**
     * 判断当前用户是否是租户管理员
     * @return
     */
    public static boolean isTenantAdmin(){
        SysUser loginUser = getLoginUser();
        boolean result = GlobalConstants.STATUS_1.equals(loginUser.getIsTenantAdmin());
        return result;
    }
}
