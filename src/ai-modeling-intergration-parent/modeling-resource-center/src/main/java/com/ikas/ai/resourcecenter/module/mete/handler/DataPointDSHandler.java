package com.ikas.ai.resourcecenter.module.mete.handler;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.mete.model.Mete;
import com.ikas.ai.resourcecenter.module.mete.model.dto.DataPointDataQueryDTO;
import com.ikas.ai.resourcecenter.module.mete.model.dto.DataPointOutQueryDTO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointDataVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointsDataVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointVO;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @desc: 测点数据处理
 * @author: wx
 * @date: 2023/8/1 20:00
 * @version: V1.0
 */
public interface DataPointDSHandler {

    DataPointDataVO query(Mete mete, DataSource dataSource, DataPointDataQueryDTO dto);

    DataPointsDataVO query(List<Mete> metes, DataSource dataSource, DataPointDataQueryDTO dto);

    default Double getLastMeteValue(Mete mete, DataSource dataSource){
        return null;
    }

    default Map<String, Object> getLatestMeteValue(Mete mete, DataSource dataSource, Long plantStationId){
        return null;
    }

    default List<Map<String, Object>> getMeteRealTimeData(Mete mete, DataSource dataSource, Long plantStationId){
        return null;
    }

    default Map<String, JSONObject> getMeteSampleData(Mete mete, DataSource dataSource, String startTime, String endTime, Integer time){
        return null;
    }

    default List<Timestamp> getTimeStampList(Mete mete, LocalDateTime startTime, LocalDateTime endTime, DataSource dataSource){
        return Lists.newArrayList();
    }

    default List<JSONObject> getMeteDataByTimestamp(Mete mete, List<Timestamp> timestamps, DataSource dataSource){

        return null;
    }

    List<List<Object>> query(Mete mete, DataSource dataSource, DataPointOutQueryDTO dto);

    DataPointVO count(Mete mete, DataSource dataSource, LocalDateTime startTime, LocalDateTime endTime);

    List<DataPointVO> count(List<Mete> metes, DataSource dataSource, LocalDateTime startTime, LocalDateTime endTime);

    boolean checkDatasource(Mete mete, DataSource dataSource);

    DataSourceTypeEnum support();

}
