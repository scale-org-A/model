package com.ikas.ai.auth.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.IdUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Maps;
import com.ikas.ai.BaseController;
import com.ikas.ai.auth.model.SysTenant;
import com.ikas.ai.auth.service.SysTenantService;
import com.ikas.ai.auth.service.SysUserService;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.CryptoUtils;
import com.ikas.ai.common.utils.EncryptUtil;
import com.ikas.ai.common.utils.PasswordUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.utils.AuthUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;


/**
 * 安全操作公共类
 *
 * @author dbh
 */
@Slf4j
@RestController
public class SafeOperationController extends BaseController {

    @Resource
    private SysUserService sysUserService;

    @Resource
    private SysTenantService sysTenantService;

    @Resource
    private ObjectMapper objectMapper;

    @Value("${rsa.public.key}")
    private String publicKey;

    /**
     * 提供密码进行二级认证
     *
     * @param uuid     获取公钥返回的uuid
     * @param password
     * @return
     */
    @GetMapping("/openSafe")
    public JsonResult openSafe(String uuid, String password) {
        try {
            Assert.isTrue(RedisUtil.haskey(uuid), "公钥已失效，请刷新页面重新获取");
            String privateKey = RedisUtil.get(uuid);
            SysUser sysUser = sysUserService.getById(LoginHelper.getUserId());
            Assert.notNull(sysUser, "用户数据不存在");
            String plainText = CryptoUtils.decryptByRSA(privateKey, password);
            String pwd = PasswordUtil.encrypt(sysUser.getTenantId() + "_" + LoginHelper.getUsername(), EncryptUtil.md5(plainText), sysUser.getSalt());
            if (sysUser.getPassword().equals(pwd)) {
                // 比对成功，为当前会话打开二级认证，有效期为120秒
                StpUtil.openSafe(120);
                return JsonResult.ok("二级认证成功");
            }
        } catch (Exception e) {
            log.error("密码解密失败, " + e.getMessage());
            throw new BusinessException("密码解密失败, " + e.getMessage());
        }
        // 如果密码校验失败，则二级认证也会失败
        return JsonResult.error("二级认证失败");
    }

    /**
     * 返回rsa公钥给前端
     *
     * @return
     */
    @GetMapping("/publicKey")
    public String publicKey() throws Exception {
        String fastUUID = IdUtil.fastUUID();
        String key = GlobalConstants.USER_PWD_PUBLICKEY_PREFIX + fastUUID;
        HashMap<Object, Object> map = Maps.newHashMap();
        CryptoUtils.AsymmetricKeyPair keyPair = CryptoUtils.generateAsymmetricKeyPair(CryptoUtils.Algorithm.Encryption.RSA_ECB_PKCS1);
        String privateKey = keyPair.getPrivateKey();
        String publicKey = keyPair.getPublicKey();
//        System.out.println("生成的私钥为：\n" + privateKey);
//        System.out.println("生成的公钥为：\n" + publicKey);
        map.put("publicKey", publicKey);
        map.put("uuid", key);
        RedisUtil.set(key, privateKey, 600);
        return JsonResult.success(map);
    }

    @GetMapping("/iotToken")
    public JsonResult getIotToken() throws Exception {
        Long tenantId = AuthUtil.getTenantId();
        SysTenant tenant = sysTenantService.getById(tenantId);
        Assert.notNull(tenant, "租户不存在");
        IotToken iotToken = new IotToken(tenant.getTenantNo(), System.currentTimeMillis() + 30000);
        String token = "Modeling " + CryptoUtils.encryptByRSA(publicKey, objectMapper.writeValueAsString(iotToken));
        return JsonResult.ok(token);
    }

    @Getter
    @Setter
    @AllArgsConstructor
    private static class IotToken {
        private String token;
        private long ts;
    }

}
