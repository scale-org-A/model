package com.ikas.ai.server.module.application;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.LineHandler;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.Consts;
import com.ikas.ai.server.module.flow.service.ModelProcInstanceService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SpringBootTest
public class DataServiceTests {

    @Resource
    private MongoTemplate mongoTemplate;

    @Resource
    private ModelProcInstanceService service;

    @Test
    public void genToken() throws IOException {
        //System.out.println(JwtUtil.sign(Consts.SERVICE_CALL, "1000", DateUtil.parse("3033-01-01")));
    }

    @Test
    public void clean() throws IOException {
        service.cleanupInstance();

//        mongoTemplate.dropCollection("DataPartition-test_7_22_78");
    }

    @Test
    public void saveFile() throws IOException {
        BufferedReader reader = FileUtil.getUtf8Reader("C:/Users/lv.yi/Desktop/07.16-08.17_pre_400.csv");

        String tag = reader.readLine();
        String name = reader.readLine();
        System.out.println(tag);
        System.out.println(name);
        String[] split = tag.replaceAll("\\.", "_").split(",");
        List<Map<String, String>> maps = new ArrayList<>();
        IoUtil.readLines(reader, (LineHandler) line -> {
            String[] s = line.split(",");
            Map<String, String> map = new HashMap<>();
            for (int i = 0; i < s.length; i++) {
                map.put(split[i].trim(), s[i].trim());
                maps.add(map);
            }
        });

        mongoTemplate.dropCollection("t_data_source");

        mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, "t_data_source")
                .insert(maps)
                .execute();

        List<JSONObject> list = mongoTemplate.find(new Query().limit(2), JSONObject.class, "t_data_source");
        list.forEach(System.out::println);
    }
}
