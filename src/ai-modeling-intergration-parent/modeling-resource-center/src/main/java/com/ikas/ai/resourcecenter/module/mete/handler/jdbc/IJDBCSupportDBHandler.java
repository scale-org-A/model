package com.ikas.ai.resourcecenter.module.mete.handler.jdbc;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.mete.model.Mete;
import com.ikas.ai.resourcecenter.module.mete.model.dto.DataPointDataQueryDTO;
import com.ikas.ai.resourcecenter.module.mete.model.dto.DataPointOutQueryDTO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointDataVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointsDataVO;

import java.sql.Connection;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @desc: 具体的数据库handler
 * @author: wx
 * @date: 2023/8/2 10:55
 * @version: V1.0
 */
public interface IJDBCSupportDBHandler {

    DataPointDataVO query(Mete mete, DataSource dataSource, Connection conn, DataPointDataQueryDTO dto);

    DataPointsDataVO query(List<Mete> metes, DataSource dataSource, Connection conn, DataPointDataQueryDTO dto);

    List<List<Object>> query(Mete mete, DataSource dataSource, Connection conn, DataPointOutQueryDTO dto);

    Double getLastMeteValue(Mete mete, DataSource dataSource, Connection connection);

    Map<String, Object> getLatestMeteValue(Mete mete, DataSource dataSource, Connection connection, Long plantStationId);

    List<Map<String, Object>> getMeteRealTimeData(Mete mete, DataSource dataSource, Connection connection, Long plantStationId);

    Map<String, JSONObject> getMeteSampleData(Mete mete, DataSource dataSource, Connection connection, String startTime, String endTime, Integer time);

    List<Timestamp> getTimeStampList(Mete mete, DataSource dataSource, Connection connection, LocalDateTime startTime, LocalDateTime endTime);

    List<JSONObject> getMeteDataByTimestamp(Mete mete, DataSource dataSource, Connection connection, List<Timestamp> timestamps);

    DataPointVO count(Mete mete, DataSource dataSource, Connection conn, LocalDateTime startTime, LocalDateTime endTime);

    List<DataPointVO> count(List<Mete> metes, DataSource dataSource, Connection conn, LocalDateTime startTime, LocalDateTime endTime);

    boolean checkDatasource(Mete mete, DataSource dataSource, Connection conn);

    String support();

}
