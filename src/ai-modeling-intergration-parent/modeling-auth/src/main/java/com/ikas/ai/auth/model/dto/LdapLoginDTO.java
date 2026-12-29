package com.ikas.ai.auth.model.dto;

import lombok.Data;

/**
 * @Description: ldap登录数据
 * @Author: qi.yilai
 * @Date: 2024/6/28 15:11
 * @Version: 1.0.0
 **/
@Data
public class LdapLoginDTO {

    /**
     * 账号
     */
    private String userName;

    /**
     * 密码
     */
    private String pwd1;

    /**
     * 混淆密码（密码的md5）
     */
    private String pwd2;

    /**
     *  密码对应的加密公钥 key,考创建用户接口
      */
    private String publicKeyUuid;
}
