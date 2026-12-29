package com.ikas.ai.auth.controller;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.BaseController;
import com.ikas.ai.auth.config.LdapProperties;
import com.ikas.ai.auth.model.SysTenant;
import com.ikas.ai.auth.model.dto.LdapLoginDTO;
import com.ikas.ai.auth.model.vo.SysTenantListVO;
import com.ikas.ai.auth.model.vo.SysTenantVO;
import com.ikas.ai.auth.service.LdapLoginService;
import com.ikas.ai.auth.service.SysTenantService;
import com.ikas.ai.auth.util.LoginLogUtil;
import com.ikas.ai.common.constant.TokenConstants;
import com.ikas.ai.common.utils.EncryptUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.handle.JsonResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;

/**
 * ldap操作
 *
 * @Author: qi.yilai
 * @Date: 2024/6/28 15:01
 * @Version: 1.0.0
 **/
@Slf4j
@RestController
public class LdapController extends BaseController {

    @Resource
    private LdapProperties ldapProperties;

    @Resource
    private LdapLoginService ldapLoginService;

    @Resource
    private SysTenantService sysTenantService;

    /**
     * ldap是否开启
     *
     * @return
     */
    @GetMapping("/ldapStatus")
    public JsonResult ldapStatus() {
        return JsonResult.ok(ldapProperties.getEnable().toString());
    }

    /**
     * ldap登录
     *
     * @param response
     * @param ldapLoginDTO
     * @return
     */
    @PostMapping("/ldap/login")
    public JsonResult login(HttpServletResponse response, @RequestBody LdapLoginDTO ldapLoginDTO) {
        JsonResult jsonResult = JsonResult.ok();
        //用户名
        String userName = ldapLoginDTO.getUserName();
        //真实密码
        String pwd = ldapLoginDTO.getPwd1();
        //混淆密码
        String _pwd = ldapLoginDTO.getPwd2();
        // uuid对应的公钥
        String uuid = ldapLoginDTO.getPublicKeyUuid();
        try {
            Assert.state(!StringUtils.isAnyBlank(userName, pwd, _pwd),"用户名/密码不能为空");
            Assert.state(StringUtils.equals(EncryptUtil.md5(pwd) , _pwd),"用户名或密码错误");
            //获取用户信息
            String token = ldapLoginService.ldapLogin(userName, pwd, uuid);
            response.setHeader(TokenConstants.AUTHENTICATION, token);
            jsonResult.add(TokenConstants.AUTHENTICATION, token);
            SysTenantVO sysTenant = sysTenantService.getTenantById(ldapProperties.getTenantId());
            jsonResult.add("tenantNo", sysTenant.getTenantNo());
            jsonResult.add("tenantId", sysTenant.getId());
            jsonResult.add("tenantName", sysTenant.getName());
        } catch (Exception e){
            log.error("登录失败", e);
            LoginLogUtil.recordFailLoginLog(ObjectUtil.toString(ldapProperties.getTenantId()), userName, e.getMessage(), JSONObject.toJSONString(ldapLoginDTO));
            throw new BusinessException(e instanceof NullPointerException ? "用户名或密码错误" : e.getMessage());
        }
        return jsonResult;
    }
}
