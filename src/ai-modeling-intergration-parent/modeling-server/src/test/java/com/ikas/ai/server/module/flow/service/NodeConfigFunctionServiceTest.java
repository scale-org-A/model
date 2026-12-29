package com.ikas.ai.server.module.flow.service;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.server.module.flow.dto.TDEngineSuperTableRespDTO;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.*;


@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
class NodeConfigFunctionServiceTest {


    @Autowired
    private NodeConfigFunctionService nodeConfigFunctionService;


    @Test
    void getTdEngineSuperTableNames() {
    }

    @Test
    void getTdEngineSuperTableTimeColumn() {
        String config = "{\"dbModel\":true,\"password\":\"SFEL0YnjiKf/BpmtB/iGJ7ZZI7JXHjBHS2yKoy5cPEIo5Z1IhSXj6N5uPV1/MMPv7cKgagAdqGKlcXmLLXXZUCCKWPKYA+dtAjeK038qcyDJ+hlxXpHgaP0X2P7pEgFFoqI1uSXKdpoGtglMR0zebXDdRkgDdWqgcrJDqJ0RfhA=\",\"driverClass\":\"com.taosdata.jdbc.rs.RestfulDriver\",\"dbType\":\"TDEngine3\",\"user\":\"root\",\"url\":\"jdbc:TAOS-RS://10.0.18.14:6041/ai_model_prod\"}";
        JSONObject jsonObject = JSONObject.parseObject(config);
        String superTableName = "hzdc_hw_test";
        TDEngineSuperTableRespDTO column = nodeConfigFunctionService.getTdEngineSuperTableTimeColumn(jsonObject, superTableName);
        System.out.println(column);

    }

    @Test
    void getTdEngineSubTableNames() {
    }

    @Test
    void getTdEngineTagsBySuperTable() {
    }

    @Test
    void getTdEngineIntelligentMatch() {
        String config = "{\"dbModel\":true,\"password\":\"SFEL0YnjiKf/BpmtB/iGJ7ZZI7JXHjBHS2yKoy5cPEIo5Z1IhSXj6N5uPV1/MMPv7cKgagAdqGKlcXmLLXXZUCCKWPKYA+dtAjeK038qcyDJ+hlxXpHgaP0X2P7pEgFFoqI1uSXKdpoGtglMR0zebXDdRkgDdWqgcrJDqJ0RfhA=\",\"driverClass\":\"com.taosdata.jdbc.rs.RestfulDriver\",\"dbType\":\"TDEngine3\",\"user\":\"root\",\"url\":\"jdbc:TAOS-RS://10.0.18.14:6041/ai_model_prod\"}";
        JSONObject jsonObject = JSONObject.parseObject(config);
        String superTableName = "hzdc_hw_test";
        String tagName = "gn";
        List<String> fieldNames = Arrays.asList("W3_GKDL_1FDJDB_ZXYGZ_test", "W3_GKDL_2FDJDB_ZXYGZ_test");
        Map<String, String> result = nodeConfigFunctionService.getTdEngineIntelligentMatch(jsonObject, superTableName, tagName, fieldNames);
        for (String key : result.keySet()) {
            System.out.println(key + " -> " + result.get(key));

        }
    }

    @Test
    void getTdEngineIntelligentMatch2() {
        String config = "{\"dbModel\":true,\"password\":\"SFEL0YnjiKf/BpmtB/iGJ7ZZI7JXHjBHS2yKoy5cPEIo5Z1IhSXj6N5uPV1/MMPv7cKgagAdqGKlcXmLLXXZUCCKWPKYA+dtAjeK038qcyDJ+hlxXpHgaP0X2P7pEgFFoqI1uSXKdpoGtglMR0zebXDdRkgDdWqgcrJDqJ0RfhA=\",\"driverClass\":\"com.taosdata.jdbc.rs.RestfulDriver\",\"dbType\":\"TDEngine3\",\"user\":\"root\",\"url\":\"jdbc:TAOS-RS://10.0.18.14:6041/ai_model_prod\"}";
        JSONObject jsonObject = JSONObject.parseObject(config);
        String superTableName = "hzdc_hw_test";
        String tagName = "gn";
        List<String> fieldNames = new ArrayList<>();
        Map<String, String> result = nodeConfigFunctionService.getTdEngineIntelligentMatch(jsonObject, superTableName, tagName, fieldNames);
        for (String key : result.keySet()) {
            System.out.println(key + " -> " + result.get(key));

        }
    }
}