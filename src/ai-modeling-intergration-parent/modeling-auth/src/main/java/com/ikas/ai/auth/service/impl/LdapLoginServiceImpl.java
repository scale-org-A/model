package com.ikas.ai.auth.service.impl;

import com.google.common.collect.Lists;
import com.ikas.ai.auth.config.LdapProperties;
import com.ikas.ai.auth.model.ladp.LdapUser;
import com.ikas.ai.auth.service.LdapLoginService;
import com.ikas.ai.auth.service.LoginService;
import com.ikas.ai.auth.service.SysUserService;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.common.utils.CryptoUtils;
import com.ikas.ai.common.utils.EncryptUtil;
import com.ikas.ai.common.utils.PasswordUtil;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.ldap.core.AttributesMapper;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.query.LdapQuery;
import org.springframework.ldap.query.LdapQueryBuilder;
import org.springframework.ldap.query.SearchScope;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @Description: ladp登录
 * @Author: qi.yilai
 * @Date: 2024/6/26 16:56
 * @Version: 1.0.0
 **/
@Service
@Slf4j
public class LdapLoginServiceImpl implements LdapLoginService {

    @Resource
    private LdapProperties properties;

    @Resource
    private SysUserService sysUserService;

    @Resource
    private LoginService loginService;

    @Resource
    private LdapTemplate ldapTemplate;
    @Override
    public String ldapLogin(String userName, String password, String uuid) throws Exception {
        if (!properties.getEnable()) {
            throw new BusinessException("未开启LDAP服务，不支持LDAP登录");
        }
        Long tenantId = properties.getTenantId();
        // 获取明文
        String privateKey = RedisUtil.get(uuid);
        String plainPassword = CryptoUtils.decryptByRSA(privateKey, password);
        boolean auth = authenticate(userName, plainPassword);
        if (!auth) {
            throw new BusinessException(String.format("LDAP登录失败，【%s】账户不存在或密码错误", userName));
        }

        SysUser sysUser = sysUserService.getLoginUser(userName, tenantId);
        if (sysUser == null) {
            // 创建用户
            LdapUser ldapUser = getUserInfo(userName, password);
            sysUser = createSystemUser(ldapUser, uuid);
            sysUserService.saveLdapUser(sysUser);
            log.info("基于LDAP创建用户【%s】成功", userName);
        } else {
            checkPasswordUpdate(sysUser, plainPassword);
        }
        return loginService.login(tenantId, userName, EncryptUtil.md5(plainPassword), false);
    }

    /**
     * 检测LDAP密码更新
     */
    private void checkPasswordUpdate(SysUser sysUser, String plainPassword) {
        String pwd = EncryptUtil.md5(plainPassword);
        String encrypt = PasswordUtil.encrypt(sysUser.getTenantId() + "_" + sysUser.getUserName(), pwd, sysUser.getSalt());
        if (!encrypt.equals(sysUser.getPassword())) {
            sysUser.setPassword(encrypt);
            sysUserService.updateById(sysUser);
        }
    }

    /**
     * LDAP用户转换成数模用户
     */
    private SysUser createSystemUser(LdapUser ldapUser, String uuid) throws Exception {
        SysUser sysUser = SysUser.builder().build();
        sysUser.setTenantId(properties.getTenantId());
        sysUser.setUserName(ldapUser.getUsername());
        sysUser.setRealName(ldapUser.getUsername());
        sysUser.setGender(0);
        sysUser.setPhone(ldapUser.getPhone());
        sysUser.setEmail(ldapUser.getEmail());
        sysUser.setAddress(ldapUser.getAddress());
        sysUser.setStatus(GlobalConstants.STATUS_1);
        sysUser.setRoleIds(Lists.newArrayList(properties.getRoleId().toString()));
        sysUser.setPassword(ldapUser.getPassword());
        sysUser.setUuid(uuid);
        sysUser.setCreateBy(ldapUser.getUsername());
        sysUser.setUpdateBy(ldapUser.getUsername());
        return sysUser;
    }

    private boolean authenticate(String username, String password) {
        try {
            String[] filters = StringUtils.split(properties.getUserFilter(), ",");
            for (String filter : filters) {
                boolean result = ldapTemplate.authenticate("",String.format(filter, username), password);
                if (result) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            log.error("登录失败", e);
            return false;
        }
    }

    private LdapUser getUserInfo(String username, String password) {
        LdapQuery query = LdapQueryBuilder.query()
                // 查询的时候base携带了ou，base传空字符串，查询是基于 properties.getBase() + 当前base条件
                .base("")
                .searchScope(SearchScope.SUBTREE)
                .where("cn")
                .is(username);
        List<LdapUser> users = ldapTemplate.search(query, (AttributesMapper<LdapUser>) attributes -> {
            LdapUser user = new LdapUser();
            user.setUsername(attributes.get("cn").get().toString());
            user.setPassword(password);
            user.setAddress(Objects.nonNull(attributes.get("homepostaladdress")) ? attributes.get("homepostaladdress").get().toString() : "");
            user.setEmail(Objects.nonNull(attributes.get("mail")) ? attributes.get("mail").get().toString() : "");
            user.setPhone(Objects.nonNull(attributes.get("mobile")) ? attributes.get("mobile").get().toString() : "");
            return user;
        });
        if (users.isEmpty()) {
            throw new BusinessException("LDAP用户不存在");
        }
        return users.get(0);
    }
}
