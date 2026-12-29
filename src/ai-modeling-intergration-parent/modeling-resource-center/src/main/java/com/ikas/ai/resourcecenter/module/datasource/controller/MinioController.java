package com.ikas.ai.resourcecenter.module.datasource.controller;

import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.utils.AuthUtil;
import io.minio.credentials.AssumeRoleProvider;
import io.minio.credentials.Credentials;
import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/9/28 16:18
 * @version: V1.0
 */
@RestController
@RequestMapping("/minio")
public class MinioController {

    @Value("${minio.url}")
    private String url;

    @Value("${minio.user.access-key:ikas}")
    private String accessKey;

    @Value("${minio.user.secret-key:ikasinfo123}")
    private String secretKey;

    @Value("${minio.token.duration:60}")
    private int durationSeconds;

    private static final String POLICY_TEMPLATE = "{\"Version\":\"2012-10-17\",\"Statement\":[{\"Effect\":\"Allow\",\"Action\":[\"s3:GetBucketLocation\",\"s3:GetObject\",\"s3:PutObject\"],\"Resource\":[\"arn:aws:s3:::%d/*\"]}]}";

    @GetMapping("/preSign")
    public JsonResult preSign() throws NoSuchAlgorithmException {
        long tenantId = AuthUtil.getTenantId();
        String policy = String.format(POLICY_TEMPLATE, tenantId);
        AssumeRoleProvider provider = new AssumeRoleProvider(url, accessKey, secretKey, durationSeconds, policy, null, null, null, null, null);
        Credentials credentials = provider.fetch();
        Map<String, Object> data = new HashMap<>();
        data.put("accessKey", credentials.accessKey());
        data.put("secretKey", credentials.secretKey());
        data.put("sessionToken", credentials.sessionToken());
        return JsonResult.ok(data);
    }

}
