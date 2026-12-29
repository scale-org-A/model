package com.ikas.ai.resourcecenter.module.mete.handler.jdbc;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.db.Entity;
import cn.hutool.db.handler.EntityHandler;
import cn.hutool.db.handler.EntityListHandler;
import cn.hutool.db.handler.ValueListHandler;
import cn.hutool.db.sql.SqlExecutor;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.common.utils.DateTimeUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.datasource.enums.JdbcTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.mete.enums.SourceStrategyEnum;
import com.ikas.ai.resourcecenter.module.mete.model.Mete;
import com.ikas.ai.resourcecenter.module.mete.model.dto.DataPointDataQueryDTO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointDataVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointsDataVO;
import com.ikas.ai.resourcecenter.module.mete.utils.DataFilterUtil;
import com.ikas.ai.resourcecenter.module.mete.utils.DataPointUtil;
import com.ikas.ai.resourcecenter.utils.ConstUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @desc: TDEngine 数据库 Handler
 * @author: wx
 * @date: 2023/8/3 9:49
 * @version: V1.0
 */
@SuppressWarnings("Duplicates")
@Component
public class TDEngineDBHandler extends AbstractDBHandler {

    @Override
    public String support() {
        return JdbcTypeEnum.TDEngine3.name();
    }

    @Override
    public DataPointDataVO query(Mete mete, DataSource dataSource, Connection conn, DataPointDataQueryDTO dto) {
        List<List<Object>> items;
        // 总时间/采样量=时间间隔
        long secondCount = dto.getEndTime().toEpochSecond(ZoneOffset.of("+8")) - dto.getStartTime().toEpochSecond(ZoneOffset.of("+8"));
//        DataPointVO count = count(mete, dataSource, conn, dto.getStartTime(), dto.getEndTime());
//        Long total = count.getTotal();
        int interval = 1;
        // 如果时间跨度内的时间秒数比采样量大，才需要降采样
        if (dto.getSamplingCount() != null && secondCount > dto.getSamplingCount()) {
            interval = (int) (secondCount / dto.getSamplingCount());
        }
        dto.setInterval(interval);
        if (mete.getSourceStrategy() == SourceStrategyEnum.TAG) {
            items = queryByTagType(mete, conn, dto, null);
        } else {
            String sql = getQuerySQL(mete, dto, null);
            try {
                synchronized (conn) {
                    items = SqlExecutor.query(conn, sql, new ValueListHandler());
                }
            } catch (SQLException e) {
                throw new RuntimeException("查询测点数据异常", e);
            }
        }
        DataPointDataVO vo = new DataPointDataVO();
        if (ObjectUtil.isEmpty(items)) {
            return vo;
        }
        String realStartTime = DataFilterUtil.object2TimeString(items.get(0).get(0));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime realTimeLDT = LocalDateTime.parse(realStartTime, formatter);
        long seconds = Math.abs(ChronoUnit.SECONDS.between(dto.getStartTime(), realTimeLDT));
        // 由于TDENGINE特性，查询出来的数据并不一定是按起始时间开始计算的时间窗口，所以需要手动调整时间列数据
        if (seconds > 0) {
            if (mete.getSourceStrategy() == SourceStrategyEnum.TAG) {
                items = queryByTagType(mete, conn, dto, seconds);
            } else {
                String sql = getQuerySQL(mete, dto, seconds);
                try {
                    synchronized (conn) {
                        items = SqlExecutor.query(conn, sql, new ValueListHandler());
                    }
                } catch (SQLException e) {
                    throw new RuntimeException("查询测点数据异常", e);
                }
            }
        }
        Map<Object, Object> map = new HashMap<>();
        for (List<Object> item : items) {
            map.put(item.get(0), item.get(1));
        }
        vo.setResult(map);
        vo.setInterval(interval);
        return vo;
    }

    @Override
    public DataPointsDataVO query(List<Mete> metes, DataSource dataSource, Connection conn, DataPointDataQueryDTO dto) {
        if (metes.get(0).getSourceStrategy() == SourceStrategyEnum.TAG) {
            // 用于保证多测点数据对齐
            if (dto.getInterval() == null) {
                dto.setInterval(1);
            }
            List<List<Object>> items = new ArrayList<>();
            for (int i = 0; i < metes.size(); i++) {
                List<List<Object>> list = queryByTagType(metes.get(i), conn, dto, null);
                if (i == 0) {
                    for (List<Object> item : list) {
                        List<Object> cols = new ArrayList<>(metes.size() + 1);
                        cols.add(DataFilterUtil.object2TimeString(item.get(0)));
                        cols.add(item.get(1));
                        items.add(cols);
                    }
                } else {
                    for (int j = 0; j < list.size(); j++) {
                        List<Object> item = list.get(j);
                        List<Object> cols = items.get(j);
                        cols.add(item.get(1));
                    }
                }
            }
            DataPointsDataVO vo = new DataPointsDataVO();
            vo.setColumns(metes.size() + 1);
            if (CollUtil.isNotEmpty(items)) {
                vo.setItems(items);
                int size = dto.getSize() != null ? dto.getSize() : pageSize;
                if (items.size() < size) {
                    vo.setOffset(-1);
                } else {
                    vo.setOffset(dto.getOffset() + size);
                }
            } else {
                vo.setItems(Collections.emptyList());
                vo.setOffset(-1);
            }
            return vo;
        } else {
            return super.query(metes, dataSource, conn, dto);
        }
    }

    /**
     * 获取TD测点数据最新值--不带时间
     *
     * @param mete
     * @param dataSource
     * @param connection
     * @return
     */
    @Override
    public Double getLastMeteValue(Mete mete, DataSource dataSource, Connection connection) {
        String sourcePoint = mete.getSourcePoint();
        switch (mete.getSourceStrategy()) {
            case TABLE:
                String columnName = mete.getColumnName();
                try {
                    String sql = "select last_row(" + columnName + ") as mete_value from " + sourcePoint;
                    Entity entity = SqlExecutor.query(connection, sql, new EntityHandler());
                    Double entityDouble = entity.getDouble("mete_value");
                    return entityDouble;
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case TAG:
                String column = getMappingColumn(mete, dataSource);
                String tableName = getMappingTable(mete, dataSource);
                try {
                    String sql = "select last_row(" + column + ") as mete_value from " + tableName;
                    Entity entity = SqlExecutor.query(connection, sql, new EntityHandler());
                    Double entityDouble = entity.getDouble("mete_value");
                    return entityDouble;
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                break;
            case COL:
                String tableName1 = getMappingTable(mete, dataSource);
                try {
                    String sql = "select last_row(" + sourcePoint + ") as mete_value from " + tableName1;
                    Entity entity = SqlExecutor.query(connection, sql, new EntityHandler());
                    Double entityDouble = entity.getDouble("mete_value");
                    return entityDouble;
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            default:
                throw new BusinessException("参数不合法");
        }
        return null;
    }

    /**
     * 获取测点最新值--带时间
     *
     * @param mete
     * @param dataSource
     * @param connection
     * @param plantStationId
     * @return
     */
    @Override
    public Map<String, Object> getLatestMeteValue(Mete mete, DataSource dataSource, Connection connection, Long plantStationId) {
        Map<String, Object> map = Maps.newHashMap();
        String sourcePoint = mete.getSourcePoint();
        String timeColumn = mete.getTimeColumn();
        switch (mete.getSourceStrategy()) {
            case TABLE:
                String columnName = mete.getColumnName();
                try {
                    String sql = "select last_row(" + timeColumn + "," + columnName + ") from " + sourcePoint;
                    Entity entity = SqlExecutor.query(connection, sql, new EntityHandler());
                    if (entity != null) {
                        Timestamp timestamp = entity.getTimestamp("last_row(" + timeColumn.toLowerCase() + ")");
                        Double entityDouble = entity.getDouble("last_row(" + columnName.toLowerCase() + ")");
                        map.put(DateTimeUtil.getDateTimeString(timestamp), entityDouble);
                    }
                    return map;
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case TAG:
                String column = getMappingColumn(mete, dataSource);
                String tableName = getMappingTable(mete, dataSource);
                try {
                    String sql = "select last_row(" + timeColumn + "," + column + ") from " + tableName+ " where LOWER(gn) = ?";
                    PreparedStatement statement = connection.prepareStatement(sql);
                    statement.setString(1, sourcePoint.toLowerCase());
                    try (ResultSet rs = statement.executeQuery()) {
                        if (rs.next()) {
                            // 获取结果
                            Timestamp timestamp = rs.getTimestamp("last_row(" + timeColumn.toLowerCase() + ")");
                            Double value = rs.getDouble("last_row(" + column.toLowerCase() + ")");
                            // 将时间戳转换为字符串并存入 map
                            if (timestamp != null && value != null) {
                                map.put(DateTimeUtil.getDateTimeString(timestamp), value);
                            }
                        }
                    }
                    return map;
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                break;
            case COL:
                String tableName1 = getMappingTable(mete, dataSource);
                try {
                    String sql = "select last_row(" + timeColumn + "," + sourcePoint + ") from " + tableName1;
                    Entity entity = SqlExecutor.query(connection, sql, new EntityHandler());
                    if (entity != null) {
                        Timestamp timestamp = entity.getTimestamp("last_row(" + timeColumn.toLowerCase() + ")");
                        Double entityDouble = entity.getDouble("last_row(" + sourcePoint.toLowerCase() + ")");
                        map.put(DateTimeUtil.getDateTimeString(timestamp), entityDouble);
                    }
                    return map;
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
        }
        return null;
    }

    /**
     * 获取最近10分钟的数据 -- 按秒采样返回
     *
     * @param mete
     * @param dataSource
     * @param connection
     * @param plantStationId
     * @return
     */
    @Override
    public List<Map<String, Object>> getMeteRealTimeData(Mete mete, DataSource dataSource, Connection connection, Long plantStationId) {
        List<Map<String, Object>> list = Lists.newArrayList();
        Map<String, Object> dataMap = Maps.newHashMap();
        String sourcePoint = mete.getSourcePoint().toLowerCase();
        String timeColumn = mete.getTimeColumn().toLowerCase();
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusMinutes(10);
        List<LocalDateTime> timeList = DateTimeUtil.generateSecondsBetween(start, end);
        List<String> timeStrList = timeList.stream().map(time -> time.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).collect(Collectors.toList());
        switch (mete.getSourceStrategy()) {
            case TABLE:
                String columnName = mete.getColumnName();
                try {
                    String sql = "select " + timeColumn + "," + columnName + " from " + sourcePoint + " where " + timeColumn + " >= now - 10m";
                    List<Entity> entitys = SqlExecutor.query(connection, sql, new EntityListHandler());
                    for (Entity entity : entitys) {
                        Timestamp timestamp = entity.getTimestamp(timeColumn);
                        Double value = entity.getDouble(columnName);
                        dataMap.put(DateTimeUtil.getDateTimeString(timestamp), value);
                    }

                    for (String timeStr : timeStrList) {
                        Map<String, Object> map = new HashMap<>();
                        map.put(timeStr, dataMap.getOrDefault(timeStr, null));
                        list.add(map);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case TAG:
                String column = getMappingColumn(mete, dataSource).toLowerCase();
                String tableName = getMappingTable(mete, dataSource).toLowerCase();
                try {
                    String sql = "select " + timeColumn + "," + column + " from " + tableName + " where " + timeColumn + " >= now - 10m";
                    List<Entity> entitys = SqlExecutor.query(connection, sql, new EntityListHandler());
                    for (Entity entity : entitys) {
                        Timestamp timestamp = entity.getTimestamp(timeColumn);
                        Double value = entity.getDouble(column);
                        dataMap.put(DateTimeUtil.getDateTimeString(timestamp), value);
                    }

                    for (String timeStr : timeStrList) {
                        Map<String, Object> map = new HashMap<>();
                        map.put(timeStr, dataMap.getOrDefault(timeStr, null));
                        list.add(map);
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                break;
            case COL:
                String tableName1 = getMappingTable(mete, dataSource);
                try {
                    String sql = "select " + timeColumn + "," + sourcePoint + " from " + tableName1 + " where " + timeColumn + " >= now - 10m";
                    List<Entity> entitys = SqlExecutor.query(connection, sql, new EntityListHandler());
                    for (Entity entity : entitys) {
                        Timestamp timestamp = entity.getTimestamp(timeColumn);
                        Double value = entity.getDouble(sourcePoint);
                        dataMap.put(DateTimeUtil.getDateTimeString(timestamp), value);
                    }

                    for (String timeStr : timeStrList) {
                        Map<String, Object> map = new HashMap<>();
                        map.put(timeStr, dataMap.getOrDefault(timeStr, null));
                        list.add(map);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
        }
        return list;
    }

    /**
     * 获取采样数据
     *
     * @param mete
     * @param dataSource
     * @param connection
     * @param startTime
     * @param endTime
     * @param timeNum    采样间隔 单位s
     * @return
     */
    @Override
    public Map<String, JSONObject> getMeteSampleData(Mete mete, DataSource dataSource, Connection connection, String startTime, String endTime, Integer timeNum) {
        Map<String, JSONObject> dataMap = Maps.newLinkedHashMap();
        String sourcePoint = mete.getSourcePoint().toLowerCase();
        String timeColumn = mete.getTimeColumn().toLowerCase();
        long start = DateTimeUtil.getTimestamp(startTime).getTime();
        long end = DateTimeUtil.getTimestamp(endTime).getTime();
        switch (mete.getSourceStrategy()) {
            case TABLE:
                String columnName = mete.getColumnName();
                try {
                    String sql = "select " + timeColumn + ", " + columnName + " from " + sourcePoint + " where " + timeColumn + " between " + start + " and " + end + "ORDER BY " + timeColumn;
                    if (timeNum != null) {
                        sql = "select FIRST(`" + timeColumn + "`) AS " + timeColumn + ",  FIRST(`" + columnName + "`) AS " + columnName + " from " + sourcePoint + " where " + timeColumn + " between " + start + " and " + end;
                        sql += " INTERVAL(" + timeNum + "s) FILL(prev) ORDER BY " + timeColumn;
                    }
                    List<Entity> entitys = SqlExecutor.query(connection, sql, new EntityListHandler());
                    for (int i=0; i < entitys.size(); i++) {
                        Entity entity = entitys.get(i);
                        Timestamp timestamp = entity.getTimestamp(timeColumn);
                        Double value = entity.getDouble(columnName);
                        if (timestamp != null && value != null) {
                            JSONObject jsonObject = new JSONObject();
                            jsonObject.put("index", i);
                            jsonObject.put("meteId", mete.getId());
                            jsonObject.put("meteName", mete.getMeteName());
                            jsonObject.put("meteValue", value);
                            dataMap.put(DateTimeUtil.getDateTimeString(timestamp), jsonObject);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case TAG:
                String column = getMappingColumn(mete, dataSource).toLowerCase();
                String tableName = getMappingTable(mete, dataSource).toLowerCase();
                try {
                    String sql = "select " + column + " , " + timeColumn + " from " + tableName + " where " + timeColumn + " between " + start + " and " + end + "ORDER BY " + timeColumn;
                    if (timeNum != null) {
                        sql = "select FIRST(`" + column + "`) AS " + column + " , FIRST(`" + timeColumn + "`) AS " + timeColumn + " from " + tableName + " where " + timeColumn + " between " + start + " and " + end;
                        sql += " INTERVAL(" + timeNum + "s) FILL(prev) ORDER BY " + timeColumn;
                    }
                    List<Entity> entitys = SqlExecutor.query(connection, sql, new EntityListHandler());
                    for (int i=0; i < entitys.size(); i++) {
                        Entity entity = entitys.get(i);
                        Timestamp timestamp = entity.getTimestamp(timeColumn);
                        Double value = entity.getDouble(column);
                        if (timestamp != null && value != null) {
                            JSONObject jsonObject = new JSONObject();
                            jsonObject.put("index", i);
                            jsonObject.put("meteId", mete.getId());
                            jsonObject.put("meteName", mete.getMeteName());
                            jsonObject.put("meteValue", value);
                            dataMap.put(DateTimeUtil.getDateTimeString(timestamp), jsonObject);
                        }
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                break;
            case COL:
                String tableName1 = getMappingTable(mete, dataSource);
                try {
                    String sql = "select " + timeColumn + ", " + sourcePoint + " from " + tableName1 + " where " + timeColumn + " between " + start + " and " + end + "ORDER BY " + timeColumn;
                    if (timeNum != null) {
                        sql = "select FIRST(`" + timeColumn + "`) AS " + timeColumn + ", FIRST(`" + sourcePoint + "`) AS " + sourcePoint + " from " + tableName1 + " where " + timeColumn + " between " + start + " and " + end;
                        sql += " INTERVAL(" + timeNum + "s) FILL(prev) ORDER BY " + timeColumn;
                    }
                    List<Entity> entitys = SqlExecutor.query(connection, sql, new EntityListHandler());
                    for (int i=0; i < entitys.size(); i++) {
                        Entity entity = entitys.get(i);
                        Timestamp timestamp = entity.getTimestamp(timeColumn);
                        Double value = entity.getDouble(sourcePoint);
                        if (timestamp != null && value != null) {
                            JSONObject jsonObject = new JSONObject();
                            jsonObject.put("index", i);
                            jsonObject.put("meteId", mete.getId());
                            jsonObject.put("meteName", mete.getMeteName());
                            jsonObject.put("meteValue", value);
                            dataMap.put(DateTimeUtil.getDateTimeString(timestamp), jsonObject);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
        }
        return dataMap;
    }

    @Override
    public List<Timestamp> getTimeStampList(Mete mete, DataSource dataSource, Connection connection, LocalDateTime startTime, LocalDateTime endTime){
        List<Timestamp> timestamps = Lists.newArrayList();
        String sourcePoint = mete.getSourcePoint().toLowerCase();
        String timeColumn = mete.getTimeColumn().toLowerCase();
        String tableName = getMappingTable(mete, dataSource).toLowerCase();
        long start = DateTimeUtil.localDate2Date(startTime).getTime();
        long end = DateTimeUtil.localDate2Date(endTime).getTime();
        try {
            switch (mete.getSourceStrategy()) {
                case TABLE:
                    String sql = "SELECT " + timeColumn + " FROM " + sourcePoint + " WHERE 1=1 ";
                    if(start > 0){
                        sql += " AND " + timeColumn + " >= " + start;
                    }
                    if(end > 0){
                        sql += " AND  " + timeColumn +" <= " + end;
                    }
                    List<Entity> entitys = SqlExecutor.query(connection, sql, new EntityListHandler());
                    for (int i = 0; i < entitys.size(); i++) {
                        Entity entity = entitys.get(i);
                        timestamps.add(entity.getTimestamp(timeColumn));
                    }
                    break;
                case TAG:
                   /* String tag_sql = "select " + timeColumn + " from " + tableName + " where " + timeColumn + " between " + start + " and " + end;
                    List<Entity> entityList = SqlExecutor.query(connection, tag_sql, new EntityListHandler());
                    for (int i = 0; i < entityList.size(); i++) {
                        Entity entity = entityList.get(i);
                        timestamps.add(entity.getTimestamp(timeColumn));
                    }*/
                case COL:
                    String col_sql = "select " + timeColumn + " from " + tableName + " where 1=1 and LOWER(gn) = ? ";
                    if(start > 0){
                        col_sql += " AND " + timeColumn + " >= " + start;
                    }
                    if(end > 0){
                        col_sql += " AND  " + timeColumn +" <= " + end;
                    }
                    PreparedStatement pstmt = connection.prepareStatement(col_sql);
                    pstmt.setString(1, sourcePoint.toLowerCase());
                    ResultSet rs = pstmt.executeQuery();
                    while (rs.next()) {
                        Timestamp timestamp = rs.getTimestamp(timeColumn);
                        if (timestamp != null) {
                            timestamps.add(timestamp);
                        }
                    }
                    break;
            }
        } catch (Exception e){
            throw new BusinessException("获取时间集合出错, " + e.getMessage());
        }
        return timestamps;
    }

    @Override
    public List<JSONObject> getMeteDataByTimestamp(Mete mete, DataSource dataSource, Connection connection, List<Timestamp> timestamps){
        if (CollectionUtils.isEmpty(timestamps)) {
            return new ArrayList<>();
        }
        List<JSONObject> list = Lists.newArrayList();
        String timeColumn = mete.getTimeColumn().toLowerCase();
        String columnName = mete.getColumnName().toLowerCase();
        String tableName = getMappingTable(mete, dataSource).toLowerCase();
        try {
            Timestamp maxTime = timestamps.stream().max(Comparator.naturalOrder()).get();
            Timestamp minTime = timestamps.stream().min(Comparator.naturalOrder()).get();
            switch (mete.getSourceStrategy()) {
                case TABLE:
                    String sourcePoint = mete.getSourcePoint().toLowerCase();
                    String sql = "SELECT " + timeColumn + "," + columnName +" FROM " + sourcePoint + " WHERE " + timeColumn + " between " + minTime.getTime() + " and " + maxTime.getTime();
                    List<Entity> entityTabs = SqlExecutor.query(connection, sql, new EntityListHandler());
                    if(!CollectionUtil.isEmpty(entityTabs)){
                        for (int i = 0; i < entityTabs.size(); i++) {
                            Entity entity = entityTabs.get(i);
                            Timestamp timestamp = entity.getTimestamp(timeColumn);
                            Object value = entity.get(columnName);
                            JSONObject jsonObject = new JSONObject(true);
                            jsonObject.put("time", timestamp);
                            jsonObject.put("meteId", mete.getId());
                            jsonObject.put("meteName", mete.getMeteName());
                            jsonObject.put("meteValue", value);
                            list.add(jsonObject);
                        }
                    }
                    break;
                case TAG:
//                    String tag_sql = "select " + columnName + " from " + tableName + " where " + timeColumn + " = " + timestamp.getTime();
//                    Entity entityTag = SqlExecutor.query(connection, tag_sql, new EntityHandler());
                case COL:
                    String column = getMappingColumn(mete, dataSource).toLowerCase();
                    String col_sql = "select " + timeColumn + "," + column + " from " + tableName + " where " + timeColumn + " between " + minTime.getTime() + " and " + maxTime.getTime() + " and LOWER(gn) = ?";
                    PreparedStatement statement = connection.prepareStatement(col_sql);
                    statement.setString(1, mete.getSourcePoint().toLowerCase());
                    try (ResultSet rs = statement.executeQuery()) {
                        while (rs.next()) {
                            Timestamp timestamp = rs.getTimestamp(timeColumn);
                            Object value = rs.getObject(column);
                            JSONObject jsonObject = new JSONObject(true);
                            jsonObject.put("time", timestamp);
                            jsonObject.put("meteId", mete.getId());
                            jsonObject.put("meteName", mete.getMeteName());
                            jsonObject.put("meteValue", value);
                            list.add(jsonObject);
                        }
                    }
                    break;
            }
        } catch (Exception e){
            throw new BusinessException("查询测点值出错, " + e.getMessage());
        }
        return list;
    }

    @Override
    public DataPointVO count(Mete mete, DataSource dataSource, Connection conn, LocalDateTime startTime, LocalDateTime endTime) {
        if (mete.getSourceStrategy() == SourceStrategyEnum.TAG) {
            String column = getMappingColumn(mete, dataSource);
            StringBuilder sbf = new StringBuilder();
            sbf.append("SELECT COUNT(*) AS total");
            sbf.append(", AVG(`").append(column).append("`) AS avg_");
            sbf.append(", MAX(`").append(column).append("`) AS max_");
            sbf.append(", MIN(`").append(column).append("`) AS min_");
            Float hVal = DataFilterUtil.getHVal(mete);
            Float lVal = DataFilterUtil.getLVal(mete);
            if (hVal == null && lVal == null) {
                sbf.append(", 0 AS out_");
            } else {
                sbf.append(",COUNT(CASE WHEN `");
                if (hVal != null) sbf.append(column).append("` > ").append(hVal);
                if (lVal != null) {
                    if (hVal != null) {
                        sbf.append(" OR `").append(column).append("` < ").append(lVal);
                    } else {
                        sbf.append(column).append("` < ").append(lVal);
                    }
                }
                sbf.append(" THEN 1 ELSE NULL END) AS out_");
            }
            sbf.append(" FROM ").append(getMappingTable(mete, dataSource));
            sbf.append(" WHERE 1=1");
            String timeColumn = "`" + mete.getTimeColumn() + "`";
            if (startTime != null) {
                sbf.append(" AND ").append(timeColumn).append(" >= '").append(startTime.format(FORMATTER)).append("'");
            }
            if (endTime != null) {
                sbf.append(" AND ").append(timeColumn).append(" <= '").append(endTime.format(FORMATTER)).append("'");
            }
            sbf.append(" AND ").append(mete.getTagField()).append(" = '").append(mete.getSourcePoint()).append("'");
            try {
                Entity entity = SqlExecutor.query(conn, sbf.toString(), new EntityHandler());
                if (entity == null) return null;
                return transCountVO(mete, entity);
            } catch (SQLException e) {
                throw new RuntimeException("统计测点数据异常", e);
            }
        }
        return super.count(mete, dataSource, conn, startTime, endTime);
    }

    @Override
    public List<DataPointVO> count(List<Mete> metes, DataSource dataSource, Connection conn, LocalDateTime startTime, LocalDateTime endTime) {
        if (metes.get(0).getSourceStrategy() == SourceStrategyEnum.TAG) {
            List<DataPointVO> list = new ArrayList<>();
            for (Mete mete : metes) {
                list.add(count(mete, dataSource, conn, startTime, endTime));
            }
            return list;
        } else {
            return super.count(metes, dataSource, conn, startTime, endTime);
        }
    }

    @Override
    public boolean checkDatasource(Mete mete, DataSource dataSource, Connection conn) {
        String name = getMappingTable(mete, dataSource);
        if (SourceStrategyEnum.TABLE.equals(mete.getSourceStrategy())) {
            String sql = "desc " + name;
            try (Statement statement = conn.createStatement();
                 ResultSet resultSet = statement.executeQuery(sql)) {
                Set<String> columns = new HashSet<>();
                while (resultSet.next()) {
                    columns.add(resultSet.getString("field"));
                }
                return columns.contains(getMappingColumn(mete, dataSource)) && columns.contains(mete.getTimeColumn());
            } catch (SQLException e) {
                return false;
            }
        } else {
            try {
                String sql = "SELECT COUNT(1) as tag_count FROM information_schema.ins_tags WHERE stable_name = ?  AND LOWER(tag_value) = LOWER(?)";
                PreparedStatement statement = conn.prepareStatement(sql);
                statement.setString(1, name);
                statement.setString(2, mete.getSourcePoint());
                ResultSet resultSet = statement.executeQuery();
                int tagCount = 0;
                while (resultSet.next()) {
                    tagCount = resultSet.getInt("tag_count");
                }
                return tagCount > 0;
            } catch (SQLException e) {
                e.printStackTrace();
                return false;
            }
        }
    }

    private DataPointVO transCountVO(Mete mete, Entity entity) {
        DataPointVO vo = new DataPointVO();
        BeanUtils.copyProperties(mete, vo);
        vo.setId(mete.getId());
        vo.setTotal(entity.getLong("total"));
        vo.setAvg(entity.getDouble("avg_"));
        vo.setMax(entity.getDouble("max_"));
        vo.setMin(entity.getDouble("min_"));
        vo.setOut(entity.getInt("out_"));
        return vo;
    }

    private List<List<Object>> queryByTagType(Mete mete, Connection conn, DataPointDataQueryDTO dto, Long differenceSeconds) {
        String timeColumn = "`" + mete.getTimeColumn() + "`";
        String dataColumn = "`" + DataPointUtil.getDataColumn(mete) + "`";
        String tableName = DataPointUtil.getTableName(mete);
        String tagField = mete.getTagField();
        Integer interval = dto.getInterval();
        StringBuilder sbf = new StringBuilder();
        sbf.append("SELECT _WSTART AS").append(timeColumn).append(", FIRST(").append(dataColumn).append(") as ").append(dataColumn).append(" FROM ").append(tableName);
        sbf.append(" WHERE ").append(timeColumn).append(" >= '").append(dto.getStartTime().format(ConstUtil.DATE_TIME_FORMATTER)).append("'");
        sbf.append(" AND ").append(timeColumn).append(" <= '").append(dto.getEndTime().format(ConstUtil.DATE_TIME_FORMATTER)).append("'");
        sbf.append(" AND ").append(tagField).append(" = '").append(mete.getSourcePoint()).append("'");
        if (differenceSeconds != null) {
            sbf.append(" INTERVAL(").append(interval).append("s, ").append(differenceSeconds).append("s)").append(" FILL(NULL)");
        } else {
            sbf.append(" INTERVAL(").append(interval).append("s)").append(" FILL(NULL)");
        }
//        appendLimit(sbf, dto);
        try {
            synchronized (conn) {
                return SqlExecutor.query(conn, sbf.toString(), new ValueListHandler());
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询测点数据异常", e);
        }
    }

    private String getQuerySQL(Mete mete, DataPointDataQueryDTO dto, Long differenceSeconds) {
        StringBuilder sbf = new StringBuilder();
        String timeColumn = "`" + mete.getTimeColumn() + "`";
        String dataColumn = "`" + DataPointUtil.getDataColumn(mete) + "`";
        String tableName = DataPointUtil.getTableName(mete);
        sbf.append("SELECT _WSTART AS").append(timeColumn).append(", FIRST(").append(dataColumn).append(") as ").append(dataColumn).append(" FROM ").append(tableName);
        sbf.append(" WHERE ").append(timeColumn).append(" >= '").append(dto.getStartTime().format(ConstUtil.DATE_TIME_FORMATTER)).append("'");
        sbf.append(" AND ").append(timeColumn).append(" <= '").append(dto.getEndTime().format(ConstUtil.DATE_TIME_FORMATTER)).append("'");
        if (differenceSeconds != null) {
            sbf.append(" INTERVAL(").append(dto.getInterval()).append("s, ").append(differenceSeconds).append("s)").append(" FILL(NULL)");
        } else {
            sbf.append(" INTERVAL(").append(dto.getInterval()).append("s)").append(" FILL(NULL)");
        }
//        appendLimit(sbf, dto);
        return sbf.toString();
    }

    private void checkMeteConfig(Mete mete) {
        if (mete.getSourceStrategy() == SourceStrategyEnum.TAG && !support().equals(JdbcTypeEnum.TDEngine3.name())) {
            throw new RuntimeException("标签关联策略只支持TDEngine数据库: " + mete.getId());
        }
    }

    private void appendLimit(StringBuilder sbf, DataPointDataQueryDTO dto) {
        long offset = dto.getOffset();
        int size = pageSize;
        if (dto.getPage() != null && dto.getSize() != null) {
            offset = (dto.getPage() - 1) * dto.getSize();
            size = dto.getSize();
        }
        sbf.append(" LIMIT ").append(offset).append(", ").append(size);
    }
}
