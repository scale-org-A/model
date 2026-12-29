package com.ikas.ai.resourcecenter.config;

import com.ikas.ai.common.feign.RemoteLicenseService;
import com.ikas.ai.common.utils.MD5Util;
import com.ikas.ai.common.utils.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author: wang.qining
 * @date: 2024/11/6 11:18
 */
@Slf4j
@Component
public class LicenseConfig implements CommandLineRunner {

    private final Environment env;
    @Value("${license.switch}")
    private String licenseSwitch;

    @Autowired
    private LicenseConfig(Environment env) {
        this.env = env;
    }

    @Resource
    private RemoteLicenseService remoteLicenseService;

    @Override
    public void run(String... args) {
        String md5 = MD5Util.getMD5(MD5Util.LICENSE__FALSE);
        if (StringUtil.isNotBlank(licenseSwitch) && licenseSwitch.equals(md5)) {
            log.info("无需验证license");
        } else {
            try {
                remoteLicenseService.getLicense();
                log.info("license校验通过");
            } catch (Exception e) {
                log.error("license校验不通过，项目启动失败");
                log.error(e.getMessage());
                System.exit(1);
            }
        }
    }
}
