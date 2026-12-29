package com.ikas.ai.auth.controller;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.auth.service.RegisterService;
import com.ikas.ai.auth.util.LoginLogUtil;
import com.ikas.ai.common.constant.UserConstants;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.handle.JsonResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 注册类
 */
@Slf4j
@RestController
public class RegisterController {

    @Resource
    private RegisterService registerService;

    /**
     * 注册租户下用户
     */
    @PostMapping("/register")
    public JsonResult register(@RequestBody JSONObject json) {
        String username = json.getString("userName");
        String password = json.getString("password");
        try {
            // 用户名或密码为空 错误
            if (StringUtils.isAnyBlank(username, password)) {
                throw new BusinessException("用户/密码必填");
            }
            if (username.length() < UserConstants.USERNAME_MIN_LENGTH
                    || username.length() > UserConstants.USERNAME_MAX_LENGTH) {
                throw new BusinessException("账户长度必须在2到20个字符之间");
            }
            //校验账号唯一性
            registerService.validateUserName(username);
            registerService.registerUserInfo(json);
            LoginLogUtil.recordRgisterLog(username,username + "注册成功");
        } catch (Exception e){
            log.error("租户用户注册失败, " + e.getMessage());
            LoginLogUtil.recordRgisterLog(username,e.getMessage());
            throw new BusinessException("注册失败, " + e.getMessage());
        }
        return JsonResult.ok("注册成功");
    }

}
