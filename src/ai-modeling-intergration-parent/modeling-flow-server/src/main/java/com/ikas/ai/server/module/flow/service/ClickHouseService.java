package com.ikas.ai.server.module.flow.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.server.module.flow.clickHouseDao.ClickhouseDAO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Description: 操作clickhouse Service
 * @Author: qi.yilai
 * @Date: 2023/8/2 16:46
 * @Version: 1.0.0
 **/

@Service
@Slf4j
public class ClickHouseService {

    protected static final String BATCH_INSERT_SQL = "INSERT INTO %s(%s) VALUES(%s)";

    @Resource
    private ClickhouseDAO clickhouseDAO;

    @Autowired
    @Qualifier(value = "ClickHouseDataSource")
    private DataSource clickDataSource;

    /**
     * 检查表是否存在
     *
     * @param tableName
     * @return
     */
    public boolean checkIfExistsTable(String tableName) {
        try {
            return clickhouseDAO.checkIfExistsTable(tableName) == 1;
        } catch (Exception e){
            e.printStackTrace();
            throw new BusinessException("未查询到数据源表["+tableName+"]");
        }
    }

    /**
     * 删除表
     *
     * @param tableName
     * @param clusterName
     */
    public void dropTable(String tableName, String clusterName) {
        clickhouseDAO.dropTable(tableName, clusterName);
    }

    /**
     * 使用字符串批量插入数据
     *
     * @param tableName
     * @param values
     * @return
     */
    public int insertValues(String tableName, String values) {
        return clickhouseDAO.insertValues(tableName, values);
    }

    /**
     * 通过jsonarray, 实现动态表，动态字段批量插入
     *
     * @param tableName
     * @param columns
     * @param list
     * @return
     */
    public int batchInsert(String tableName, List<String> columns, JSONArray list) {
        long start =System.currentTimeMillis();
        clickhouseDAO.batchInsert(tableName, columns, list);
        long end =System.currentTimeMillis();
        log.info("batchInsert, 耗时={}, 字段数量={}", end - start, columns.size() * list.size());
        return list.size();
    }

    /**
     * 通过有序集合，实现动态表，动态字段批量插入（适合超大批量数据）
     *
     * @param tableName
     * @param columns
     * @param list
     * @return
     */
    public int batchInsertList(String tableName, List<String> columns, List<List> list) {
        long start = System.currentTimeMillis();
        clickhouseDAO.batchInsertList(tableName, columns, list);
        long end =System.currentTimeMillis();
        log.info("batchInsertList, 耗时={}, 字段数量={}", end - start, columns.size() * list.size());
        return list.size();
    }

    //获取连接
    public Connection getConnection() throws Exception{
        Connection connection = clickDataSource.getConnection();
        return connection;
    }

    /**
     * 使用jdbc插入数据
     */
    public int insertDataForJdbc(String tableName, List<String> columns, JSONArray list) {
        long start =System.currentTimeMillis();
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        String insertSql = createInsertSql(tableName, columns);

        try {
            connection = getConnection();
            preparedStatement = connection.prepareStatement(insertSql);
            insertData(preparedStatement, columns, list);
        } catch (Exception e) {
            log.error("insertDataForJdbc failure", e);
            throw new BusinessException(String.format("批量插入%s失败, cause=%s", tableName, e.getMessage()));
        } finally {
            try {
                if (Objects.nonNull(preparedStatement)) {
                    preparedStatement.close();
                }
                if (Objects.nonNull(connection)) {
                    connection.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        long end =System.currentTimeMillis();
        log.info("batchInsertList, 耗时={}, 字段数量={}", end - start, columns.size() * list.size());
        return list.size();
    }

    private void insertData(PreparedStatement preparedStatement, List<String> columns, JSONArray list) throws SQLException {
        Map<Integer, String> indexColumnMap = Maps.newHashMap();
        for (int i = 0 ; i < columns.size(); i++) {
            indexColumnMap.put(i, columns.get(i));
        }

        for (int i = 0; i < list.size(); i++) {
            JSONObject jsonObject = list.getJSONObject(i);
            for (int j = 0 ; j < columns.size(); j++) {
                String column = indexColumnMap.get(j);
                preparedStatement.setObject(j + 1, jsonObject.get(column));
            }
            preparedStatement.addBatch();
        }
        preparedStatement.executeBatch();
    }

    private String createInsertSql(String tableName, List<String> columns) {
        List<String> newColumnList = columns.stream().map(column -> "`" + column + "`").collect(Collectors.toList());
        String columnString = String.join(",", newColumnList);
        StringBuffer valuePlaceHolder = new StringBuffer();
        for (int i = 0; i < columns.size() - 1; i++) {
            valuePlaceHolder.append("?, ");
        }
        valuePlaceHolder.append("?");
        return String.format(BATCH_INSERT_SQL, tableName, columnString, valuePlaceHolder.toString());
    }

    /**
     * 统计表的总量
     *
     * @param tableName
     * @return
     */
    public long count(String tableName) {
        return clickhouseDAO.count(tableName);
    }

    /**
     * 统计表的总量-多条件过程
     * @param tableName
     * @param param
     * @return
     */
    public long countTotal(String tableName, Map<String,Object> param) {
        return clickhouseDAO.countTotal(tableName, param);
    }

    /**
     * 动态查询表数据
     *
     * @param tableName
     * @param start
     * @param end
     * @return
     */
    public JSONArray selectData(String tableName, Long start, Long end) {
        List<HashMap<String, Object>> list = clickhouseDAO.selectData(tableName, start, end);
        if (CollectionUtil.isEmpty(list)) {
            return new JSONArray();
        } else {
            JSONArray jsonArray = new JSONArray();
            list.stream().forEach(map -> {
                jsonArray.add(new JSONObject(map));
            });
            return jsonArray;
        }
    }

    /**
     * 动态查询表数据
     *
     * @param tableName
     * @param columns
     * @param start
     * @param end
     * @return
     */
    public JSONArray selectDataByColumns(String tableName, List<String> columns, Long start, Long end) {
        List<HashMap<String, Object>> list = clickhouseDAO.selectDataByColumns(tableName, columns, start, end);
        if (CollectionUtil.isEmpty(list)) {
            return new JSONArray();
        } else {
            JSONArray jsonArray = new JSONArray();
            list.stream().forEach(map -> {
                jsonArray.add(new JSONObject(map));
            });
            return jsonArray;
        }
    }

    /**
     *  查询所有的数据
     *
     * @param tableName
     * @return
     */
    public JSONArray selectAllData(String tableName) {
        List<HashMap<String, Object>> list = clickhouseDAO.selectAllData(tableName);
        if (CollectionUtil.isEmpty(list)) {
            return new JSONArray();
        } else {
            JSONArray jsonArray = new JSONArray();
            list.stream().forEach(map -> {
                jsonArray.add(new JSONObject(map));
            });
            return jsonArray;
        }
    }

    /**
     * 获取clickhouse 表字段
     *
     * @param tableName
     * @return
     */
    public List<HashMap<String, String>> desc(String tableName) {
        return clickhouseDAO.desc(tableName);
    }
}
