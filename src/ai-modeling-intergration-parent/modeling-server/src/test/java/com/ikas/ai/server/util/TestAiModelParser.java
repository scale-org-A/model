package com.ikas.ai.server.util;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.utils.Base64Util;
import com.ikas.ai.server.common.parser.AiModelParser;
import com.ikas.ai.server.common.parser.model.AiModelMetaData;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.sparkproject.guava.collect.Lists;

import java.io.File;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

/**
 * @Description: 测试画布解析
 * @Author: qi.yilai
 * @Date: 2022/8/23 15:47
 * @Version: 1.0.0
 **/
@Slf4j
public class TestAiModelParser {

    @Test
    public void test() {
        String content = FileUtil.readString(new File("d:\\content1.txt"), "utf-8");
        AiModelMetaData aiModelMetaData = AiModelParser.parse(content);
        log.info(JSON.toJSONString(aiModelMetaData));
    }

    @Test
    public void testJson() {
        String content = "{\"nodes\":[{\"position\":{\"x\":-435,\"y\":-90},\"shape\":\"custom\",\"id\":\"53145bf3-af3d-405c-80a6-f382b18040cb\",\"icon\":\"静态数据输入\",\"zIndex\":1,\"data\":{\"cache\":-1,\"description\":\"\",\"dataName\":\"训练数据集-utf8\",\"nodeTypeId\":1,\"setting\":true,\"output\":[{\"label\":\"output\",\"type\":\"data\",\"value\":\"output\"}],\"nodeTypeName\":\"read_data\",\"input\":[],\"dataId\":\"1711682527794651138\",\"name\":\"静态数据输入\",\"outputColumns\":[\"id\",\"时间\",\"燃机转速\",\"燃机负荷\",\"压气机排气温度\",\"转子冷却空气温度均值\",\"TCA冷却器进口给水压力\",\"TCA冷却器进口给水温度\",\"TCA进口冷却水流量\",\"TCA出口给水压力\",\"TCA出口给水温度\"],\"nodeTypeCh\":\"静态数据输入\",\"config\":[{\"paramType\":\"string\",\"paramName\":\"table_name\",\"paramIndex\":1,\"paramValue\":\"datasetFile1711682527794651138_all\"},{\"paramType\":\"int\",\"paramName\":\"type\",\"paramIndex\":2,\"paramValue\":0}],\"status\":4},\"ports\":{\"groups\":{\"left\":{\"position\":\"left\",\"attrs\":{\"circle\":{\"r\":10,\"magnet\":true,\"strokeWidth\":2,\"stroke\":\"#ffffff\",\"fill\":\"#707693\",\"filter\":{\"name\":\"dropShadow\",\"args\":{\"dx\":0,\"dy\":0,\"opacity\":0.5,\"color\":\"#bec0d5\"}}},\"text\":{\"text\":\"\",\"fill\":\"#FFFFFF\",\"fontSize\":10,\"pointer-events\":\"none\"}}},\"right\":{\"position\":\"right\",\"attrs\":{\"circle\":{\"r\":10,\"magnet\":true,\"strokeWidth\":2,\"stroke\":\"#ffffff\",\"fill\":\"#707693\",\"filter\":{\"name\":\"dropShadow\",\"args\":{\"dx\":0,\"dy\":0,\"opacity\":0.5,\"color\":\"#bec0d5\"}}},\"text\":{\"text\":\"\",\"fill\":\"#FFFFFF\",\"fontSize\":10,\"pointer-events\":\"none\"}}}},\"items\":[{\"id\":\"ports-data-1\",\"group\":\"right\",\"attrs\":{\"text\":{\"x\":19,\"y\":6,\"fontSize\":10,\"text\":\"D\"},\"circle\":{\"r\":10}}}]},\"size\":{\"width\":76,\"height\":94}},{\"position\":{\"x\":-255,\"y\":-90},\"shape\":\"custom\",\"id\":\"94288123-17c4-4ab9-9464-c8ed5a09591e\",\"icon\":\"变量筛选\",\"zIndex\":2,\"data\":{\"output\":[{\"label\":\"output\",\"type\":\"data\",\"value\":\"output\"}],\"nodeTypeName\":\"data_filter\",\"input\":[{\"label\":\"input\",\"type\":\"data\",\"value\":\"input\"}],\"cache\":1,\"name\":\"条件过滤\",\"description\":\"\",\"outputColumns\":[\"0\",[\"时间 f26e4a65488211ed96780242ac120003 '2023-11-14 14:47:36'\"]],\"nodeTypeCh\":\"条件过滤\",\"nodeTypeId\":22,\"config\":[{\"paramType\":\"string\",\"paramName\":\"and_or_select\",\"paramIndex\":1,\"paramValue\":\"0\"},{\"paramType\":\"string\",\"paramName\":\"expression\",\"paramIndex\":2,\"paramValue\":\"时间 f26e4a65488211ed96780242ac120003 '2023-11-14 14:47:36'\"}],\"status\":4,\"setting\":true},\"ports\":{\"groups\":{\"left\":{\"position\":\"left\",\"attrs\":{\"circle\":{\"r\":10,\"magnet\":true,\"strokeWidth\":2,\"stroke\":\"#ffffff\",\"fill\":\"#707693\",\"filter\":{\"name\":\"dropShadow\",\"args\":{\"dx\":0,\"dy\":0,\"opacity\":0.5,\"color\":\"#bec0d5\"}}},\"text\":{\"text\":\"\",\"fill\":\"#FFFFFF\",\"fontSize\":10,\"pointer-events\":\"none\"}}},\"right\":{\"position\":\"right\",\"attrs\":{\"circle\":{\"r\":10,\"magnet\":true,\"strokeWidth\":2,\"stroke\":\"#ffffff\",\"fill\":\"#707693\",\"filter\":{\"name\":\"dropShadow\",\"args\":{\"dx\":0,\"dy\":0,\"opacity\":0.5,\"color\":\"#bec0d5\"}}},\"text\":{\"text\":\"\",\"fill\":\"#FFFFFF\",\"fontSize\":10,\"pointer-events\":\"none\"}}}},\"items\":[{\"id\":\"ports-data-1\",\"group\":\"left\",\"attrs\":{\"text\":{\"x\":19,\"y\":6,\"fontSize\":10,\"text\":\"D\"},\"circle\":{\"r\":10}}},{\"id\":\"ports-data-2\",\"group\":\"right\",\"attrs\":{\"text\":{\"x\":19,\"y\":6,\"fontSize\":10,\"text\":\"D\"},\"circle\":{\"r\":10}}}]},\"size\":{\"width\":76,\"height\":94}},{\"position\":{\"x\":-105,\"y\":-240},\"shape\":\"custom\",\"id\":\"e47da09b-2d05-4a9e-a668-29a54ecb5308\",\"icon\":\"Corr\",\"zIndex\":3,\"data\":{\"nodeTypeCh\":\"Corr计算\",\"nodeTypeId\":14,\"nodeTypeName\":\"correlation_coefficient_feature_extraction\",\"name\":\"Corr计算\",\"description\":\"\",\"config\":[{\"paramName\":\"select_variables\",\"paramIndex\":1,\"paramValue\":\"时间,燃机转速,燃机负荷,压气机排气温度,转子冷却空气温度均值,TCA冷却器进口给水压力,TCA冷却器进口给水温度,TCA进口冷却水流量,TCA出口给水压力,TCA出口给水温度\",\"paramType\":\"string\"},{\"paramName\":\"threshold\",\"paramIndex\":2,\"paramValue\":0.8,\"paramType\":\"float\"},{\"paramName\":\"model_path_dir\",\"paramIndex\":3,\"paramValue\":\"hdfs://namespace01/data/${tenantId}/${appId}/model\",\"paramType\":\"string\"},{\"paramName\":\"model_filename_prefix\",\"paramIndex\":4,\"paramValue\":\"correlation_coefficient_feature_extraction\",\"paramType\":\"string\"}],\"input\":[{\"label\":\"input\",\"value\":\"input\",\"type\":\"data\"}],\"output\":[{\"label\":\"output_data\",\"value\":\"output_data\",\"type\":\"data\"},{\"label\":\"output_model\",\"value\":\"output_model\",\"type\":\"model\"}],\"cache\":0,\"status\":5,\"outputColumns\":[],\"setting\":true},\"ports\":{\"groups\":{\"left\":{\"position\":\"left\",\"attrs\":{\"circle\":{\"r\":10,\"magnet\":true,\"strokeWidth\":2,\"stroke\":\"#ffffff\",\"fill\":\"#707693\",\"filter\":{\"name\":\"dropShadow\",\"args\":{\"dx\":0,\"dy\":0,\"opacity\":0.5,\"color\":\"#bec0d5\"}}},\"text\":{\"text\":\"\",\"fill\":\"#FFFFFF\",\"fontSize\":10,\"pointer-events\":\"none\"}}},\"right\":{\"position\":\"right\",\"attrs\":{\"circle\":{\"r\":10,\"magnet\":true,\"strokeWidth\":2,\"stroke\":\"#ffffff\",\"fill\":\"#707693\",\"filter\":{\"name\":\"dropShadow\",\"args\":{\"dx\":0,\"dy\":0,\"opacity\":0.5,\"color\":\"#bec0d5\"}}},\"text\":{\"text\":\"\",\"fill\":\"#FFFFFF\",\"fontSize\":10,\"pointer-events\":\"none\"}}}},\"items\":[{\"id\":\"ports-data-1\",\"group\":\"left\",\"attrs\":{\"circle\":{\"r\":10},\"text\":{\"text\":\"D\",\"x\":19,\"y\":6,\"fontSize\":10}}},{\"id\":\"ports-data-2\",\"group\":\"right\",\"attrs\":{\"circle\":{\"r\":10},\"text\":{\"text\":\"D\",\"x\":19,\"y\":6,\"fontSize\":10}}},{\"id\":\"ports-model-3\",\"group\":\"right\",\"attrs\":{\"circle\":{\"r\":10},\"text\":{\"text\":\"M\",\"x\":20,\"y\":2,\"fontSize\":10}}}]},\"size\":{\"width\":76,\"height\":94}},{\"position\":{\"x\":60,\"y\":-210},\"shape\":\"custom\",\"id\":\"c70e2716-d9b3-44d1-ae2b-82266b47bcfe\",\"icon\":\"hotellingt2\",\"zIndex\":4,\"data\":{\"nodeTypeCh\":\"Hotelling T^2检验\",\"nodeTypeId\":33,\"nodeTypeName\":\"hotelling_t2\",\"name\":\"Hotelling T^2检验\",\"description\":\"\",\"config\":[],\"input\":[{\"label\":\"input\",\"value\":\"input\",\"type\":\"data\"}],\"output\":[{\"label\":\"input\",\"value\":\"input\",\"type\":\"data\"}],\"cache\":0,\"status\":5},\"ports\":{\"groups\":{\"left\":{\"position\":\"left\",\"attrs\":{\"circle\":{\"r\":10,\"magnet\":true,\"strokeWidth\":2,\"stroke\":\"#ffffff\",\"fill\":\"#707693\",\"filter\":{\"name\":\"dropShadow\",\"args\":{\"dx\":0,\"dy\":0,\"opacity\":0.5,\"color\":\"#bec0d5\"}}},\"text\":{\"text\":\"\",\"fill\":\"#FFFFFF\",\"fontSize\":10,\"pointer-events\":\"none\"}}},\"right\":{\"position\":\"right\",\"attrs\":{\"circle\":{\"r\":10,\"magnet\":true,\"strokeWidth\":2,\"stroke\":\"#ffffff\",\"fill\":\"#707693\",\"filter\":{\"name\":\"dropShadow\",\"args\":{\"dx\":0,\"dy\":0,\"opacity\":0.5,\"color\":\"#bec0d5\"}}},\"text\":{\"text\":\"\",\"fill\":\"#FFFFFF\",\"fontSize\":10,\"pointer-events\":\"none\"}}}},\"items\":[{\"id\":\"ports-data-1\",\"group\":\"left\",\"attrs\":{\"circle\":{\"r\":10},\"text\":{\"text\":\"D\",\"x\":19,\"y\":6,\"fontSize\":10}}},{\"id\":\"ports-data-2\",\"group\":\"right\",\"attrs\":{\"circle\":{\"r\":10},\"text\":{\"text\":\"D\",\"x\":19,\"y\":6,\"fontSize\":10}}}]},\"size\":{\"width\":76,\"height\":104}},{\"position\":{\"x\":60,\"y\":15},\"shape\":\"custom\",\"id\":\"4e76e127-c789-47ab-9ba4-a0ef98d68f40\",\"icon\":\"anova\",\"zIndex\":5,\"data\":{\"nodeTypeCh\":\"Anova方差检验\",\"nodeTypeId\":32,\"nodeTypeName\":\"anova\",\"name\":\"Anova方差检验\",\"description\":\"\",\"config\":[{\"paramName\":\"factor\",\"paramIndex\":1,\"paramValue\":\"\",\"paramType\":\"string\"},{\"paramName\":\"value\",\"paramIndex\":2,\"paramValue\":\"时间\",\"paramType\":\"string\"},{\"paramName\":\"interaction\",\"paramIndex\":3,\"paramValue\":\"false\",\"paramType\":\"bool\"}],\"input\":[{\"label\":\"input\",\"value\":\"input\",\"type\":\"data\"}],\"output\":[{\"label\":\"input\",\"value\":\"input\",\"type\":\"data\"}],\"cache\":0,\"status\":5,\"setting\":true},\"ports\":{\"groups\":{\"left\":{\"position\":\"left\",\"attrs\":{\"circle\":{\"r\":10,\"magnet\":true,\"strokeWidth\":2,\"stroke\":\"#ffffff\",\"fill\":\"#707693\",\"filter\":{\"name\":\"dropShadow\",\"args\":{\"dx\":0,\"dy\":0,\"opacity\":0.5,\"color\":\"#bec0d5\"}}},\"text\":{\"text\":\"\",\"fill\":\"#FFFFFF\",\"fontSize\":10,\"pointer-events\":\"none\"}}},\"right\":{\"position\":\"right\",\"attrs\":{\"circle\":{\"r\":10,\"magnet\":true,\"strokeWidth\":2,\"stroke\":\"#ffffff\",\"fill\":\"#707693\",\"filter\":{\"name\":\"dropShadow\",\"args\":{\"dx\":0,\"dy\":0,\"opacity\":0.5,\"color\":\"#bec0d5\"}}},\"text\":{\"text\":\"\",\"fill\":\"#FFFFFF\",\"fontSize\":10,\"pointer-events\":\"none\"}}}},\"items\":[{\"id\":\"ports-data-1\",\"group\":\"left\",\"attrs\":{\"circle\":{\"r\":10},\"text\":{\"text\":\"D\",\"x\":19,\"y\":6,\"fontSize\":10}}},{\"id\":\"ports-data-2\",\"group\":\"right\",\"attrs\":{\"circle\":{\"r\":10},\"text\":{\"text\":\"D\",\"x\":19,\"y\":6,\"fontSize\":10}}}]},\"size\":{\"width\":76,\"height\":94}},{\"position\":{\"x\":-105,\"y\":45},\"shape\":\"custom\",\"id\":\"4b552ec6-4b50-4cb8-a436-ec0bf7675a9a\",\"icon\":\"chi_square_test\",\"zIndex\":6,\"data\":{\"nodeTypeCh\":\"卡方检验\",\"nodeTypeId\":54,\"nodeTypeName\":\"chi_square_test\",\"name\":\"卡方检验\",\"description\":\"\",\"config\":[{\"paramName\":\"select_columns\",\"paramIndex\":1,\"paramValue\":\"[\\\"燃机转速\\\"]\",\"paramType\":\"string\"},{\"paramName\":\"label\",\"paramIndex\":2,\"paramValue\":\"燃机负荷\",\"paramType\":\"string\"}],\"input\":[{\"label\":\"input_data\",\"value\":\"input_data\",\"type\":\"data\"}],\"output\":[{\"label\":\"output_data\",\"value\":\"output_data\",\"type\":\"data\"}],\"cache\":0,\"status\":5,\"setting\":true},\"ports\":{\"groups\":{\"left\":{\"position\":\"left\",\"attrs\":{\"circle\":{\"r\":10,\"magnet\":true,\"strokeWidth\":2,\"stroke\":\"#ffffff\",\"fill\":\"#707693\",\"filter\":{\"name\":\"dropShadow\",\"args\":{\"dx\":0,\"dy\":0,\"opacity\":0.5,\"color\":\"#bec0d5\"}}},\"text\":{\"text\":\"\",\"fill\":\"#FFFFFF\",\"fontSize\":10,\"pointer-events\":\"none\"}}},\"right\":{\"position\":\"right\",\"attrs\":{\"circle\":{\"r\":10,\"magnet\":true,\"strokeWidth\":2,\"stroke\":\"#ffffff\",\"fill\":\"#707693\",\"filter\":{\"name\":\"dropShadow\",\"args\":{\"dx\":0,\"dy\":0,\"opacity\":0.5,\"color\":\"#bec0d5\"}}},\"text\":{\"text\":\"\",\"fill\":\"#FFFFFF\",\"fontSize\":10,\"pointer-events\":\"none\"}}}},\"items\":[{\"id\":\"ports-data-1\",\"group\":\"left\",\"attrs\":{\"circle\":{\"r\":10},\"text\":{\"text\":\"D\",\"x\":19,\"y\":6,\"fontSize\":10}}},{\"id\":\"ports-data-2\",\"group\":\"right\",\"attrs\":{\"circle\":{\"r\":10},\"text\":{\"text\":\"D\",\"x\":19,\"y\":6,\"fontSize\":10}}}]},\"size\":{\"width\":76,\"height\":94}}],\"edges\":[{\"shape\":\"edge\",\"id\":\"376d51f5-2739-4525-ad79-3271dde0f861\",\"zIndex\":-1,\"source\":{\"port\":\"ports-data-1\",\"cell\":\"53145bf3-af3d-405c-80a6-f382b18040cb\"},\"target\":{\"port\":\"ports-data-1\",\"cell\":\"94288123-17c4-4ab9-9464-c8ed5a09591e\"},\"data\":{\"source\":\"output\",\"target\":\"input\"}},{\"shape\":\"edge\",\"id\":\"40b8abcf-a32b-46ad-a1d1-2ea152693b52\",\"zIndex\":-1,\"source\":{\"cell\":\"94288123-17c4-4ab9-9464-c8ed5a09591e\",\"port\":\"ports-data-2\"},\"target\":{\"cell\":\"e47da09b-2d05-4a9e-a668-29a54ecb5308\",\"port\":\"ports-data-1\"},\"data\":{\"source\":\"output\",\"target\":\"input\"}},{\"shape\":\"edge\",\"id\":\"d3ba371b-6ba9-4cf1-8ba3-7dae8ba6c225\",\"zIndex\":-1,\"source\":{\"cell\":\"94288123-17c4-4ab9-9464-c8ed5a09591e\",\"port\":\"ports-data-2\"},\"target\":{\"cell\":\"c70e2716-d9b3-44d1-ae2b-82266b47bcfe\",\"port\":\"ports-data-1\"},\"data\":{\"source\":\"output\",\"target\":\"input\"}},{\"shape\":\"edge\",\"id\":\"0777b95f-1e5a-4bea-9e86-0575cb782282\",\"zIndex\":-1,\"source\":{\"cell\":\"94288123-17c4-4ab9-9464-c8ed5a09591e\",\"port\":\"ports-data-2\"},\"target\":{\"cell\":\"4e76e127-c789-47ab-9ba4-a0ef98d68f40\",\"port\":\"ports-data-1\"},\"data\":{\"source\":\"output\",\"target\":\"input\"}},{\"shape\":\"edge\",\"id\":\"29e5e8d1-4987-4a04-9e5e-50a96d984185\",\"zIndex\":-1,\"source\":{\"cell\":\"94288123-17c4-4ab9-9464-c8ed5a09591e\",\"port\":\"ports-data-2\"},\"target\":{\"cell\":\"4b552ec6-4b50-4cb8-a436-ec0bf7675a9a\",\"port\":\"ports-data-1\"},\"data\":{\"source\":\"output\",\"target\":\"input_data\"}}]}";
        JSONObject object = JSONObject.parseObject(content);
        log.info("length:{}", object.getJSONArray("nodes").size());
    }



    @Test
    public void testBase64() {
        log.info("base64={}", Base64Util.encodeString("?\\\\d{3}E{]"));
        IntStream stream = IntStream.of(1,3,5,7);
        stream.forEach(t -> {
            log.info("t={}", t);
        });
        stream.map(i -> 2 * i);
    }

    @Test
    public void testPattern() {
        Pattern COLUMN_TYPE_PATTERN = Pattern.compile("Nullable\\((.+)\\)");
        Matcher matcher = COLUMN_TYPE_PATTERN.matcher("Nullable(String)");
        matcher.matches();
        Matcher matcher1 = COLUMN_TYPE_PATTERN.matcher("Nullable(Decimal(38))");
        matcher1.matches();
        Matcher matcher2 = COLUMN_TYPE_PATTERN.matcher("Float64");
        matcher2.matches();
        log.info(matcher.group(1));
        log.info(matcher1.group(1));
        log.info("flag:{}", matcher2.matches());
    }

    @Test
    public void testDateApi() {
        LocalDate localDate = LocalDate.now();
        localDate = localDate.plus(Period.ofDays(1));
        log.info(localDate.format(DateTimeFormatter.ofPattern("yyy-MM-dd")));
        log.info(localDate.format(DateTimeFormatter.ofPattern("EEE MMM d 'CST' yyyy")));
        log.info(localDate.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")));

        LocalDateTime localDateTime = LocalDateTime.now();
        localDateTime = localDateTime.plus(Duration.ofHours(3));
        log.info(localDateTime.format(DateTimeFormatter.ofPattern("EEE MMM d HH:mm:ss 'CST' yyyy")));
        log.info(localDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")));
        log.info(localDateTime.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH时mm分ss秒")));

        Duration duration = Duration.between(LocalDateTime.now(), localDateTime);
        log.info("时间差：{}", duration.getSeconds());
    }

    @Test
    public void testArray() {
        List<Integer> list = Lists.newArrayList(1,8,56,4,3);
        list.sort(Integer::compare);
        log.info("{}", list);

        // lambda 参数可以带类型
        Arrays.asList("hello", "world").stream().forEach( (String temp) -> {
            log.info("{}", temp);
        });
    }

    @Test
    public void testPatternForPrecision() {
        Pattern pattern = Pattern.compile("(.+)\\(.+\\)");
        String column = "Decimal(38)";
        Matcher matcher = pattern.matcher(column);
        if (matcher.matches()) {
            log.info(matcher.group(1));
        } else {
            log.info(column);
        }
    }

    @Test
    public void testThreadExecutors() throws InterruptedException {
        ExecutorService executorService = Executors.newFixedThreadPool(5);
        Future future = executorService.submit(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                System.out.println("time =" + System.currentTimeMillis());
            }
            System.out.println("执行完毕");
        });
        Thread.sleep(3000);
        future.cancel(true);
        while(true) {
            Thread.sleep(1000);
        }
    }

    @Test
    public void testThreadExecutors1() throws InterruptedException {
        ExecutorService executorService = Executors.newFixedThreadPool(5);
        executorService.submit(() -> {
            synchronized (this) {
                while (true) {
                    System.out.println("执行 time = " + System.currentTimeMillis());
                    try {
                        wait(3000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        });
        while(true) {
            Thread.sleep(1000);
        }
    }

    @Test
    public void test1() {
        BigDecimal bigDecimal = new BigDecimal("1.56");
        System.out.println(Double.parseDouble(bigDecimal.toString()));
    }

    @Test
    public void test2() {
        String str1 = "2021/1/5 0:8";
        String str2 = "2021/01/05 00:08";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy/M/d H:m");
        try {
            Date parse = simpleDateFormat.parse(str1);
            Date parse1 = simpleDateFormat.parse(str2);
            System.out.println(parse.getTime());
            System.out.println(parse1.getTime());
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }
}
