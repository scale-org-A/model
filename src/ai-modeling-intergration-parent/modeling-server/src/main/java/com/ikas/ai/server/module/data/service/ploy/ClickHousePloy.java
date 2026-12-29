package com.ikas.ai.server.module.data.service.ploy;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.common.utils.JdbcUtils;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.server.module.data.constants.DataSetConstants;
import com.ikas.ai.server.module.data.entity.DatasourceConfig;
import com.ikas.ai.server.module.data.enums.CHDataTypeEnum;
import com.ikas.ai.server.module.data.enums.DataSetSyncTypeEnum;
import com.ikas.ai.server.module.data.enums.DataSourceTypeEnum;
import com.ikas.ai.server.module.flow.enums.HandleType;
import com.ikas.ai.server.module.flow.model.ReSaveParam;
import com.ikas.ai.task.Task;
import com.ikas.ai.task.TaskHelper;
import com.ikas.ai.utils.AppContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.sql.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @Description: clickhouse数据源实现
 * @Author: qi.yilai
 * @Date: 2023/8/2 13:45
 * @Version: 1.0.0
 **/
@Slf4j
@Component
public class ClickHousePloy implements DsPloy{

    private final Integer PAGE_SIZE = 20000;
    /**
     * clickhouse列可能允许为空，eg : Nullable(Float64)
     */
    private static Pattern COLUMN_TYPE_PATTERN = Pattern.compile("Nullable\\((.+)\\)");
    /**
     * 匹配精度的正则表达式
     */
    private static Pattern COLUMN_PRECISION_PATTERN = Pattern.compile("(.+)\\(.+\\)");

    @Override
    public DataSourceTypeEnum key() {
        return DataSourceTypeEnum.CLICK_HOUSE;
    }

    /**
     * 创建clickhouse数据源
     *
     * @param config
     * @return
     */
    private Connection getConnection(DatasourceConfig config) throws SQLException {
        String url = "jdbc:clickhouse://" + config.getHost()  +"/" + config.getDbName();
        Connection conn = DriverManager.getConnection(url, config.getUserName(), config.getPassword());
        return conn;
    }

    @Override
    public Boolean test(DatasourceConfig config) {
        try {
            return Objects.nonNull(getConnection(config));
        } catch (SQLException e) {
            log.error("ClickHousePloy test failure", e);
        }
        return false;
    }

    @Override
    public String url(DatasourceConfig config) {
        return "jdbc:clickhouse://" + config.getHost()  +"/" + config.getDbName();
    }

    @Override
    public List<String> columns(DatasourceConfig config) {
        List<String> columns = Lists.newArrayList();
        Connection connection;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            connection = getConnection(config);
        } catch (SQLException e) {
            log.error("ClickHousePloy create connection failure", e);
            throw new BusinessException("连接clickhouses失败");
        }
        try {
            preparedStatement = connection.prepareStatement("DESC " + config.getDbTable());
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                String column = resultSet.getString("name");
                columns.add(matcherColumnType(column));
            }
        } catch (SQLException e) {
            log.error("ClickHousePloy execute query failure", e);
        } finally {
            close(connection, preparedStatement ,resultSet);
        }
        return columns;
    }

    private String matcherColumnType(String columnName) {
        Matcher matcher = COLUMN_TYPE_PATTERN.matcher(columnName);
        if (matcher.matches()) {
            columnName = matcher.group(1);
        }
        matcher = COLUMN_PRECISION_PATTERN.matcher(columnName);
        if (matcher.matches()) {
            return matcher.group(1);
        } else {
            return columnName;
        }
    }

    private boolean isNullable(String columnName) {
        Matcher matcher = COLUMN_TYPE_PATTERN.matcher(columnName);
        return matcher.matches();
    }

    @Override
    public LinkedHashMap<String, CHDataTypeEnum> columnsType(DatasourceConfig config) {
        LinkedHashMap<String, CHDataTypeEnum> types = Maps.newLinkedHashMap();
        Connection connection;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            connection = getConnection(config);
        } catch (SQLException e) {
            log.error("ClickHousePloy create connection failure", e);
            throw new BusinessException("连接clickhouses失败");
        }
        try {
            preparedStatement = connection.prepareStatement("DESC " + config.getDbTable());
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                String column = resultSet.getString("type");
                types.put(resultSet.getString("name"), CHDataTypeEnum.valueOf(matcherColumnType(column)));
            }
        } catch (SQLException e) {
            log.error("ClickHousePloy execute query failure", e);
        } finally {
            close(connection, preparedStatement, resultSet);
        }
        return types;
    }

    @Override
    public LinkedHashMap<String, Boolean> columnNullable(DatasourceConfig config) {
        LinkedHashMap<String, Boolean> nullableMap = Maps.newLinkedHashMap();
        Connection connection;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            connection = getConnection(config);
        } catch (SQLException e) {
            log.error("ClickHousePloy create connection failure", e);
            throw new BusinessException("连接clickhouses失败");
        }
        try {
            preparedStatement = connection.prepareStatement("DESC " + config.getDbTable());
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                String column = resultSet.getString("type");
                nullableMap.put(resultSet.getString("name"), isNullable(column));
            }
        } catch (SQLException e) {
            log.error("ClickHousePloy execute query failure", e);
        } finally {
            close(connection, preparedStatement, resultSet);
        }
        return nullableMap;
    }

    @Override
    public void copy(DatasourceConfig config, BiPredicate<JSONArray, Long> ifToNext, BiConsumer<DatasourceConfig, Long> done, Integer type) {
        String tableName = config.getDbTable();
        Connection connection;
        try {
            connection = getConnection(config);
        } catch (SQLException e) {
            log.error("ClickHousePloy create connection failure", e);
            throw new BusinessException("连接clickhouses失败");
        }
        // 复制数据
        Long count = JdbcUtils.count(connection, String.format(JdbcUtils.SQL_COUNT, tableName));
        if (count <= 0L) {
            throw new BusinessException("数据源中无数据");
        }
        AtomicLong atomicLong = new AtomicLong(1);
        long index = 0;
        if (type == DataSetSyncTypeEnum.GOON.getType()) {
            Long total = RedisUtil.get(String.format(DataSetConstants.CLICKHOUSE_MAX_ID_COLLECTION, config.getCollectionName()));
            total = (total == null) ? 0 : total;
            if (count.longValue() == total.longValue()) {
                Optional.ofNullable(done).ifPresent(d -> d.accept(config, count));
                return;
            }
            index = total / PAGE_SIZE;
            atomicLong.set(atomicLong.get() + total);
        }
        Long page = count / PAGE_SIZE + (count % PAGE_SIZE == 0 ? 0 : 1);
        try {
            for (; index < page; index++) {
                long start = index * PAGE_SIZE;
                long limit = PAGE_SIZE;
                List<JSONObject> dataList = JdbcUtils.queryNoCloseConnection(connection, String.format(JdbcUtils.SQL_QUERY, tableName, start, limit), JSONObject.class);
                dataList.stream().forEach(p -> {
                    p.put(DataSetConstants.ID, atomicLong.getAndIncrement());
                });
                ifToNext.test(new JSONArray((List)dataList), atomicLong.get() - 1);
            }
        } finally {
            close(connection, null, null);
        }
        Optional.ofNullable(done).ifPresent(d -> d.accept(config, atomicLong.get() - 1));
    }

    //多线程处理
    @Override
    public void parallelCopy(ReSaveParam reSaveParam, DatasourceConfig config, BiPredicate<JSONArray, Long> ifToNext, BiConsumer<DatasourceConfig, Long> done) {
        //本地数据集，直接从clickHouse中取数据
        AtomicLong atomicLong = new AtomicLong(1);
        String tableName = config.getDbTable();
        try (Connection connection = getConnection(config)){
            // 获取当前表数据总和
            long total = JdbcUtils.count(connection, String.format(JdbcUtils.SQL_COUNT, tableName));
            if (total < 1) {
                throw new BusinessException("数据源中无数据");
            }
            long index = 1;
            Long pageTotal = (total / PAGE_SIZE) + (total % PAGE_SIZE == 0 ? 0 : 1);

            // 获取cpu核心数
            //int numThreads = Runtime.getRuntime().availableProcessors();
            // 提交任务到线程池
            for (; index <= pageTotal; index++) {
                List<JSONObject> dataList = getResult(connection, tableName, index);
                Task task = () -> {
                    writeData(reSaveParam, dataList, atomicLong, ifToNext);
                };
                AppContextUtil.getBean(TaskHelper.class).doTask(task);
            }
            // 执行回调函数的逻辑
            Optional.ofNullable(done).ifPresent(d -> d.accept(config, total));
        } catch (SQLException e) {
            log.error("ClickHousePloy create connection failure", e);
            throw new BusinessException("连接clickhouses失败");
        }
    }

    private void writeData(ReSaveParam reSaveParam, List<JSONObject> dataList, AtomicLong atomicLong, BiPredicate<JSONArray, Long> ifToNext) {
        dataList = handleData(reSaveParam, dataList);
        dataList.stream().forEach(p -> {
            p.put(DataSetConstants.ID, atomicLong.getAndIncrement());
        });
        // 判断是否需要继续下一页
        ifToNext.test(new JSONArray((List)dataList), atomicLong.get() - 1);
    }

    //从数据库中获取数据
    private List<JSONObject> getResult(Connection connection, String tableName, long pageNum){
        long start = (pageNum - 1) * PAGE_SIZE;
        long limit = PAGE_SIZE;
        List<JSONObject> dataList = JdbcUtils.queryNoCloseConnection(connection, String.format(JdbcUtils.SQL_QUERY, tableName, start, limit), JSONObject.class);
        return dataList;
    }

    private void close(Connection connection, PreparedStatement preparedStatement, ResultSet resultSet) {
        if (Objects.nonNull(preparedStatement)) {
            try {
                preparedStatement.close();
            } catch (SQLException e) {
                log.error("close preparedStatement error", e);
            }
        }
        if (Objects.nonNull(connection)) {
            try {
                connection.close();
            } catch (SQLException e) {
                log.error("close connection error", e);
            }
        }
        if (Objects.nonNull(resultSet)) {
            try {
                resultSet.close();
            } catch (SQLException e) {
                log.error("close resultSet error", e);
            }
        }
    }
}
