package com.ikas.ai.resourcecenter.module.mete.service;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.resourcecenter.module.mete.model.Mete;
import com.ikas.ai.resourcecenter.module.mete.model.dto.*;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointDataVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointHistoryVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointOutVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointVO;
import com.ikas.ai.resourcecenter.module.mete.websocket.UserSession;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * @desc: 测点数据 Service
 * @author: wx
 * @date: 2023/8/1 10:27
 * @version: V1.0
 */
public interface DataPointService {

    DataPointDataVO getDataPointData(DataPointDataQueryDTO dto);

    DataPointHistoryVO getDataPointHistory(DataPointHistoryQueryDTO dto);

    DataPointHistoryVO getMetesDataHistory(DataPointHistoryQueryDTO dto);

    List<DataPointVO> getDataPointInfo(DataPointInfoQueryDTO dto);

    List<Mete> getDataPointDetail(DataPointDetailQueryDTO dto);

    DataPointOutVO getDataPointOut(DataPointOutQueryDTO dto);

    void exportDataPointData(DataPointDataExportDTO dto, HttpServletResponse response);

    void exportMeteData(DataPointDataExportDTO dto, HttpServletResponse response);

    void bindDatasource(BindDatasourceDTO dto);

    Double getLastMeteValue(Mete mete);

    Map<String, Object> getLatestMeteValue(Long plantStationId, String meteId);

    Map<String, List<Map<String, Object>>> getMeteRealTimeData(UserSession userSession);

    Map<String, JSONObject> getMeteSampleData(Mete mete, String startTime, String endTime, Integer time);

    void updateDataPointDSState(Long id);

    Map<Long, Object> getIntervalData(IntervalDataQueryDTO intervalDataQueryDTO);

}
