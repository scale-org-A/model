package com.ikas.ai.auth.controller;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ikas.ai.BaseController;
import com.ikas.ai.auth.model.SysTenant;
import com.ikas.ai.auth.model.vo.SysTenantListVO;
import com.ikas.ai.auth.service.LoginService;
import com.ikas.ai.auth.service.SysTenantService;
import com.ikas.ai.auth.util.LoginLogUtil;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.constant.TokenConstants;
import com.ikas.ai.common.constant.UserConstants;
import com.ikas.ai.common.feign.RemoteLicenseService;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.common.utils.EncryptUtil;
import com.ikas.ai.common.utils.MD5Util;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.handle.JsonResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 登录操作类
 *
 * @author deng.baohui
 */
@RestController
@Slf4j
public class LoginController extends BaseController {

    @Resource
    private LoginService loginService;
    @Resource
    private SysTenantService sysTenantService;
    @Resource
    private RemoteLicenseService remoteLicenseService;
    @Value("${license.switch}")
    private String licenseSwitch;


    /**
     * 获取租户列表--正常已经启用的租户
     *
     * @return
     */
    @GetMapping("/tenantList")
    public String getTenantList() {
        QueryWrapper<SysTenant> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", GlobalConstants.STATUS_1);
        List<SysTenantListVO> tenantListVOS = new ArrayList<>();
        SysTenantListVO sysTenantListVO = SysTenantListVO.builder().tenantId(TokenConstants.USER_TENANT_ID_VALUE).tenantName("系统管理员租户").tenantNo(TokenConstants.USER_TENANT_ID_VALUE.toString()).build();
        tenantListVOS.add(sysTenantListVO);
        //从数据库查询新增租户列表
        List<SysTenant> list = sysTenantService.list(queryWrapper);
        if (!CollectionUtil.isEmpty(list)) {
            List<SysTenantListVO> temp = list.stream().map(item -> SysTenantListVO.builder().tenantId(item.getId()).tenantName(item.getName()).tenantNo(item.getTenantNo()).build()).collect(Collectors.toList());
            tenantListVOS.addAll(temp);
        }
        return JsonResult.success(tenantListVOS);
    }

    /**
     * 根据租户id获取租户管理员姓名
     * @param tenantId
     * @return
     */
    @GetMapping("/tenantAdminList")
    public JsonResult getTenantAdminList(@RequestParam Long tenantId) {
        return JsonResult.ok(sysTenantService.getTenantAdminList(tenantId));
    }

    /**
     * 新版登录操作
     *
     * @param response
     * @param json
     * @return
     */
    @PostMapping("/login")
    public JsonResult login(HttpServletResponse response, @RequestBody JSONObject json) {
        String md5 = MD5Util.getMD5(MD5Util.LICENSE__FALSE);
        if (StringUtil.isNotBlank(licenseSwitch) && licenseSwitch.equals(md5)) {
            log.info("无需校验license");
        } else {
            try {
                remoteLicenseService.getLicense();
                log.info("license校验通过");
            } catch (Exception e) {
                log.error("license校验不通过，登录失败：" + e.getMessage());
                throw new BusinessException("license校验不通过，登录失败");
            }
        }
        JsonResult jsonResult = JsonResult.ok();
        //租户ID
        Long tenantId = json.getLong("p0");
        //用户名
        String userName = json.getString("p1");
        //真实密码
        String pwd = json.getString("p2");
        //混淆密码
        String _pwd = json.getString("p3");
        //记住密码
        Boolean remPwd = json.getBoolean("p4");
        //header字段
        String headerTenantId = SaHolder.getRequest().getHeader("tenantId");
        try {
            Assert.notNull(tenantId, "租户ID不能为空");
            Assert.notBlank(headerTenantId, "请求头Header中租户ID不能为空");
            Assert.state(!StringUtils.isAnyBlank(userName, pwd, _pwd), "用户名/密码不能为空");
            Assert.checkBetween(userName.length(), UserConstants.USERNAME_MIN_LENGTH, UserConstants.USERNAME_MAX_LENGTH, "用户名长度需在[" + UserConstants.USERNAME_MIN_LENGTH + "," + UserConstants.USERNAME_MAX_LENGTH + "]之间");
            Assert.checkBetween(pwd.length(), UserConstants.PASSWORD_MIN_LENGTH, UserConstants.PASSWORD_MAX_LENGTH, "密码长度需在[" + UserConstants.PASSWORD_MIN_LENGTH + "," + UserConstants.PASSWORD_MAX_LENGTH + "]之间");
            Assert.state(StringUtils.equals(EncryptUtil.md5(pwd), _pwd), "用户名或密码错误");
            //获取用户信息
            String token = loginService.login(tenantId, userName, pwd, remPwd);
            response.setHeader(TokenConstants.AUTHENTICATION, token);
            jsonResult.add(TokenConstants.AUTHENTICATION, token);
        } catch (Exception e) {
            LoginLogUtil.recordFailLoginLog(ObjectUtil.toString(tenantId), userName, e.getMessage(), json.toJSONString());
            throw new BusinessException(e instanceof NullPointerException ? "用户名或密码错误" : e.getMessage());
        }
        return jsonResult;
    }


    /**
     * 用户退出
     *
     * @return
     */
    @GetMapping("/logout")
    public String logout() {
        Object loginId = StpUtil.getLoginId();
        LoginLogUtil.recordSuccessLoginLog(LoginHelper.getUsername(), "登出系统成功");
        StpUtil.kickout(loginId);
        return JsonResult.success();
    }

}
