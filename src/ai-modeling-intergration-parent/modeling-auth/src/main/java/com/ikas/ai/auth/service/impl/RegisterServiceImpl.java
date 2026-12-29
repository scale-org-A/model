package com.ikas.ai.auth.service.impl;

import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ikas.ai.auth.dao.SysRoleDao;
import com.ikas.ai.auth.dao.SysUserDao;
import com.ikas.ai.auth.dao.SysUserRoleDao;
import com.ikas.ai.auth.model.SysUserRole;
import com.ikas.ai.auth.service.RegisterService;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.constant.UserConstants;
import com.ikas.ai.common.model.SysRole;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.CryptoUtils;
import com.ikas.ai.common.utils.EncryptUtil;
import com.ikas.ai.common.utils.PasswordUtil;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Date;

@Slf4j
@Service
@SuppressWarnings("all")
public class RegisterServiceImpl implements RegisterService {
    //系统内置租户
    private static final Long tenantId = 100000L;
    //系统内置角色
    private static final String roleCode = "register_role";

    @Resource
    private SysUserDao sysUserDAO;
    @Resource
    private SysRoleDao sysRoleDao;
    @Resource
    private SysUserRoleDao sysUserRoleDao;


    /**
     * 校验账号唯一性
     * @param username
     */
    @Override
    public void validateUserName(String username) {
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getTenantId, tenantId);
        queryWrapper.eq(SysUser::getUserName, username);
        SysUser sysUser = sysUserDAO.selectOne(queryWrapper);
        Assert.isNull(sysUser, "账号已被使用，请更新账号");
    }

    /**
     * 用户注册
     * @param json
     */
    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public void registerUserInfo(JSONObject json) {
        String username = json.getString("userName");
        String password = json.getString("password");
        String pwdUuid = json.getString("pwd_uuid");
        String realName = json.getString("realName");
        String phone = json.getString("phone");
        String salt =  StringUtil.randomGen(8);
        String newpasswor = decodePWD(pwdUuid, tenantId, username, password, salt);
        String p1 = newpasswor.split("&")[0];
        String p2 = newpasswor.split("&")[1];
        if (p1.length() < UserConstants.PASSWORD_MIN_LENGTH
                || p1.length() > UserConstants.PASSWORD_MAX_LENGTH) {
            throw new BusinessException("密码长度必须在6到32个字符之间");
        }
        // 注册用户信息
        SysUser sysUser = SysUser.builder().build();
        sysUser.setUserName(username);
        sysUser.setPassword(p2);
        sysUser.setTenantId(tenantId);
        sysUser.setRealName(realName);
        sysUser.setPhone(phone);
        //状态正常
        sysUser.setStatus(GlobalConstants.STATUS_1);
        sysUser.setIsTenantAdmin(GlobalConstants.STATUS_0);
        sysUser.setSalt(salt);
        sysUser.setCreateBy(username);
        sysUser.setCreateTime(new Date());
        sysUser.setUpdateBy(username);
        sysUserDAO.insert(sysUser);

        LambdaQueryWrapper<SysRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysRole::getPermission, roleCode);
        queryWrapper.eq(SysRole::getTenantId, tenantId);
        SysRole sysRole = sysRoleDao.selectOne(queryWrapper);
        if(sysRole == null){
            SysRole build = SysRole.builder()
                            .type("custom")
                            .name("注册用户角色")
                            .permission(roleCode)
                            .remark("注册用户角色")
                            .tenantId(tenantId)
                            .build();
            sysRoleDao.insert(build);
        }
        SysUserRole sysUserRole = SysUserRole.builder().build();
        sysUserRole.setTenantId(tenantId);
        sysUserRole.setUserId(sysUser.getId());
        sysUserRole.setRoleId(sysRole.getId());
        sysUserRoleDao.insert(sysUserRole);
    }

    /**
     * rsa解密
     * @param uuid
     * @param tenantId
     * @param userName
     * @param salt
     * @return
     */
    private String decodePWD(String uuid, Long tenantId,String userName, String password, String salt){
        //生成密码
        String pwd = null;
        String plainText = null;
        try {
            Assert.isTrue(RedisUtil.haskey(uuid), "公钥已失效，请刷新页面重新获取");
            String privateKey = RedisUtil.get(uuid);
            tenantId = tenantId == null ? LoginHelper.getTenantId() : tenantId;
            plainText = CryptoUtils.decryptByRSA(privateKey, password);
            pwd = PasswordUtil.encrypt(tenantId + "_" + userName, EncryptUtil.md5(plainText), salt);
        } catch (Exception e){
            log.error("密码解密失败, " + e.getMessage());
            throw new BusinessException("密码解密失败, " + e.getMessage());
        }
        return plainText + "&" +pwd;
    }
}
