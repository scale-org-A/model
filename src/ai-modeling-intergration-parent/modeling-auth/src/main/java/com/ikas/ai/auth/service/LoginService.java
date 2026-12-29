package com.ikas.ai.auth.service;

public interface LoginService {
    String login(Long tenantId,String userName, String pwd, Boolean remPwd);
}
