package com.ikas.ai.auth.model.ladp;

import lombok.Data;

/**
 * @Description: ldap用户
 * @Author: qi.yilai
 * @Date: 2024/6/26 17:42
 * @Version: 1.0.0
 **/
@Data
public class LdapUser {

    private String username;

    private String password;

    private String email;

    private String address;

    private String phone;

}
