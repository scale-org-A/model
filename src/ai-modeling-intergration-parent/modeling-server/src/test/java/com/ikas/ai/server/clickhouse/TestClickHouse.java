package com.ikas.ai.server.clickhouse;

import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @Description: 测试clickhouse
 * @Author: qi.yilai
 * @Date: 2023/6/25 10:06
 * @Version: 1.0.0
 **/
@RunWith(SpringRunner.class)
@SpringBootTest
@Slf4j
public class TestClickHouse {

    @Autowired
    @Qualifier(value = "ClickHouseDataSource")
    private DataSource clickDataSource;

    /**
     * 创建本地表
     */
    @Test
    public void createLocalTable() throws SQLException {
        String table = "create table st_order_mt on cluster cluster_ai_model (\n" +
                "id UInt32,\n" +
                "sku_id String,\n" +
                "total_amount Decimal(16,2),\n" +
                "create_time Datetime\n" +
                ") engine=MergeTree()\n" +
                "primary key (id)\n" +
                "order by (id);\n";

        Connection connection = clickDataSource.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(table);
        preparedStatement.execute();
        log.info("创建表");
    }

    /**
     * 创建分布式表
     */
    @Test
    public void createDistributedTable() throws SQLException {
        String table = "create table st_order_mt_all on cluster cluster_ai_model\n" +
                " as st_order_mt engine = Distributed(cluster_ai_model, ai_model_dev, st_order_mt, toInt32((id-1)/10000));\n";
        Connection connection = clickDataSource.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(table);
        preparedStatement.execute();
        log.info("创建分布式表");
    }

    /**
     * 测试插入数据
     */
    @Test
    public void insertData() throws Exception {
        long start = System.currentTimeMillis();
        Connection connection = null;
        CountDownLatch countDownLatch = new CountDownLatch(100);
        try {
            connection = clickDataSource.getConnection();
            ExecutorService executorService = Executors.newFixedThreadPool(100);
            for (int i = 0; i < 100; i++) {
                int finalI = i;
                Connection finalConnection = connection;
                executorService.submit(() -> {
                    try {
                        insertData(finalConnection, finalI, countDownLatch);
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        countDownLatch.await();
        connection.close();
        log.info("初始化数据成功, 耗时：{}", (System.currentTimeMillis() - start)/1000) ;
    }

    private void insertData(Connection connection, int slot, CountDownLatch countDownLatch) throws SQLException {
        PreparedStatement preparedStatement = connection.prepareStatement("insert into st_order_mt_all values(?, ?, ?, ?)");
        int start = slot * 10000;
        for (int j = 0; j < 10000; j++) {
            preparedStatement.setInt(1, start + j + 1);
            preparedStatement.setInt(2, 100);
            preparedStatement.setBigDecimal(3, new BigDecimal(100));
            preparedStatement.setDate(4, new Date(System.currentTimeMillis()));
            preparedStatement.addBatch();
        }
        preparedStatement.executeBatch();
        preparedStatement.close();
        countDownLatch.countDown();
    }
}
