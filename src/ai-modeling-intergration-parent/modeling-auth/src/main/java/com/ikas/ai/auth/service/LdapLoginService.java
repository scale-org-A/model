package com.ikas.ai.auth.service;

/**
 * @Description: LdapLoginService ldap登录服务
 * @Author: qi.yilai
 * @Date: 2024/6/28 15:04
 * @Version: 1.0.0
 **/
public interface LdapLoginService {

    /**
     * ldap登录
     *
     * @param userName
     * @param password
     * @param uuid
     * @return
     * @throws Exception
     */
    String ldapLogin(String userName, String password, String uuid) throws Exception;
}
