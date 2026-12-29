package com.ikas.ai.server.module.flow.service;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.server.module.filesystem.service.HdfsService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@RunWith(SpringRunner.class)
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Slf4j
class ModelProcDefServiceTest {

    private static String min;
    private static String max;
    private static String include;
    private static String tableName;
    private static int size;

    @Autowired
    private ModelProcDefService modelProcDefService;


    @BeforeAll
    static void setUp() {
        min = "1";
        max = "100";
        include = "时间,燃机负荷";
        tableName = "VariableSet_4_53_400";
        size = 10;
    }

    @Test
    void splitTable() {
    }

    @Test
    void tableData() {
        List<JSONObject> list = modelProcDefService.tableData(tableName, min, max, include);
        for (JSONObject jsonObject : list) {
            System.out.println(jsonObject);
        }
    }

    @Test
    void tableDataSplit() {
        include = "时间,燃机负荷,压气机排气温度,TCA出口给水温度";
        HashMap<String, List<Object>> list = modelProcDefService.tableDataSplit(tableName, min, max, include);
        for (String s : list.keySet()) {
            System.out.println(s);
        }
    }

    @Test
    void tableDataGroup() {
        HashMap<Object, Double> list = modelProcDefService.tableDataGroup(tableName, min, max, include, size);
        for (Map.Entry<Object, Double> entry : list.entrySet()) {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }
    }
}