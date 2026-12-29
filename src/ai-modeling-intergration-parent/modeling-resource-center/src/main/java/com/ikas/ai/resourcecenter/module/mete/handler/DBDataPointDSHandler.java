package com.ikas.ai.resourcecenter.module.mete.handler;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.JdbcTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.service.DataSourceService;
import com.ikas.ai.resourcecenter.module.datasource.util.CacheUtil;
import com.ikas.ai.resourcecenter.module.mete.handler.jdbc.IJDBCSupportDBHandler;
import com.ikas.ai.resourcecenter.module.mete.handler.nonjdbc.INonJDBCDBHandler;
import com.ikas.ai.resourcecenter.module.mete.model.Mete;
import com.ikas.ai.resourcecenter.module.mete.model.dto.DataPointDataQueryDTO;
import com.ikas.ai.resourcecenter.module.mete.model.dto.DataPointOutQueryDTO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointDataVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointsDataVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * @desc: 数据源 测点数据 Handler
 * @author: wx
 * @date: 2023/8/1 20:08
 * @version: V1.0
 */
@Component
@SuppressWarnings("all")
public class DBDataPointDSHandler implements DataPointDSHandler, ApplicationContextAware {
    private static final Logger logger = LoggerFactory.getLogger(DBDataPointDSHandler.class);

    @Autowired
    private DataSourceService dataSourceService;

    private final Map<String, IJDBCSupportDBHandler> jdbcDBHandlers = new HashMap<>();
    private final Map<String, INonJDBCDBHandler> nonJdbcDBHandlers = new HashMap<>();

    private DataPointDataVO queryDataPointData(Mete mete, DataSource dataSource, DataPointDataQueryDTO dto) {
        Long connCacheKey = dto.getConnCacheKey();
        if (connCacheKey == null) {
            connCacheKey = IdWorker.getId();
        }
        DataPointDataVO vo = callJdbcSupportDBHandler(dataSource, connCacheKey, (connection, handler) -> handler.query(mete, dataSource, connection, dto));
        vo.setConnCacheKey(connCacheKey);
        if (vo.getOffset() < 0) {
            CacheUtil.CONN_CACHE.invalidate(connCacheKey);
        }
        return vo;
    }

    @Override
    public DataPointDataVO query(Mete mete, DataSource dataSource, DataPointDataQueryDTO dto) {
        if (JdbcTypeEnum.getByName(dataSource.getSubType()).isSupportJDBC()) {
            DataPointDataVO dataPointDataVO = queryDataPointData(mete, dataSource, dto);
            return dataPointDataVO;
        }

        INonJDBCDBHandler handler = nonJdbcDBHandlers.get(dataSource.getSubType());
        if (handler == null) {
            throw new BusinessException("不支持的数据库类型：" + dataSource.getSubType());
        }
        return handler.handler(mete, dataSource, dto);
    }

    @Override
    public DataPointsDataVO query(List<Mete> metes, DataSource dataSource, DataPointDataQueryDTO dto) {
        if (JdbcTypeEnum.getByName(dataSource.getSubType()).isSupportJDBC()) {
            Long connCacheKey = dto.getConnCacheKey();
            if (connCacheKey == null) {
                connCacheKey = IdWorker.getId();
            }
            DataPointsDataVO vo = callJdbcSupportDBHandler(dataSource, connCacheKey, (connection, handler) -> handler.query(metes, dataSource, connection, dto));
            vo.setConnCacheKey(connCacheKey);
            if (vo.getOffset() < 0) {
                CacheUtil.CONN_CACHE.invalidate(connCacheKey);
            }
            return vo;
        }

        INonJDBCDBHandler handler = nonJdbcDBHandlers.get(dataSource.getSubType());
        if (handler == null) {
            throw new BusinessException("不支持的数据库类型：" + dataSource.getSubType());
        }
        return handler.handler(metes, dataSource, dto);
    }

    @Override
    public List<List<Object>> query(Mete mete, DataSource dataSource, DataPointOutQueryDTO dto) {
        if (JdbcTypeEnum.getByName(dataSource.getSubType()).isSupportJDBC()) {
            return callJdbcSupportDBHandler(dataSource, null, (connection, handler) -> handler.query(mete, dataSource, connection, dto));
        }

        INonJDBCDBHandler handler = nonJdbcDBHandlers.get(dataSource.getSubType());
        if (handler == null) {
            throw new BusinessException("不支持的数据库类型：" + dataSource.getSubType());
        }
        return handler.handler(mete, dataSource, dto);
    }

    /**
     * 获取测点数据最新值
     *
     * @param mete
     * @param dataSource
     * @return
     */
    @Override
    public Double getLastMeteValue(Mete mete, DataSource dataSource) {
        JdbcTypeEnum jdbcTypeEnum = JdbcTypeEnum.getByName(dataSource.getSubType());
        if (jdbcTypeEnum.isSupportJDBC()) {
            return callJdbcSupportDBHandler(dataSource, null, (connection, handler) -> handler.getLastMeteValue(mete, dataSource, connection));
        }
        return null;
    }

    @Override
    public Map<String, Object> getLatestMeteValue(Mete mete, DataSource dataSource, Long plantStationId) {
        JdbcTypeEnum jdbcTypeEnum = JdbcTypeEnum.getByName(dataSource.getSubType());
        if (jdbcTypeEnum.isSupportJDBC()) {
            return callJdbcSupportDBHandler(dataSource, null, (connection, handler) -> handler.getLatestMeteValue(mete, dataSource, connection, plantStationId));
        }
        return null;
    }

    /**
     * 获取测点最近十分钟数据
     *
     * @param mete
     * @param dataSource
     * @param plantStationId
     * @return
     */
    @Override
    public List<Map<String, Object>> getMeteRealTimeData(Mete mete, DataSource dataSource, Long plantStationId) {
        JdbcTypeEnum jdbcTypeEnum = JdbcTypeEnum.getByName(dataSource.getSubType());
        if (jdbcTypeEnum.isSupportJDBC()) {
            return callJdbcSupportDBHandler(dataSource, null, (connection, handler) -> handler.getMeteRealTimeData(mete, dataSource, connection, plantStationId));
        }
        return null;
    }

    @Override
    public Map<String, JSONObject> getMeteSampleData(Mete mete, DataSource dataSource, String startTime, String endTime, Integer time) {
        JdbcTypeEnum jdbcTypeEnum = JdbcTypeEnum.getByName(dataSource.getSubType());
        if (jdbcTypeEnum.isSupportJDBC()) {
            return callJdbcSupportDBHandler(dataSource, null, (connection, handler) -> handler.getMeteSampleData(mete, dataSource, connection, startTime, endTime, time));
        }
        return null;
    }

    @Override
    public List<Timestamp> getTimeStampList(Mete mete, LocalDateTime startTime, LocalDateTime endTime, DataSource dataSource){
        JdbcTypeEnum jdbcTypeEnum = JdbcTypeEnum.getByName(dataSource.getSubType());
        if (jdbcTypeEnum.isSupportJDBC()) {
            return callJdbcSupportDBHandler(dataSource, null, (connection, handler) -> handler.getTimeStampList(mete, dataSource, connection, startTime, endTime));
        }
        return null;
    }

    @Override
    public List<JSONObject> getMeteDataByTimestamp(Mete mete, List<Timestamp> timestamps, DataSource dataSource){
        JdbcTypeEnum jdbcTypeEnum = JdbcTypeEnum.getByName(dataSource.getSubType());
        if (jdbcTypeEnum.isSupportJDBC()) {
            return callJdbcSupportDBHandler(dataSource, null, (connection, handler) -> handler.getMeteDataByTimestamp(mete, dataSource, connection, timestamps));
        }
        return null;
    }

    @Override
    public DataPointVO count(Mete mete, DataSource dataSource, LocalDateTime startTime, LocalDateTime endTime) {
        if (JdbcTypeEnum.getByName(dataSource.getSubType()).isSupportJDBC()) {
            return callJdbcSupportDBHandler(dataSource, null, (connection, handler) -> handler.count(mete, dataSource, connection, startTime, endTime));
        }
        INonJDBCDBHandler handler = nonJdbcDBHandlers.get(dataSource.getSubType());
        if (handler == null) {
            throw new BusinessException("不支持的数据库类型：" + dataSource.getSubType());
        }
        return handler.count(mete, dataSource, startTime, endTime);
    }

    @Override
    public List<DataPointVO> count(List<Mete> metes, DataSource dataSource, LocalDateTime startTime, LocalDateTime endTime) {
        JdbcTypeEnum typeEnum = JdbcTypeEnum.getByName(dataSource.getSubType());
        if (typeEnum.isSupportJDBC()) {
            return callJdbcSupportDBHandler(dataSource, null, (connection, handler) -> handler.count(metes, dataSource, connection, startTime, endTime));
        }

        INonJDBCDBHandler handler = nonJdbcDBHandlers.get(dataSource.getSubType());
        if (handler == null) {
            throw new BusinessException("不支持的数据库类型：" + dataSource.getSubType());
        }
        return handler.count(metes, dataSource, startTime, endTime);
    }

    @Override
    public boolean checkDatasource(Mete mete, DataSource dataSource) {
        JdbcTypeEnum typeEnum = JdbcTypeEnum.getByName(dataSource.getSubType());
        if (typeEnum.isSupportJDBC()) {
            return callJdbcSupportDBHandler(dataSource, null, (connection, handler) -> handler.checkDatasource(mete, dataSource, connection));
        }
        return false;
    }

    @Override
    public DataSourceTypeEnum support() {
        return DataSourceTypeEnum.JDBC;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        Map<String, IJDBCSupportDBHandler> jdbcBeans = applicationContext.getBeansOfType(IJDBCSupportDBHandler.class);
        jdbcBeans.forEach((k, v) -> jdbcDBHandlers.put(v.support(), v));
        Map<String, INonJDBCDBHandler> nonJdbcBeans = applicationContext.getBeansOfType(INonJDBCDBHandler.class);
        nonJdbcBeans.forEach((k, v) -> nonJdbcDBHandlers.put(v.support(), v));
    }

    private Connection getConnection(DataSource dataSource, Long connCacheKey) {
        Connection conn;
        if (connCacheKey == null || (conn = CacheUtil.CONN_CACHE.getIfPresent(connCacheKey)) == null) {
            conn = createConn(dataSource, connCacheKey);
        }
        return conn;
    }

    private Connection createConn(DataSource dataSource, Long connCacheKey) {
        Connection connection = dataSourceService.getConnection(dataSource);
        if (connCacheKey != null) {
            CacheUtil.CONN_CACHE.put(connCacheKey, connection);
        }
        return connection;
    }

    private <T> T callJdbcSupportDBHandler(DataSource dataSource, Long connCacheKey, BiFunction<Connection, IJDBCSupportDBHandler, T> function) {
        Connection connection = null;
        try {
            connection = getConnection(dataSource, connCacheKey);
            IJDBCSupportDBHandler handler = jdbcDBHandlers.get(dataSource.getSubType());
            if (handler == null) {
                handler = jdbcDBHandlers.get("JDBC");
            }
            return function.apply(connection, handler);
        } finally {
            if (connCacheKey == null && connection != null) {
                try {
                    if (!connection.isClosed()) {
                        connection.close();
                    }
                } catch (SQLException e) {
                    logger.error("关闭数据源连接异常", e);
                }
            }
        }
    }
}
