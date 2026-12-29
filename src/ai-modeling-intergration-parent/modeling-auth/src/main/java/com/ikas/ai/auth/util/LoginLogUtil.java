package com.ikas.ai.auth.util;


import com.ikas.ai.auth.model.LoginLog;
import com.ikas.ai.auth.service.LoginLogService;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.utils.IpUtils;
import com.ikas.ai.common.utils.ServletUtils;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.task.Task;
import com.ikas.ai.task.TaskHelper;
import com.ikas.ai.utils.AppContextUtil;
import eu.bitwalker.useragentutils.UserAgent;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

/**
 * @version V1.0
 * @title:
 * @description: 登陆日志保存工具 * @date: 2018/9/28 11:40
 */
public class LoginLogUtil {

    /**
     * 登录成功
     */
    private static final String LOGIN_SUCCESS = "1";
    /**
     * 注销
     */
    private static final String LOGOUT = "0";
    /**
     * 登录失败
     */
    private static final String LOGIN_FAIL = "-1";
    /**
     * 注册
     */
    private static final String REGISTER = "-2";

    /**
     * 记录登陆成功日志
     *
     * @param username 用户名
     * @param message  消息
     */
    public static void recordSuccessLoginLog(String username, String message) {
        recordLoginLog(null, username, LoginLogUtil.LOGIN_SUCCESS, message, "");
    }

    /**
     * 记录登陆成功日志
     *
     * @param tenantId
     * @param username
     * @param message
     */
    public static void recordSuccessLoginLog(String tenantId, String username, String message) {
        recordLoginLog(tenantId, username, LoginLogUtil.LOGIN_SUCCESS, message, "");
    }

    /**
     * 记录登陆日志
     *
     * @param username 用户名
     * @param message  消息
     */
    public static void recordFailLoginLog(String tenantId, String username, String message, String param) {
        recordLoginLog(tenantId, username, LoginLogUtil.LOGIN_FAIL, message, param);
    }

    /**
     * 记录退出日志
     * @param username 用户名
     * @param message  消息
     */
    public static void recordLogoutLoginLog(String username, String message) {
        recordLoginLog(null, username, LoginLogUtil.LOGOUT, message,"");
    }
    /**
     * 记录注册日志
     * @param username 用户名
     * @param message  消息
     */
    public static void recordRgisterLog(String username, String message) {
        recordLoginLog(null, username, LoginLogUtil.REGISTER, message, "");
    }

    /**
     * 记录登陆日志
     * @param username 用户名
     * @param status   状态
     * @param message  消息
     */
    private static void recordLoginLog(String tenantId, String username, String status, String message, String param) {
        HttpServletRequest request = ServletUtils.getRequest();
        final UserAgent userAgent = UserAgent.parseUserAgentString(request.getHeader("User-Agent"));
        final String ip = IpUtils.getIpAddr(request);
        if(StringUtil.isBlank(tenantId)) {
            tenantId = request.getHeader(GlobalConstants.LOGIN_USER_TENANT_ID);
        }
        //创建异步任务
        final String finalTenantId = tenantId;
        Task task = () ->{
            // 获取客户端操作系统
            String os = userAgent.getOperatingSystem().getName();
            // 获取客户端浏览器
            String browser = userAgent.getBrowser().getName();
            // 封装对象
            LoginLog loginLog = new LoginLog();
            loginLog.setLoginName(username);
            loginLog.setLoginIp(ip);
            loginLog.setTenantId(finalTenantId != null ? Long.valueOf(finalTenantId) : null);
            loginLog.setLoginLocation(IpUtils.getIpAddr(request));
            loginLog.setBrowser(browser);
            loginLog.setOs(os);
            loginLog.setMsg(message);
            loginLog.setStatus(status);
            loginLog.setParam(param);
            loginLog.setLoginTime(new Date());
            AppContextUtil.getBean(LoginLogService.class).save(loginLog);
        };
        // 运行任务
        AppContextUtil.getBean(TaskHelper.class).doTask(task);
    }
}
