package com.ikas.ai.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.ikas.ai.auth.model.SysTenant;
import com.ikas.ai.auth.service.SysTenantService;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.constant.TokenConstants;
import com.ikas.ai.auth.properties.UserPasswordProperties;
import com.ikas.ai.auth.service.LoginService;
import com.ikas.ai.auth.service.SysUserService;
import com.ikas.ai.auth.util.LoginLogUtil;
import com.ikas.ai.common.constant.CacheConstants;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.redis.utils.JedisUtil;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.common.satoken.enums.DeviceType;
import com.ikas.ai.common.satoken.enums.LoginType;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.PasswordUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.utils.MessageUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.function.Supplier;

@Service
public class LoginServiceImpl implements LoginService {

    @Resource
    private UserPasswordProperties userPasswordProperties;
    @Resource
    private SysUserService sysUserService;
    @Resource
    private SysTenantService sysTenantService;

    /**
     * 电脑端登录
     * @param userName
     * @param pwd
     * @param remPwd
     * @return
     */
    @Override
    public String login(Long tenantId, String userName, String pwd, Boolean remPwd) {
        SysUser sysUser = sysUserService.getLoginUser(userName,tenantId);
        if(sysUser == null){
            SysTenant sysTenant = sysTenantService.getById(tenantId);
            if(tenantId.longValue() != TokenConstants.USER_TENANT_ID_VALUE || !tenantId.equals(TokenConstants.USER_TENANT_ID_VALUE)) {
                Assert.notNull(sysTenant, "租户[ID=" + tenantId + "]不存在");
                throw new BusinessException("租户[" + sysTenant.getName() + "]不存在" + userName + "用户");
            }
        }
        Integer status = sysUser.getStatus();
        Assert.state(status !=null,"对不起，您的账号：" + userName + "异常,请联系管理员");
        Assert.state(status.intValue() != 2,"对不起，您的账号：" + userName + " 已被删除,请联系管理员");
        //账号锁定
        Assert.state(status.intValue() != 0,"对不起，您的账号：" + userName + " 已被锁定,请联系管理员");
        //检查租户状态
        checkTenantStatus(tenantId);
        //登录校验
        String encrypt = PasswordUtil.encrypt(tenantId + "_" + userName, pwd, sysUser.getSalt());
        checkLogin(userName, () -> !encrypt.equals(sysUser.getPassword()));
        if (remPwd!=null && remPwd) {
            //点击记住密码，则7天免登陆
            LoginHelper.loginByDevice(sysUser, DeviceType.PC, 7*24*60*60L);
        } else {
            //默认是30分钟后token失效LocalFileServiceImpl
            LoginHelper.loginByDevice(sysUser, DeviceType.PC, 30*60L);
        }
        sysUserService.updateUserLoginTimeById(sysUser.getId());
        //记录日志
        LoginLogUtil.recordSuccessLoginLog(tenantId.toString(), userName, "登录成功");
        return StpUtil.getTokenValue();
    }

    /**
     * 检查租户状态
     */
    private void checkTenantStatus(Long tenantId){
        if(TokenConstants.USER_TENANT_ID_VALUE.equals(tenantId)){
            return;
        }
        SysTenant sysTenant = sysTenantService.getById(tenantId);
        Assert.notNull(sysTenant,"当前租户数据不存在");
        Date expireTime = sysTenant.getExpireTime();
        Assert.state(GlobalConstants.STATUS_0 != sysTenant.getStatus(), "当前租户未初始化");
        Assert.state(GlobalConstants.STATUS_2 != sysTenant.getStatus(), "当前租户已禁用");
        Assert.state(GlobalConstants.STATUS_3 != sysTenant.getStatus(), "当前租户未初始化成功");
        Assert.state(GlobalConstants.STATUS_99 != sysTenant.getStatus(), "当前租户已销毁");
        //判断是否过期
        Assert.isTrue(expireTime.getTime() > System.currentTimeMillis(),"当前租户已过期");
    }

    /**
     * 登录校验
     */
    private void checkLogin(String username, Supplier<Boolean> supplier) {
        String errorKey = CacheConstants.PWD_ERR_CNT_KEY + username;
        Integer maxRetryCount = userPasswordProperties.getMaxRetryCount();
        Integer lockTime = userPasswordProperties.getLockTime();

        // 获取用户登录错误次数(可自定义限制策略 例如: key + username + ip)
        Integer errorNumber = RedisUtil.getCacheObject(errorKey);
        long timeToLive = RedisUtil.getTimeToLive(errorKey);
        // 锁定时间内登录 则踢出
        if (ObjectUtil.isNotNull(errorNumber) && errorNumber.intValue() >= maxRetryCount.intValue()) {
            throw new BusinessException("账号被锁定，请稍后(" + ((timeToLive/1000/60) >=1 ? Math.round(timeToLive/1000/60) + "分钟" : (timeToLive/1000) + "秒") + "后)重试");
        }
        if (supplier.get()) {
            // 是否第一次
            errorNumber = ObjectUtil.isNull(errorNumber) ? 1 : errorNumber + 1;
            // 达到规定错误次数 则锁定登录
            if (errorNumber.intValue() >= maxRetryCount.intValue()) {
                RedisUtil.setCacheObject(errorKey, errorNumber, lockTime * 60);
                throw new BusinessException("账号输错次数达到上限，账号被锁定");
            } else {
                // 未达到规定错误次数 则递增
                RedisUtil.setCacheObject(errorKey, errorNumber);
                throw new BusinessException("账号或密码输入错误");
            }
        }
        // 登录成功 清空错误次数
        RedisUtil.deleteObject(errorKey);
    }
}
