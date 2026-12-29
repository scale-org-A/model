package com.ikas.ai.resourcecenter.module.mete.handler.jdbc;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.db.Entity;
import cn.hutool.db.handler.EntityHandler;
import cn.hutool.db.handler.EntityListHandler;
import cn.hutool.db.handler.ValueListHandler;
import cn.hutool.db.sql.SqlExecutor;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.common.utils.DateTimeUtil;
import com.ikas.ai.resourcecenter.module.datasource.enums.JdbcTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.mete.enums.SourceStrategyEnum;
import com.ikas.ai.resourcecenter.module.mete.model.Mete;
import com.ikas.ai.resourcecenter.module.mete.model.dto.DataPointDataQueryDTO;
import com.ikas.ai.resourcecenter.module.mete.model.dto.DataPointOutQueryDTO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointDataVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointsDataVO;
import com.ikas.ai.resourcecenter.module.mete.utils.DataFilterUtil;
import com.ikas.ai.resourcecenter.module.mete.utils.DataPointUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @desc: Abstract Handler
 * @author: wx
 * @date: 2023/8/2 14:25
 * @version: V1.0
 */
@SuppressWarnings("all")
public abstract class AbstractDBHandler implements IJDBCSupportDBHandler {
    protected static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Value("${data.point.query.batch.size:5000}")
    protected int pageSize;

    @Override
    public DataPointDataVO query(Mete mete, DataSource dataSource, Connection conn, DataPointDataQueryDTO dto) {
        try {
            String sql = getQuerySQL(Collections.singletonList(mete), dataSource, dto);
            List<List<Object>> items;
            synchronized (conn) {
                items = SqlExecutor.query(conn, sql, new ValueListHandler());
            }
            DataPointDataVO vo = new DataPointDataVO();
            if (CollUtil.isNotEmpty(items)) {
                DataFilterUtil.filterData(vo, dto, items, dto.getSize() != null ? dto.getSize() : pageSize);
            }
            return vo;
        } catch (SQLException e) {
            throw new RuntimeException("查询测点数据异常", e);
        }
    }

    @Override
    public DataPointsDataVO query(List<Mete> metes, DataSource dataSource, Connection conn, DataPointDataQueryDTO dto) {
        try {
            String sql = getQuerySQL(metes, dataSource, dto);
            List<List<Object>> items;
            synchronized (conn) {
                items = SqlExecutor.query(conn, sql, new ValueListHandler());
            }
            DataPointsDataVO vo = new DataPointsDataVO();
            vo.setColumns(metes.size() + 1);
            if (CollUtil.isNotEmpty(items)) {
                int size = dto.getSize() != null ? dto.getSize() : pageSize;
                DataFilterUtil.filterData(vo, dto, items, size);
            } else {
                vo.setItems(Collections.emptyList());
                vo.setOffset(-1);
            }
            return vo;
        } catch (SQLException e) {
            throw new RuntimeException("查询测点数据异常", e);
        }
    }

    @Override
    public List<List<Object>> query(Mete mete, DataSource dataSource, Connection conn, DataPointOutQueryDTO dto) {
        checkMeteConfig(mete);
        Float hVal = DataFilterUtil.getHVal(mete);
        Float lVal = DataFilterUtil.getLVal(mete);
        String sql = getOutSQL(mete, dataSource, hVal, lVal, dto);
        List<List<Object>> items;
        try {
            synchronized (conn) {
                items = SqlExecutor.query(conn, sql, new ValueListHandler());
            }
            return items;
        } catch (SQLException e) {
            throw new RuntimeException("查询测点越界数据异常", e);
        }
    }

    /**
     * 获取jdbc 数据库的最新值
     *
     * @param mete
     * @param dataSource
     * @param connection
     * @param meteQueryDto
     * @return
     */
    @Override
    public Double getLastMeteValue(Mete mete, DataSource dataSource, Connection connection) {
        checkMeteConfig(mete);
        String column = mete.getSourcePoint();
        String tableName = getMappingTable(mete, dataSource);

        String sql = "select " + column + " from " + tableName + " order by " + mete.getTimeColumn() + " desc limit 1";
        try {
            Entity entity = SqlExecutor.query(connection, sql, new EntityHandler());
            if (entity == null) {
                return null;
            }
            return entity.getDouble(column);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Map<String, Object> getLatestMeteValue(Mete mete, DataSource dataSource, Connection connection, Long plantStationId) {
        checkMeteConfig(mete);
        String column = mete.getSourcePoint();
        String tableName = getMappingTable(mete, dataSource);
        String timeColumn = mete.getTimeColumn();
        String sql = "select " + timeColumn + "," + column + " from " + tableName + " order by " + timeColumn + " desc limit 1";
        try {
            Entity entity = SqlExecutor.query(connection, sql, new EntityHandler());
            if (entity == null) {
                return Collections.emptyMap();
            }
            Timestamp timestamp = entity.getTimestamp(timeColumn);
            Double aDouble = entity.getDouble(column);
            Map<String, Object> map = Maps.newHashMap();
            map.put(DateTimeUtil.getDateTimeString(timestamp), aDouble);
            return map;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Map<String, Object>> getMeteRealTimeData(Mete mete, DataSource dataSource, Connection connection, Long plantStationId) {
        checkMeteConfig(mete);
        List<Map<String, Object>> resultList = Lists.newArrayList();
        Map<String, Double> dataMap = new HashMap<>();
        String timeColumn = mete.getTimeColumn();
        String column = mete.getSourcePoint();
        String tableName = getMappingTable(mete, dataSource);
        String sql = "select " + timeColumn + "," + column + " from " + tableName + " where " + timeColumn + " between DATE_SUB(NOW(), INTERVAL 10 MINUTE) and NOW() order by " + timeColumn;
        try {
            LocalDateTime end = LocalDateTime.now();
            LocalDateTime start = end.minusMinutes(10);
            List<LocalDateTime> timeList = DateTimeUtil.generateSecondsBetween(start, end);
            List<String> timeStrList = timeList.stream().map(time -> time.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).collect(Collectors.toList());
            List<Entity> entitys = SqlExecutor.query(connection, sql, new EntityListHandler());
            for (Entity entity : entitys) {
                Timestamp timestamp = entity.getTimestamp(timeColumn);
                Double value = entity.getDouble(column);
                dataMap.put(DateTimeUtil.getDateTimeString(timestamp), value);
            }

            for (String timeStr : timeStrList) {
                Map<String, Object> map = new HashMap<>();
                map.put(timeStr, dataMap.getOrDefault(timeStr, null));
                resultList.add(map);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return resultList;
    }

    /**
     * 获取采样数据
     *
     * @param mete
     * @param dataSource
     * @param connection
     * @param startTime
     * @param endTime
     * @param time
     * @return
     */
    @Override
    public Map<String, JSONObject> getMeteSampleData(Mete mete, DataSource dataSource, Connection connection, String startTime, String endTime, Integer timeNum) {
        checkMeteConfig(mete);
        Map<String, JSONObject> dataMap = new LinkedHashMap<>();
        String timeColumn = mete.getTimeColumn();
        String column = mete.getSourcePoint();
        String tableName = getMappingTable(mete, dataSource);
        Date start = DateTimeUtil.getDate(startTime);
        Date end = DateTimeUtil.getDate(endTime);
        String sql = "select " + timeColumn + "," + column + " from " + tableName + " where " + timeColumn + " between " + start + " and " + end;
        if (timeNum != null) {
            sql += " and " + timeColumn + " % " + timeNum * 1000 + " = 0";
        }
        try {
            List<Entity> entitys = SqlExecutor.query(connection, sql, new EntityListHandler());
            for (int i=0; i < entitys.size(); i++) {
                Entity entity = entitys.get(i);
                Timestamp timestamp = entity.getTimestamp(timeColumn);
                Double value = entity.getDouble(column);
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("index", i);
                jsonObject.put("meteId", mete.getId());
                jsonObject.put("meteName", mete.getMeteName());
                jsonObject.put("meteValue", value);
                dataMap.put(DateTimeUtil.getDateTimeString(timestamp), jsonObject);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dataMap;
    }

    @Override
    public List<Timestamp> getTimeStampList(Mete mete, DataSource dataSource, Connection connection, LocalDateTime startTime, LocalDateTime endTime){
        List<Timestamp> timestamps = Lists.newArrayList();
        String timeColumn = mete.getTimeColumn();
        String tableName = getMappingTable(mete, dataSource);
        try (Statement stmt = connection.createStatement()) {
            long start = DateTimeUtil.localDate2Date(startTime).getTime();
            long end = DateTimeUtil.localDate2Date(endTime).getTime();
            String query = "SELECT DISTINCT " + timeColumn + " FROM " + tableName + " WHERE " + timeColumn + " BETWEEN " + start+ " AND  " + end;
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                Timestamp time = rs.getTimestamp(timeColumn);
                timestamps.add(time);
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return timestamps;
    }

    @Override
    public List<JSONObject> getMeteDataByTimestamp(Mete mete, DataSource dataSource, Connection connection, List<Timestamp> timestamps){
        List<JSONObject> list = Lists.newArrayList();
        String timeColumn = mete.getTimeColumn();
        String column = mete.getSourcePoint();
        String tableName = getMappingTable(mete, dataSource);
        try (Statement stmt = connection.createStatement()) {
            Timestamp maxTime = timestamps.stream().max(Comparator.naturalOrder()).get();
            Timestamp minTime = timestamps.stream().min(Comparator.naturalOrder()).get();
            StringBuilder query = new StringBuilder("SELECT " + timeColumn + ", " + column + " FROM " + tableName  + " WHERE  " + timeColumn + " between " + minTime.getTime() + " and " + maxTime.getTime());
            ResultSet rs = stmt.executeQuery(query.toString());
            while(rs.next()) {
                Timestamp timestamp = rs.getTimestamp(timeColumn);
                Object value = rs.getObject(column);
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("time", timestamp);
                jsonObject.put("meteId", mete.getId());
                jsonObject.put("meteName", mete.getMeteName());
                jsonObject.put("meteValue", value);
                list.add(jsonObject);
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public DataPointVO count(Mete mete, DataSource dataSource, Connection conn, LocalDateTime startTime, LocalDateTime endTime) {
        List<DataPointVO> list = count(Collections.singletonList(mete), dataSource, conn, startTime, endTime);
        if (CollUtil.isEmpty(list)) return null;
        return list.get(0);
    }

    @Override
    public List<DataPointVO> count(List<Mete> metes, DataSource dataSource, Connection conn, LocalDateTime startTime, LocalDateTime endTime) {
        checkMeteConfig(metes.get(0));
        StringBuilder sbf = new StringBuilder("SELECT COUNT(*) AS total");
        for (Mete mete : metes) {
            String code = mete.getMeteCode().toLowerCase();
            String column = getMappingColumn(mete, dataSource);
            sbf.append(", AVG(`").append(column).append("`) AS avg_").append(code);
            sbf.append(", MAX(`").append(column).append("`) AS max_").append(code);
            sbf.append(", MIN(`").append(column).append("`) AS min_").append(code);
            Float hVal = DataFilterUtil.getHVal(mete);
            Float lVal = DataFilterUtil.getLVal(mete);
            if (hVal == null && lVal == null) {
                sbf.append(", 0 AS out_").append(code);
            } else {
                sbf.append(", COUNT(CASE WHEN `");
                if (hVal != null) {
                    sbf.append(column).append("` > ").append(hVal);
                }
                if (lVal != null) {
                    if (hVal != null) {
                        sbf.append(" OR `").append(column).append("` < ").append(lVal);
                    } else {
                        sbf.append(column).append("` < ").append(lVal);
                    }
                }
                sbf.append(" THEN 1 ELSE NULL END) AS out_").append(code);
            }
        }
        sbf.append(" FROM ").append(getMappingTable(metes.get(0), dataSource));
        String timeColumn = "`" + metes.get(0).getTimeColumn() + "`";
        if (startTime != null) {
            sbf.append(" WHERE ").append(timeColumn).append(" >= '").append(startTime.format(FORMATTER)).append("'");
        }
        if (endTime != null) {
            if (startTime != null) {
                sbf.append(" AND ").append(timeColumn).append(" <= '").append(endTime.format(FORMATTER)).append("'");
            } else {
                sbf.append(" WHERE ").append(timeColumn).append(" <= '").append(endTime.format(FORMATTER)).append("'");
            }
        }

        try {
            Entity entity = SqlExecutor.query(conn, sbf.toString(), new EntityHandler());
            List<DataPointVO> list = new ArrayList<>(metes.size());
            if (entity == null) return list;
            for (Mete mete : metes) {
                list.add(trans(mete, dataSource, entity));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("统计测点数据异常", e);
        }
    }

    @Override
    public boolean checkDatasource(Mete mete, DataSource dataSource, Connection conn) {
        try {
            String table = getMappingTable(mete, dataSource);
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet column = metaData.getColumns(null, null, table, getMappingColumn(mete, dataSource));
            if (!column.next()) {
                return false;
            }
            column = metaData.getColumns(null, null, table, mete.getTimeColumn());
            return column.next();
        } catch (SQLException e) {
            return false;
        }
    }

    protected String getMappingColumn(Mete mete, DataSource dataSource) {
        return DataPointUtil.getDataColumn(mete);
    }

    protected String getMappingTable(Mete mete, DataSource dataSource) {
        return DataPointUtil.getTableName(mete);
    }

    protected DataPointVO trans(Mete mete, DataSource dataSource, Entity entity) {
        DataPointVO vo = new DataPointVO();
        BeanUtils.copyProperties(mete, vo);
        vo.setId(mete.getId());
        String code = mete.getMeteCode().toLowerCase();
        vo.setTotal(entity.getLong("total"));
        vo.setAvg(entity.getDouble("avg_" + code));
        vo.setMax(entity.getDouble("max_" + code));
        vo.setMin(entity.getDouble("min_" + code));
        vo.setOut(entity.getInt("out_" + code));
        return vo;
    }

    @SuppressWarnings("Duplicates")
    protected String getQuerySQL(List<Mete> metes, DataSource dataSource, DataPointDataQueryDTO dto) {
        Mete meteOne = metes.get(0);
        checkMeteConfig(meteOne);
        StringBuilder sbf = new StringBuilder();
        String timeColumn = "`" + meteOne.getTimeColumn() + "`";
        sbf.append("SELECT ").append(timeColumn);
        for (Mete mete : metes) {
            sbf.append(", `").append(getMappingColumn(mete, dataSource)).append("`");
        }
        sbf.append(" FROM ").append(getMappingTable(meteOne, dataSource));
        if (dto.getStartTime() != null) {
            sbf.append(" WHERE ").append(timeColumn).append(" >= '").append(dto.getStartTime().format(FORMATTER)).append("'");
        }
        if (dto.getEndTime() != null) {
            if (dto.getStartTime() != null) {
                sbf.append(" AND ").append(timeColumn).append(" <= '").append(dto.getEndTime().format(FORMATTER)).append("'");
            } else {
                sbf.append(" WHERE ").append(timeColumn).append(" <= '").append(dto.getEndTime().format(FORMATTER)).append("'");
            }
        }
        long offset = dto.getOffset();
        int size = pageSize;
        if (dto.getPage() != null && dto.getSize() != null) {
            offset = (dto.getPage() - 1) * dto.getSize();
            size = dto.getSize();
        }
        sbf.append(" ORDER BY ").append(timeColumn).append(" ASC LIMIT ").append(offset).append(", ").append(size);
        return sbf.toString();
    }

    protected String getOutSQL(Mete mete, DataSource dataSource, Float hVal, Float lVal, DataPointOutQueryDTO dto) {
        StringBuilder sbf = new StringBuilder();
        String timeColumn = "`" + mete.getTimeColumn() + "`";
        String dataColumn = "`" + getMappingColumn(mete, dataSource) + "`";
        sbf.append("SELECT ").append(timeColumn).append(", ").append(dataColumn);
        sbf.append(" FROM ").append(getMappingTable(mete, dataSource));
        sbf.append(" WHERE 1 = 1");
        if (hVal != null) {
            sbf.append(" AND (").append(dataColumn).append(" > ").append(hVal);
        }
        if (lVal != null) {
            if (hVal != null) {
                sbf.append(" OR ").append(dataColumn).append(" < ").append(lVal).append(")");
            } else {
                sbf.append(" AND ").append(dataColumn).append(" < ").append(lVal);
            }
        } else {
            sbf.append(")");
        }
        if (dto.getStartTime() != null) {
            sbf.append(" AND ").append(timeColumn).append(" >= '").append(dto.getStartTime().format(FORMATTER)).append("'");
        }
        if (dto.getEndTime() != null) {
            sbf.append(" AND ").append(timeColumn).append(" < '").append(dto.getEndTime().format(FORMATTER)).append("'");
        }

        if (mete.getSourceStrategy() == SourceStrategyEnum.TAG) {
            String tagField = mete.getTagField();
            sbf.append(" AND ").append(tagField).append(" = '").append(mete.getSourcePoint()).append("'");
        }

        int pageSize = dto.getSize();
        int offset = (dto.getPage() - 1) * pageSize;
        sbf.append(" ORDER BY ").append(timeColumn).append(" ASC LIMIT ").append(offset).append(", ").append(pageSize);
        return sbf.toString();
    }

    private void checkMeteConfig(Mete mete) {
        if (mete.getSourceStrategy() == SourceStrategyEnum.TAG && !support().equals(JdbcTypeEnum.TDEngine3.name())) {
            throw new RuntimeException("标签关联策略只支持TDEngine数据库: " + mete.getId());
        }
    }

}
