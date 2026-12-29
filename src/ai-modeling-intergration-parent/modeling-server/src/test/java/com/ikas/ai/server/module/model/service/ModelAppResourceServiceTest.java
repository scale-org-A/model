package com.ikas.ai.server.module.model.service;

import com.alibaba.fastjson.JSON;
import com.ikas.ai.server.module.filesystem.service.HdfsService;
import com.ikas.ai.server.module.filesystem.service.ModelFileService;
import com.ikas.ai.server.module.model.dao.ModelAppUsageDao;
import com.ikas.ai.server.module.model.model.dto.ModelAppResourceDTO;
import com.ikas.ai.server.module.model.model.vo.ModelAppResourceVo;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Slf4j
class ModelAppResourceServiceTest {

    @Autowired
    private ModelAppResourceService appResourceService;

    @Resource
    private ModelFileService modelFileService;

    @Resource
    private HdfsService hdfsService;

    @Resource
    private ModelAppUsageDao modelAppUsageDao;


    @Test
    void getAppResourceByNames() {
        // tenantId_projectId_flowId_appId_flowInstanceId
        List<String> appNames = new ArrayList<>();
        appNames.add("1681144230843080706_1689179190951223297_1694660486905274369_0");

        List<ModelAppResourceVo> resource = appResourceService.getAppResourceByNames(appNames);
        for (ModelAppResourceVo vo : resource) {
            System.out.println(vo);
        }
        Assert.assertTrue(resource.size() > 0);
    }

    @Test
    void getAppResource() {
        List<ModelAppResourceDTO> appNames = new ArrayList<>();

        ModelAppResourceDTO dto = new ModelAppResourceDTO();
        dto.setTenantId(1681144230843080706l);
        dto.setProjectId(1689179190951223297l);
        dto.setAppId(1694660486905274369l);
        dto.setFlowInstanceId(0l);
        appNames.add(dto);

        List<ModelAppResourceVo> resource = appResourceService.getAppResources(appNames);
        for (ModelAppResourceVo vo : resource) {
            System.out.println(vo);
        }
        Assert.assertTrue(resource.size() > 0);
    }

    @Test
    void getaAppDiskConsumed() {
        long tenantId = 999999L;
        long appId = 0L;
        String modelPath = modelFileService.getModelPath(tenantId) + File.separator + appId;
        long diskConsumed = hdfsService.getSpaceConsumed(modelPath);
        System.out.println(diskConsumed);
        Assert.assertTrue(diskConsumed >= 0);
    }

    @Test
    void getTenantDiskConsumed() {
        long tenantId = 999999L;
        String modelPath = modelFileService.getModelPath(tenantId);
        long diskConsumed = hdfsService.getSpaceConsumed(modelPath);
        System.out.println(diskConsumed);
        Assert.assertTrue(diskConsumed >= 0);
    }

    @Test
    void getQpsByAppId() {
        Long appId = 0L;
        Double qpsByAppId = appResourceService.getQpsByAppId(appId);
        Assert.assertTrue(qpsByAppId >= 0);
    }

    @Test
    void getQpsByAppIds() {
        List<Long> appIds = new ArrayList<>();
        appIds.add(1690968091424649252l);
        List<Map<String, Object>> qps = modelAppUsageDao.getQpsByAppIds(appIds, 1000000);
        if (qps != null) {
            for (Map<String, Object> map : qps) {
                System.out.println(map.get("appId") + ", classname=" + map.get("appId").getClass().getName());
                System.out.println(map.get("qps"));
            }
        }
    }

    @Test
    void getQpsTenantId() {
        long tenantId = 999999L;
        Double qps = modelAppUsageDao.getQpsTenantId(tenantId, 5000);
        System.out.println(qps);
        Assert.assertTrue(qps >= 0);
    }

    @Test
    void getQpsByTenantIds() {
        List<Long> tenantIds = new ArrayList<>();
        tenantIds.add(1681144230843080706L);
        List<Map<String, Object>> qps = modelAppUsageDao.getQpsByTenantIds(tenantIds, 1000000);
        if (qps != null) {
            for (Map<String, Object> map : qps) {
                System.out.println(map.get("tenantId"));
                System.out.println(Double.parseDouble(map.get("qps").toString()));
            }
        }
    }
}