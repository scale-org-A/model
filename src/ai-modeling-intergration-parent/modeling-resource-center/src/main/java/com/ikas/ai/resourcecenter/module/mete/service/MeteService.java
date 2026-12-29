package com.ikas.ai.resourcecenter.module.mete.service;

import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageInfo;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.module.mete.model.Mete;
import com.ikas.ai.resourcecenter.module.mete.model.dto.*;
import com.ikas.ai.resourcecenter.module.mete.model.vo.MeteOptionVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.MetePageQueryVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.MeteRealTimeQueryVO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

public interface MeteService {

    List<Mete> pageList(MeteQueryDTO dto);

    List<MetePageQueryVO> pageQuery(MetePageQueryDTO metePageQueryDTO);

    List<MeteOptionVO> selectAll(Long plantStationId);

    List<MeteRealTimeQueryVO> realtimeQuery(MeteRealTimeQueryDTO meteRealTimeQueryDTO);

    void add(MeteDTO dto);

    void update(MeteDTO dto);

    void remove(String ids);

    void templateDownload(HttpServletResponse response);

    Map<String, Object> upload(Long plantStationId, MultipartFile file);

    Map<String, Object> importData(DataImportDTO dataImportDTO);

    void download(Long plantStationId, List<Long> idList, Boolean checked, List<Long> plantStationUnitId, List<Long> plantStationPointId, List<String> meteType, String fuzzyMatch, HttpServletResponse response, SysUser user);

    JsonResult associateDatasource(MeteQueryDTO meteQueryDto);

    Object getAssociateDatasource(Long plantStationId);

    void updateDatasource(Long plantStationId);

    JSONObject getMeteTendency(MeteTendencyQueryDto meteTendencyQueryDto);

    void generateDataset(MeteTendencyQueryDto meteTendencyQueryDto);

    Object historyData(MeteTendencyQueryDto meteTendencyQueryDto, Integer size, Integer page);

    void exportTendencyData(MeteTendencyQueryDto meteTendencyQueryDto, HttpServletResponse response);

    List<Mete> selectListByIds(Long plantStationId, Long plantUnitId, Long id, String name);

    boolean cancelAssociate(Long id);

    boolean meteAssociateDatasource(Long objId);

    PageInfo getMeteConfigForMeteInfoComponent(MeteInputComponentQueryDTO meteInputComponentQueryDTO);

    void remove(String ids, Boolean checked, Long plantStationId, List<Long> plantStationUnitIds, List<Long> plantStationPointIds, List<String> meteTypes, String fuzzyMatch, SysUser user);
}
