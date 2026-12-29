package com.ikas.ai.server.module.dashboard.service.impl;

import com.ikas.ai.server.module.dashboard.model.ResourceUseTopVO;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;


@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PortalServiceImplTest {

    @Resource
    private PortalServiceImpl portalService;

    @Test
    void resourceUseTop5() {
        ResourceUseTopVO cpu = portalService.resourceUseTop5("cpu", 1681144230843080706L);
        System.out.println("-----------");
    }
}