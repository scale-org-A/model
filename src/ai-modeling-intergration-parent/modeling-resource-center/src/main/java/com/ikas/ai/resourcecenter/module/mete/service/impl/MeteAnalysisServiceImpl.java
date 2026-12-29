package com.ikas.ai.resourcecenter.module.mete.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.ikas.ai.common.utils.DateTimeUtil;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.mete.model.Mete;
import com.ikas.ai.resourcecenter.module.mete.model.PlantStationPoint;
import com.ikas.ai.resourcecenter.module.mete.model.dto.MeteAnalysisChild;
import com.ikas.ai.resourcecenter.module.mete.model.dto.MeteAnalysisExecuteDTO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.MeteAnalysisExecuteVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.MeteAnalysisParentVO;
import com.ikas.ai.resourcecenter.module.mete.service.*;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 测点对比分析
 */
@Service
@SuppressWarnings("all")
public class MeteAnalysisServiceImpl implements MeteAnalysisService {

    @Resource
    private MeteService meteService;
    @Resource
    private PlantStationPointService plantStationPointService;
    @Resource
    private DataPointService dataPointService;

    //校验机组时间
    private void validateParams(MeteAnalysisExecuteDTO meteAnalysisExecuteDTO){
        Integer intervalTime = meteAnalysisExecuteDTO.getIntervalTime();
        Assert.isTrue(intervalTime > 0 , "采样间隔需为正整数");
        Float intervalNum = meteAnalysisExecuteDTO.getIntervalNum();
        Assert.isTrue(intervalNum > 0 , "需为0.5的倍数");
        List<MeteAnalysisChild> plantUnitList = meteAnalysisExecuteDTO.getList();
        for (int i = 0; i < plantUnitList.size(); i++) {
            MeteAnalysisChild meteAnalysisChild = plantUnitList.get(i);
            String plantUnitName = meteAnalysisChild.getPlantUnitName();
            String startTime = meteAnalysisChild.getStartTime();
            String endTime = meteAnalysisChild.getEndTime();
            if(StringUtil.isBlank(startTime) || StringUtil.isBlank(endTime)){
                throw new BusinessException("机组["+plantUnitName+"]请选择开始时间和结束时间");
            }
            if(!DateTimeUtil.checkTime(startTime, endTime)){
                throw new BusinessException("机组["+plantUnitName+"]开始时间不能大于结束时间");
            }
            if(DateTimeUtil.getDate(endTime).getTime() - DateTimeUtil.getDate(startTime).getTime() > 24 * 3600 * 1000){
                throw new BusinessException("机组["+plantUnitName+"]时间区间不能超过1天");
            }
        }
    }

    //构建分析结果
    private MeteAnalysisParentVO executeByMetePoint(MeteAnalysisExecuteDTO meteAnalysisExecuteDTO){
        MeteAnalysisParentVO vo = new MeteAnalysisParentVO();
        List<MeteAnalysisExecuteVO> result = Lists.newArrayList();
        Long plantStationId = meteAnalysisExecuteDTO.getPlantStationId();
        Assert.notNull(plantStationId, "未关联厂站，请检查测点信息");
        Long columnX = meteAnalysisExecuteDTO.getColumnX();
        Long columnY = meteAnalysisExecuteDTO.getColumnY();
        Integer intervalTime = meteAnalysisExecuteDTO.getIntervalTime();
        Float intervalNum = meteAnalysisExecuteDTO.getIntervalNum();
        //校验时间
        validateParams(meteAnalysisExecuteDTO);
        //采样时间-单位s
        int time = (int)(intervalTime * intervalNum);
        //最小值
        Double minValue = Double.MAX_VALUE;
        //最大值
        Double maxValue = 0.0;
        List<MeteAnalysisChild> plantUnitList = meteAnalysisExecuteDTO.getList();
        for (int i = 0; i < plantUnitList.size(); i++){
            MeteAnalysisChild meteAnalysisChild = plantUnitList.get(i);
            Long plantUnitId = meteAnalysisChild.getPlantUnitId();
            String plantUnitName = meteAnalysisChild.getPlantUnitName();
            String startTime = meteAnalysisChild.getStartTime();
            String endTime = meteAnalysisChild.getEndTime();

            Assert.notNull(plantUnitId, "未关联机组，请检查测点信息");
            PlantStationPoint plantStationPointX = plantStationPointService.getById(columnX);
            Assert.notNull(plantStationPointX, "X轴通用点名[id="+columnX+"]不存在");
            List<Mete> list =  meteService.selectListByIds(plantStationId, plantUnitId, plantStationPointX.getId(), "X轴通用点名[" + plantStationPointX.getName() + "]");
            if(list.size() > 1){
                throw new BusinessException("X轴通用点名在机组["+plantUnitName+"]下关联多个测点,请检查");
            }
            //获取采样数据
            Mete mete = list.get(0);
            Map<String, JSONObject> map = dataPointService.getMeteSampleData(mete, startTime, endTime, time);
            if(CollUtil.isNotEmpty(map)){
                PlantStationPoint plantStationPointY = plantStationPointService.getById(columnY);
                Assert.notNull(plantStationPointY, "Y轴通用点名[id="+columnY+"]不存在");
                List<Mete> listY =  meteService.selectListByIds(plantStationId, plantUnitId, plantStationPointY.getId(), "Y轴通用点名["+plantStationPointY.getName()+"]");
                for (int i1 = 0; i1 < listY.size(); i1++) {
                    Mete meteY = listY.get(i1);
                    Map<String, JSONObject> mapY = dataPointService.getMeteSampleData(meteY, startTime, endTime, time);
                    for (Map.Entry<String, JSONObject> entry : map.entrySet()) {
                        String timeStr = entry.getKey();
                        JSONObject jsonObject = entry.getValue();

                        MeteAnalysisExecuteVO executeVO = new MeteAnalysisExecuteVO();
                        executeVO.setUnitNo(meteAnalysisChild.getUnitNo());
                        List<MeteAnalysisExecuteVO.PlantStationUnitChild> unitList = Lists.newArrayList();
                        executeVO.setXValue(jsonObject.getDoubleValue("meteValue"));
                        if(CollUtil.isNotEmpty(mapY)){
                            JSONObject jObject = mapY.get(timeStr);
                            MeteAnalysisExecuteVO.PlantStationUnitChild unitChild = new MeteAnalysisExecuteVO().new PlantStationUnitChild();
                            unitChild.setUnitId(plantUnitId);
                            unitChild.setUnitName(plantUnitName);
                            List<MeteAnalysisExecuteVO.PlantStationPointChild> pointList = Lists.newArrayList();
                            if(jObject != null){
                                MeteAnalysisExecuteVO.PlantStationPointChild pointChild = new MeteAnalysisExecuteVO().new PlantStationPointChild();
                                pointChild.setPointId(jObject.getLong("meteId"));
                                pointChild.setPointName(jObject.getString("meteName"));
                                double value = jObject.getDoubleValue("meteValue");
                                minValue = Math.min(minValue, value);
                                maxValue = Math.max(maxValue, value);
                                pointChild.setPointValue(value);
                                pointList.add(pointChild);
                            }
                            unitChild.setPointList(pointList);
                            unitList.add(unitChild);
                        }
                        executeVO.setUnitList(unitList);
                        result.add(executeVO);
                    }
                }
            }
        }
        //对x进行排序
        if (CollUtil.isNotEmpty(result)) {
            result.sort(Comparator.comparing(o -> o.getXValue()));
        }
        vo.setList(result);
        vo.setMaxValue(maxValue);
        vo.setMinValue(minValue);
        return vo;
    }

    /**
     * 测点分析
     * @param meteAnalysisExecuteDTO
     * @return
     */
    @Override
    public MeteAnalysisParentVO execute(MeteAnalysisExecuteDTO meteAnalysisExecuteDTO) {
        if(meteAnalysisExecuteDTO.getAnalysisType() == 0){
            return executeByMetePoint(meteAnalysisExecuteDTO);
        } else {
            return executeByTimes(meteAnalysisExecuteDTO);
        }
    }

    /**
     * 按时间维度进行统计
     * @param meteAnalysisExecuteDTO
     * @return
     */
    private MeteAnalysisParentVO executeByTimes(MeteAnalysisExecuteDTO meteAnalysisExecuteDTO){
        MeteAnalysisParentVO vo = new MeteAnalysisParentVO();
        List<MeteAnalysisExecuteVO> result = Lists.newArrayList();
        Long plantStationId = meteAnalysisExecuteDTO.getPlantStationId();
        Assert.notNull(plantStationId, "未关联厂站，请检查测点信息");
        //校验时间
        validateParams(meteAnalysisExecuteDTO);
        Long columnY = meteAnalysisExecuteDTO.getColumnY();
        Integer intervalTime = meteAnalysisExecuteDTO.getIntervalTime();
        Float intervalNum = meteAnalysisExecuteDTO.getIntervalNum();
        List<MeteAnalysisChild> list = meteAnalysisExecuteDTO.getList();
        //采样时间-单位s
        int time = (int)(intervalTime * intervalNum);
        //最小值
        Double minValue = Double.MAX_VALUE;
        //最大值
        Double maxValue = 0.0;
        for (int i = 0; i < list.size(); i++) {
            MeteAnalysisChild meteAnalysisChild = list.get(i);
            Long plantUnitId = meteAnalysisChild.getPlantUnitId();
            String plantUnitName = meteAnalysisChild.getPlantUnitName();
            String startTime = meteAnalysisChild.getStartTime();
            String endTime = meteAnalysisChild.getEndTime();
            List<LocalDateTime> dateTimes = DateTimeUtil.generateSecondsBetween(DateTimeUtil.str2DateTime(startTime), DateTimeUtil.str2DateTime(endTime));
            int num = Math.round(dateTimes.size()/(intervalTime * intervalNum));
            List<Integer> xList = num2List(num);

            PlantStationPoint plantStationPointY = plantStationPointService.getById(columnY);
            Assert.notNull(plantStationPointY, "Y轴通用点名[id="+columnY+"]不存在");
            List<Mete> listY =  meteService.selectListByIds(plantStationId, plantUnitId, plantStationPointY.getId(), "Y轴通用点名["+plantStationPointY.getName()+"]");
            for (int i1 = 0; i1 < listY.size(); i1++) {
                Mete meteY = listY.get(i1);
                Map<String, JSONObject> mapY = dataPointService.getMeteSampleData(meteY, startTime, endTime, time);
                for (Integer xValue : xList) {
                    MeteAnalysisExecuteVO executeVO = new MeteAnalysisExecuteVO();
                    executeVO.setUnitNo(meteAnalysisChild.getUnitNo());
                    List<MeteAnalysisExecuteVO.PlantStationUnitChild> unitList = Lists.newArrayList();
                    executeVO.setXValue(xValue.doubleValue());
                    if(CollUtil.isNotEmpty(mapY)){
                        MeteAnalysisExecuteVO.PlantStationUnitChild unitChild = new MeteAnalysisExecuteVO().new PlantStationUnitChild();
                        unitChild.setUnitId(plantUnitId);
                        unitChild.setUnitName(plantUnitName);
                        List<MeteAnalysisExecuteVO.PlantStationPointChild> pointList = Lists.newArrayList();
                        List<JSONObject> objectList = mapY.values().stream().filter(item -> item.getIntValue("index") == xValue).collect(Collectors.toList());
                        if(CollUtil.isNotEmpty(objectList)){
                            JSONObject jObject = objectList.get(0);
                            MeteAnalysisExecuteVO.PlantStationPointChild pointChild = new MeteAnalysisExecuteVO().new PlantStationPointChild();
                            pointChild.setPointId(jObject.getLong("meteId"));
                            pointChild.setPointName(jObject.getString("meteName"));
                            double value = jObject.getDoubleValue("meteValue");
                            minValue = Math.min(minValue, value);
                            maxValue = Math.max(maxValue, value);
                            pointChild.setPointValue(value);
                            pointList.add(pointChild);
                        }
                        unitChild.setPointList(pointList);
                        unitList.add(unitChild);
                    }
                    executeVO.setUnitList(unitList);
                    result.add(executeVO);
                }
            }
        }
        //对x进行排序
        if (CollUtil.isNotEmpty(result)) {
            result.sort(Comparator.comparing(o -> o.getXValue()));
        }
        vo.setList(result);
        vo.setMaxValue(maxValue);
        vo.setMinValue(minValue);
        return vo;
    }

    private List<Integer> num2List(Integer maxNum){
        if(maxNum == 0){
            throw new BusinessException("开始时间结束时间区间过小，无法统计");
        }
        List<Integer> xList = Lists.newArrayList();
        for (int i = 0; i < maxNum; i++) {
            xList.add(i);
        }
        return xList;
    }

}
