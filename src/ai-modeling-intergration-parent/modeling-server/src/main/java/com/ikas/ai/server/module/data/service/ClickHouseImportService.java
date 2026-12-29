package com.ikas.ai.server.module.data.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.converters.ConverterKeyBuild;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.fastjson.JSONArray;
import com.clickhouse.client.*;
import com.clickhouse.client.config.ClickHouseClientOption;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.server.config.clickhouse.ClickHouseProperties;
import com.ikas.ai.server.module.data.utils.RoundRobinLoadBalancer;
import com.ikas.ai.server.module.data.utils.TimestampStringConverter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * <p>
 * ClickHouse操作业务接口
 * </p>
 */
@Slf4j
@Service
public class ClickHouseImportService {

    @Autowired
    private ClickHouseProperties clickHouseProperties;

    /**
     * 将数据导入 ClickHouse（自定义字段插入顺序）
     *
     * @param table      数据导入目标表
     * @param dataList       待导入数据集
     * @param fieldOrderList 字段导入顺序
     */
    public long batchImport(String table, JSONArray dataList, List<String> fieldOrderList) throws Exception {
        Objects.requireNonNull(dataList, "dataList");
        // 排序字段为空时处理
        if (CollectionUtil.isEmpty(fieldOrderList)) {
            List<List<Object>> objectList = new ArrayList<>();
            for (LinkedHashMap<String,Object> map : dataList.toJavaList(LinkedHashMap.class)) {
                List<Object> orderData = new ArrayList<>(fieldOrderList.size());
                Set<Map.Entry<String, Object>> entrySet = map.entrySet();
                for (Map.Entry entry : entrySet) {
                    orderData.add(entry.getValue());
                }
                objectList.add(orderData);
            }
            return batchImport(table, objectList);
        }

        // 对列表字段进行排序
        List<List<Object>> orderDataList = new ArrayList<>(dataList.size());
        for (LinkedHashMap<String,Object> map : dataList.toJavaList(LinkedHashMap.class)) {
            List<Object> orderData = new ArrayList<>(fieldOrderList.size());
            for (int i = 0; i < fieldOrderList.size(); i++) {
                String fieldName = fieldOrderList.get(i);
                Object fieldValue = map.get(fieldName);
                orderData.add(fieldValue);
            }
            orderDataList.add(orderData);
        }

        // 数据导入
        return batchImport(table, orderDataList);
    }

    /**
     * 将数据导入 ClickHouse（默认按类中字段的定义顺序导入数据）
     *
     * @param table    数据导入目标表
     * @param dataList 待导入数据集
     */
    public long batchImport(String table, List<List<Object>> dataList) throws Exception {
        Objects.requireNonNull(table, "table");
        Objects.requireNonNull(dataList, "dataList");

        // 1. 创建临时文件
        String fileName = table + "_" + System.currentTimeMillis() + "_" + RandomUtil.randomString(5);
        File file = File.createTempFile(fileName, ".csv");

        try {
            // 2. 使用EasyExcel将数据写入临时文件
            //log.info("------------------>> 数据写入临时文件开始, filePath: {}", file.getAbsolutePath());
            ExcelWriter excelWriter = EasyExcel.write(file)
                    .excelType(ExcelTypeEnum.CSV)
                    .charset(StandardCharsets.UTF_8)
                    .build();
            //添加TimestampStringConverter到Map中
            TimestampStringConverter converter = new TimestampStringConverter();
            excelWriter.writeContext().currentWriteHolder().converterMap().put(ConverterKeyBuild.buildKey(converter.supportJavaTypeKey()),converter);
            excelWriter.writeContext().currentWriteHolder().converterMap().put(ConverterKeyBuild.buildKey(converter.supportJavaTypeKey(), converter.supportExcelTypeKey()),converter);
            WriteSheet writeSheet = EasyExcel.writerSheet().build();
            excelWriter.write(dataList, writeSheet);
            excelWriter.finish();
            log.info("------------------>> 数据写入临时文件成功, filePath: {}", file.getAbsolutePath());

            try {
                // 3. 将文件导入ClickHouse
                return batchImport(table, file);
            } catch (Exception e){
                e.printStackTrace();
            }
        } catch (Exception e){
            e.printStackTrace();
        } finally {
            try {
                // 4. 删除临时文件
                file.delete();
                log.info("------------------>>删除临时文件成功");
            } catch (Exception e) {
                log.error("删除临时文件失败 --> ", e);
            }
        }
        return 0;
    }

    /**
     * 将csv文件导入 ClickHouse
     *
     * @param table   数据导入目标表
     * @param csvFile 待导入数据集csv文件
     */
    public long batchImport(String table, File csvFile) throws Exception {
        return batchImport(table, csvFile, ClickHouseFormat.CSV);
    }

    /**
     * 将指定文件导入 ClickHouse
     * @param table  数据导入目标表
     * @param file   待导入数据文件
     * @param format 待导入数据文件格式
     */
    public long batchImport(String table, File file, ClickHouseFormat format) throws Exception {
        Objects.requireNonNull(table, "table");
        Objects.requireNonNull(file, "file");
        String[] hosts = clickHouseProperties.getHost().split(",");
        String host;
        if(hosts.length == 1){
            host = hosts[0].split(":")[0];
        } else {
            List<String> hostList = new ArrayList<>();
            RoundRobinLoadBalancer loadBalancer = new RoundRobinLoadBalancer(table);
            for (int i = 0; i < hosts.length; i++) {
                hostList.add(hosts[i].split(":")[0]);
            }
            loadBalancer.addService(hostList);
            host = loadBalancer.getNextService(table);
        }
        ClickHouseNode.Builder builder = ClickHouseNode.builder()
                .cluster(clickHouseProperties.getCluster())
                .host(host)
                .port(ClickHouseProtocol.HTTP)
                .database(clickHouseProperties.getDatabase())
                .addOption(ClickHouseClientOption.MAX_EXECUTION_TIME.getKey(), String.valueOf(30 * 1000))
                .addOption(ClickHouseClientOption.SOCKET_TIMEOUT.getKey(), String.valueOf(30 * 1000))
                .addOption(ClickHouseClientOption.CONNECTION_TIMEOUT.getKey(), String.valueOf(60 * 1000));

        // 认证信息处理
        if (StrUtil.isNotBlank(clickHouseProperties.getUsername()) && StrUtil.isNotBlank(clickHouseProperties.getPassword())) {
            ClickHouseCredentials credentials = ClickHouseCredentials.fromUserAndPassword(clickHouseProperties.getUsername(), clickHouseProperties.getPassword());
            builder.credentials(credentials);
        }
        ClickHouseNode clickHouseNode = builder.build();
        // Create a CSV file reference
        ClickHouseFile clickHouseFile = ClickHouseFile.of(file, ClickHouseCompression.NONE, 0, format);
        // 将文件导入ClickHouse
        ClickHouseResponseSummary summary = ClickHouseClient.load(clickHouseNode, table, clickHouseFile).get();
        log.info("------------------>> clickHouse import data success.");
        RedisUtil.Set.clear(table);
        long rows = summary.getReadRows();
        return rows;
    }
}
