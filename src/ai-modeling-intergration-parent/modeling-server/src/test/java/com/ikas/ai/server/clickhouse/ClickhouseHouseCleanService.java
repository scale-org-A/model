package com.ikas.ai.server.clickhouse;

import com.google.common.collect.Lists;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.server.module.data.constants.DataSetConstants;
import com.ikas.ai.server.module.data.service.ClickHouseService;
import com.ikas.ai.server.module.flow.model.ModelProcNodeExec;
import com.ikas.ai.server.module.flow.service.ModelProcNodeExecService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Service;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @ClassName: ClickhouseHouseCleanService(clickhouse清除多余的表)
 * @description: 请输入描述
 * @author: qi.yilai
 * @create: 2025-05-20 16:58
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
public class ClickhouseHouseCleanService {

    @Autowired
    @Qualifier(value = "ClickHouseDataSource")
    private DataSource clickDataSource;

    @Resource
    private ClickHouseService clickHouseService;

    @Resource
    private ModelProcNodeExecService modelProcNodeExecService;

    private static final Pattern PATTERN = Pattern.compile("^(.*)_(\\d+)_(\\d+)_(\\d+)_all$");

    private static final String SQL = "SELECT name FROM system.tables WHERE database='ai_model_dev'";


    /**
     * 获取所有需要保留的表
     * @return
     */
    private List<String> keepCollections() {
        List<ModelProcNodeExec> execs = modelProcNodeExecService.getAllModelProcNodeExecForModel();
        List<String> collections = execs.stream().flatMap(t -> {
            String tables = t.getResultCollections();
            if (StringUtils.isNotEmpty(tables)) {
                return Stream.of(tables.split(","));
            } else {
                return Stream.empty();
            }
        }).distinct().collect(Collectors.toList());
        return collections;
    }

    @Test
    public void clean() throws SQLException {
        // 获取所有clickhouse表
        List<String> clickhouseTables = Lists.newArrayList();
        Connection connection = clickDataSource.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(SQL);
        ResultSet resultSet = preparedStatement.executeQuery();
        while (resultSet.next()) {
            String tableName = resultSet.getString("name");
            if (!tableName.endsWith("_all")) {
                continue;
            }
            clickhouseTables.add(tableName);
        }
        clickhouseTables = clickhouseTables.stream().filter(t -> {
            Matcher matcher = PATTERN.matcher(t);
            if (matcher.matches()) {
                return true;
            } else {
                log.error("表名{}不符合删除条件", t);
                return false;
            }
        }).collect(Collectors.toList());

        List<String> keepCollections = keepCollections();

        clickhouseTables.forEach(collection -> {
            if (keepCollections.contains(collection)) {
                log.error("表名{}需要保留，不符合删除条件", collection);
            } else {
                clickHouseService.dropTable(collection, DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
                String columnsKey = String.format(DataSetConstants.DATASET_CLICKHOUSE_COLUMNS, collection);
                String countKey = String.format(DataSetConstants.CLICKHOUSE_MAX_ID_COLLECTION, collection);
                RedisUtil.del(columnsKey, countKey);
                log.info("删除分布式表{}成功", collection);
                int slot = collection.indexOf(DataSetConstants.DISTRIBUTE_TABLE_NAME_SUFFIX);
                if (slot > 0) {
                    String localTable = collection.substring(0, slot);
                    clickHouseService.dropTable(localTable, DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
                    log.info("删除分本地表{}成功", localTable);
                }
            }
        });
        log.info("清理完成");
    }
}